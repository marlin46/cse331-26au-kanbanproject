package inventory;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// A demo web app.
//
// The app keeps one integer counter, plus every value that counter has ever had
// and how many times it has had each, and lets the user increment and decrement
// it. It has three pages: the counter, a settings page where the user chooses how
// much each press changes the counter, and a page about one value the counter has
// had.
//
// The browser loads static/index.html once. JavaScript moves between the pages,
// sends requests to the server, and updates the page with the JSON responses.
// The shape to notice, because your inventory app will repeat it for every
// operation:
//
//   GET  /               sends the page from static/index.html
//   GET  /index.js       sends the JavaScript from static/index.js
//   GET  /style.css      sends the styles from static/style.css
//   GET  /api/state      returns the counter and the step as JSON
//   GET  /api/value      query parameter n; returns what is known about one value
//   POST /api/inc        adds the step to the counter and returns the state
//   POST /api/dec        subtracts the step from the counter and returns the state
//   POST /api/settings   field step; saves the step
//   POST /api/goto       field value; sets the counter to a value it has had
//
// Every /api response has a "status" of SUCCESS or ERROR and a "message" to show
// the user. An ERROR comes with an HTTP error status, and leaves the state
// unchanged.
//
// Read this file together with static/index.html and static/index.js. Once you
// understand how they fit together, replace them with your real app.
public class InventoryWebApp {
  // The state of the demo. Your app will keep an Inventory here instead.
  private int count = 0;
  private int step = 1;
  // Each value the counter has had, in the order it first had it, and how many
  // times it has had it.
  private final Map<Integer, Integer> timesSeen = new LinkedHashMap<>();

  public static void main(String[] args) throws IOException {
    InventoryWebApp app = new InventoryWebApp();
    HttpServer server = HttpServer.create(new InetSocketAddress(7070), 0);
    server.createContext("/", app::handle);
    server.start();
    System.out.println("InventoryWebApp running at http://localhost:7070/");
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
    } else if (path.equals("/api/state") || path.equals("/api/value")) {
      if (method.equals("GET")) {
        handleView(exchange, path);
      } else {
        sendText(exchange, 405, "text/plain", "Method Not Allowed");
      }
    } else if (path.equals("/api/inc") || path.equals("/api/dec")
        || path.equals("/api/settings") || path.equals("/api/goto")) {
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

  // Answers one of the two GET requests, which only read the state. The value
  // page's request says which value it wants in the URL, as a query parameter,
  // such as /api/value?n=4, because a GET has no body.
  private void handleView(HttpExchange exchange, String path) throws IOException {
    try {
      Map<String, String> query = parseParams(exchange.getRequestURI().getRawQuery());
      if (path.equals("/api/state")) {
        sendJson(exchange, 200, stateJson(""));
      } else {
        int value = requireInt(query, "n");
        if (!timesSeen.containsKey(value)) {
          sendJson(exchange, 404, errorJson("The counter has not had the value " + value + "."));
        } else {
          sendJson(exchange, 200, valueJson(value));
        }
      }
    } catch (IllegalArgumentException e) {
      sendJson(exchange, 400, errorJson(e.getMessage()));
    }
  }

  // Runs one of the four requests that change the state. A POST sends its
  // fields in the body, such as "step=5". If a field is no good, the
  // user gets the reason as an ERROR, and nothing changes.
  private void handleUpdate(HttpExchange exchange, String path) throws IOException {
    String message;
    try {
      Map<String, String> form = parseParams(
          new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
      if (path.equals("/api/inc")) {
        moveTo(count + step);
        message = "Incremented by " + step + ".";
      } else if (path.equals("/api/dec")) {
        moveTo(count - step);
        message = "Decremented by " + step + ".";
      } else if (path.equals("/api/settings")) {
        int newStep = requireInt(form, "step");
        if (newStep < 1 || newStep > 100) {
          throw new IllegalArgumentException("step must be between 1 and 100.");
        }
        step = newStep;
        message = "Settings saved.";
      } else {
        // The page sends the value it is showing, so the user does not
        // have to type it. Only a value the counter has had is allowed.
        int value = requireInt(form, "value");
        if (!timesSeen.containsKey(value)) {
          throw new IllegalArgumentException(
              "The counter has not had the value " + value + ".");
        }
        moveTo(value);
        message = "Count set to " + value + ".";
      }
    } catch (IllegalArgumentException e) {
      sendJson(exchange, 400, errorJson(e.getMessage()));
      return;
    }
    sendJson(exchange, 200, stateJson(message));
  }

  // Sets the counter, and remembers that it has had this value once more.
  private void moveTo(int newCount) {
    count = newCount;
    timesSeen.merge(count, 1, Integer::sum);
  }

  // Splits URL-encoded parameters, such as "a=1&b=2", which is how both a form
  // POST body and a URL's query string are written.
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

  private static int requireInt(Map<String, String> params, String name) {
    String value = params.getOrDefault(name, "").trim();
    try {
      return Integer.parseInt(value);
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException(name + " must be a whole number.");
    }
  }

  // The counter page: the count, the step, and every value seen.
  private String stateJson(String message) {
    List<String> seen = new ArrayList<>();
    for (int number : timesSeen.keySet()) {
      seen.add(Integer.toString(number));
    }

    return "{\"status\":\"SUCCESS\",\"message\":" + jsonString(message)
        + ",\"count\":" + count
        + ",\"step\":" + step
        + ",\"seen_numbers\":[" + String.join(",", seen) + "]}";
  }

  // The value page: one value, and how many times the counter has had it.
  private String valueJson(int value) {
    return "{\"status\":\"SUCCESS\",\"message\":\"\""
        + ",\"value\":" + value
        + ",\"times_seen\":" + timesSeen.get(value) + "}";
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
