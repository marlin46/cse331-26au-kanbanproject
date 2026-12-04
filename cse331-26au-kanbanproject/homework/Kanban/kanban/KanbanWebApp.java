package kanban;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import kanban.PriorityItems.Priority;
import kanban.PriorityItems.PriorityType;

// A Kanban Board web app.
//
// The browser loads static/index.html once. JavaScript sends requests to the
// server and updates the page with the JSON responses.
//
//   GET  /api/board          returns the board and undo/redo availability
//   POST /api/columns/add    adds a column
//   POST /api/columns/rename rename column
//   POST /api/columns/remove removes a column
//   POST /api/cards/add      creates a card
//   POST /api/cards/edit     edits a card
//   POST /api/cards/move     moves a card
//   POST /api/cards/delete   deletes a card
//   POST /api/undo           restores the previous board state
//   POST /api/redo           reapplies the most recently undone state
public class KanbanWebApp {
  private KanbanBoard board;
  private BoardHistory history;

  public KanbanWebApp() {
    board = new KanbanBoardImpl();
    history = new BoardHistoryImpl(board);
  }

  public static void main(String[] args) throws IOException {
    KanbanWebApp app = new KanbanWebApp();
    HttpServer server = HttpServer.create(new InetSocketAddress(7070), 0);
    server.createContext("/", app::handle);
    server.start();
    System.out.println("KanbanWebApp running at http://localhost:7070/");
  }

  // The JDK server calls this once for each request.
  private void handle(HttpExchange exchange) throws IOException {
    String method = exchange.getRequestMethod();
    String path = exchange.getRequestURI().getPath();

    if (method.equals("GET") && (path.equals("/") || path.equals("/index.html"))) {
      send(exchange, 200, "text/html",
          Files.readAllBytes(Path.of("static/index.html")));
    } else if (method.equals("GET") && path.equals("/index.js")) {
      send(exchange, 200, "text/javascript",
          Files.readAllBytes(Path.of("static/index.js")));
    } else if (method.equals("GET") && path.equals("/style.css")) {
      send(exchange, 200, "text/css",
          Files.readAllBytes(Path.of("static/style.css")));
    } else if (path.equals("/api/board")) {
      if (method.equals("GET")) {
        handleView(exchange);
      } else {
        sendText(exchange, 405, "text/plain", "Method Not Allowed");
      }
    } else if (isUpdatePath(path)) {
      if (method.equals("POST")) {
        handleUpdate(exchange, path);
      } else {
        sendText(exchange, 405, "text/plain", "Method Not Allowed");
      }
    } else if (path.equals("/") || path.equals("/index.html")
        || path.equals("/index.js") || path.equals("/style.css")) {
      sendText(exchange, 405, "text/plain", "Method Not Allowed");
    } else {
      sendText(exchange, 404, "text/plain", "Not Found");
    }
  }

  private static boolean isUpdatePath(String path) {
    return path.equals("/api/columns/add")
        || path.equals("/api/columns/rename")
        || path.equals("/api/columns/remove")
        || path.equals("/api/cards/add")
        || path.equals("/api/cards/edit")
        || path.equals("/api/cards/move")
        || path.equals("/api/cards/delete")
        || path.equals("/api/undo")
        || path.equals("/api/redo");
  }

  // Answers the GET request that reads the current board.
  private void handleView(HttpExchange exchange) throws IOException {
    sendJson(exchange, 200, boardJson(""));
  }

  // Runs one of the requests that changes board state. A POST sends its fields
  // in the body as URL-encoded parameters. Failed operations leave the board
  // unchanged and return the status specified by the API.
  private void handleUpdate(HttpExchange exchange, String path) throws IOException {
    String message;
    try {
      Map<String, String> form = parseParams(
          new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));

      if (path.equals("/api/columns/add")) {
        board.addColumn(form.getOrDefault("name", ""));
        message = "Column added.";
      } else if (path.equals("/api/columns/rename")) {
        board.renameColumn(form.getOrDefault("oldName", ""),
            form.getOrDefault("newName", ""));
        message = "Column renamed.";
      } else if (path.equals("/api/columns/remove")) {
        board.removeColumn(form.getOrDefault("name", ""));
        message = "Column removed.";
      } else if (path.equals("/api/cards/add")) {
        String column = form.getOrDefault("column", "");
        String title = form.getOrDefault("title", "");
        String description = form.getOrDefault("description", "");
        PriorityType type = PriorityType.valueOf(
            form.getOrDefault("priority", ""));
        board.createCard(column, title, description, new Priority(type));
        message = "Card added.";
      } else if (path.equals("/api/cards/edit")) {
        int cardId = parseCardId(form);
        board.editCard(cardId, form.getOrDefault("title", ""),
            form.getOrDefault("description", ""));
        message = "Card updated.";
      } else if (path.equals("/api/cards/move")) {
        int cardId = parseCardId(form);
        String targetColumn = form.getOrDefault("targetColumn", "");
        boolean alreadyInTarget = false;
        for (PriorityColumn column : board.getColumns()) {
          if (column.getName().equals(targetColumn)
              && column.containsCard(cardId)) {
            alreadyInTarget = true;
            break;
          }
        }
        board.moveCard(cardId, targetColumn);
        if (alreadyInTarget) {
          message = "Card is already in that column.";
        } else {
          message = "Card moved.";
          history.recordState(board);
        }
        sendJson(exchange, 200, boardJson(message));
        return;
      } else if (path.equals("/api/cards/delete")) {
        int cardId = parseCardId(form);
        board.deleteCard(cardId);
        message = "Card deleted.";
      } else if (path.equals("/api/undo")) {
        if (!history.canUndo()) {
          sendJson(exchange, 400, errorJson("There is no board state to undo."));
          return;
        }
        board = history.undo();
        sendJson(exchange, 200, boardJson("Undo successful."));
        return;
      } else {
        if (!history.canRedo()) {
          sendJson(exchange, 400, errorJson("There is no board state to redo."));
          return;
        }
        board = history.redo();
        sendJson(exchange, 200, boardJson("Redo successful."));
        return;
      }
    } catch (NoSuchElementException e) {
      sendJson(exchange, 404, errorJson(e.getMessage()));
      return;
    } catch (IllegalArgumentException e) {
      sendJson(exchange, 400, errorJson(e.getMessage()));
      return;
    }

    history.recordState(board);
    sendJson(exchange, 200, boardJson(message));
  }

  private static int parseCardId(Map<String, String> params) {
    String value = params.getOrDefault("cardId", "").trim();
    try {
      return Integer.parseInt(value);
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException("cardId must be a whole number.");
    }
  }

  // Splits URL-encoded parameters, such as "a=1&b=2", which is how both a
  // form POST body and a URL's query string are written.
  private static Map<String, String> parseParams(String encoded) {
    Map<String, String> params = new HashMap<>();
    if (encoded == null) {
      return params;
    }
    for (String pair : encoded.split("&")) {
      int equals = pair.indexOf('=');
      if (equals >= 0) {
        params.put(URLDecoder.decode(pair.substring(0, equals), StandardCharsets.UTF_8),
            URLDecoder.decode(pair.substring(equals + 1), StandardCharsets.UTF_8));
      }
    }
    return params;
  }

  // The board state, with columns in display order and cards in priority order.
  private String boardJson(String message) {
    StringBuilder json = new StringBuilder();
    json.append("{\"status\":\"SUCCESS\",\"message\":")
        .append(jsonString(message))
        .append(",\"canUndo\":").append(history.canUndo())
        .append(",\"canRedo\":").append(history.canRedo())
        .append(",\"columns\":[");

    List<PriorityColumn> columns = board.getColumns();
    for (int i = 0; i < columns.size(); i++) {
      if (i > 0) {
        json.append(',');
      }
      PriorityColumn column = columns.get(i);
      json.append("{\"name\":").append(jsonString(column.getName()))
          .append(",\"cards\":[");
      List<Card> cards = column.getCards();
      for (int j = 0; j < cards.size(); j++) {
        if (j > 0) {
          json.append(',');
        }
        Card card = cards.get(j);
        json.append("{\"id\":").append(card.getId())
            .append(",\"title\":").append(jsonString(card.getTitle()))
            .append(",\"description\":").append(jsonString(card.getDescription()))
            .append(",\"priority\":")
            .append(jsonString(card.getPriority().type().name()))
            .append('}');
      }
      json.append("]}");
    }
    json.append("]}");
    return json.toString();
  }

  private static String errorJson(String message) {
    return "{\"status\":\"ERROR\",\"message\":" + jsonString(message) + "}";
  }

  // Build JSON using strings, as in the demo.
  private static String jsonString(String value) {
    return "\"" + value.replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "\\n") + "\"";
  }

  private static void sendJson(HttpExchange exchange, int status,
                               String json) throws IOException {
    sendText(exchange, status, "application/json", json);
  }

  private static void sendText(HttpExchange exchange, int status,
                               String contentType, String text) throws IOException {
    send(exchange, status, contentType, text.getBytes(StandardCharsets.UTF_8));
  }

  // A response has a status, Content-Type header, and a body of bytes.
  private static void send(HttpExchange exchange, int status,
                           String contentType, byte[] body) throws IOException {
    exchange.getResponseHeaders().set("Content-Type", contentType + "; charset=utf-8");
    exchange.sendResponseHeaders(status, body.length);
    exchange.getResponseBody().write(body);
    exchange.close();
  }
}
