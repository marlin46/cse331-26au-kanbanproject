package inventory;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

import inventory.InventoryItems.Snack;

// Specification-based tests for Inventory.
//
// This file *is* graded.
//
// Tests here must only rely on behavior described by the spec, so
// they should pass against any correct implementation.
//
// In particular, the spec states preconditions on several parameters (items
// must be non-null, quantities must be strictly positive, etc.). Tests in this
// file must not pass inputs that violate these preconditions, because the
// behavior is unspecified in that case. You may test such inputs in
// InventoryImplTest instead if you desire.
//
// See the handout for more details about spec vs implementation-based testing.
public class InventorySpecTest {

  @Test
  public void testEmptyInventory() {
    Inventory<Snack> inv = new InventoryImpl<>();

    assertEquals(Set.of(), inv.getItems());
    assertEquals(Map.of(), inv.getAllQuantities());
    assertEquals(List.of(), inv.getFullHistory());
  }

  // TODO: copy in your spec tests from the previous homework, being careful to keep
  // the `package inventory;` line above, then add tests for the new methods and
  // update old tests as needed.
  //
  // Remember that Inventory is generic: your tests should exercise it with at
  // least two different item types from InventoryItems.java, so that they check
  // your implementation really is generic. The example above uses an
  // Inventory<Snack>; an Inventory<Tool> should work just as well.
}
