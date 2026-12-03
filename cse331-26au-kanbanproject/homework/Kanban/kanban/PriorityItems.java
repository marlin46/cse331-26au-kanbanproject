

package kanban;


public final class PriorityItems {

  private PriorityItems() {}

  /**
   * A Priority used
   *
   * @param type the level of priority, must be non-null
   */
  public record Priority(PriorityType type) implements PriorityItem {
      public Priority{
        if(type == null)
          throw new IllegalArgumentException("Priority Type cannot be null");
      }
  }


 
    /**
     * Represents the priority level of a task card on a Kanban board.
     * Ordered from highest urgency ({@code HIGH}) to lowest urgency ({@code LOW}).
     */
    public enum PriorityType {
    HIGH,
    MEDIUM,
    LOW
    }

}

