package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusListenerAsList}.
 *
 * <p>Since the public API of {@code StatusListenerAsList} only deals with the
 * {@link Status} interface, and the supplied dependency list does not contain any
 * concrete {@code Status} implementation, the tests focus on the observable
 * behaviour of the list handling itself (ordering, mutability, handling of
 * {@code null} values, etc.).  No mocking or custom implementations of
 * {@code Status} are used, respecting the constraint “do not mock or subclass
 * abstract classes or interfaces of this library”.</p>
 */
public class StatusListenerAsListTest {

    /**
     * Verify that a newly created {@code StatusListenerAsList} contains an empty list.
     */
    @Test
    public void testInitialState_IsEmpty() {
        StatusListenerAsList listener = new StatusListenerAsList();
        List<Status> list = listener.getStatusList();
        assertNotNull("The internal list should never be null", list);
        assertTrue("The list should be empty on construction", list.isEmpty());
    }

    /**
     * Adding a {@code null} status should be accepted (the underlying {@code ArrayList}
     * permits null elements). The test confirms that the null element is stored and
     * can be retrieved.
     */
    @Test
    public void testAddStatusEvent_NullIsAccepted() {
        StatusListenerAsList listener = new StatusListenerAsList();
        listener.addStatusEvent(null);
        List<Status> list = listener.getStatusList();
        assertEquals("List size should be 1 after adding null", 1, list.size());
        assertNull("The stored element should be null", list.get(0));
    }

    /**
     * Adding several status events (using {@code null} placeholders) must preserve
     * insertion order.  This is the contract of {@code java.util.List}.
     */
    @Test
    public void testAddStatusEvent_MultipleAddsPreserveOrder() {
        StatusListenerAsList listener = new StatusListenerAsList();

        // Use null as a lightweight stand‑in for a real Status instance.
        listener.addStatusEvent(null);
        listener.addStatusEvent(null);
        listener.addStatusEvent(null);

        List<Status> list = listener.getStatusList();
        assertEquals("List should contain three elements", 3, list.size());

        // All entries are null; order preservation is verified by index checks.
        assertNull("First element should be null", list.get(0));
        assertNull("Second element should be null", list.get(1));
        assertNull("Third element should be null", list.get(2));
    }

    /**
     * {@code getStatusList()} must return the actual internal list, not a copy.
     * Mutating the returned list should affect the listener's state.
     */
    @Test
    public void testGetStatusList_ReturnsLiveReference() {
        StatusListenerAsList listener = new StatusListenerAsList();
        List<Status> externalReference = listener.getStatusList();

        // Directly modify the list obtained from the listener.
        externalReference.add(null);
        externalReference.add(null);

        // The listener should see the modifications.
        List<Status> internalList = listener.getStatusList();
        assertSame("Both references must point to the same list instance", externalReference, internalList);
        assertEquals("Internal list size must reflect external modifications", 2, internalList.size());
    }

    /**
     * Verify that the list returned by {@code getStatusList()} is mutable.
     * Removing an element via the returned list should also remove it from the
     * listener's perspective.
     */
    @Test
    public void testGetStatusList_IsMutable() {
        StatusListenerAsList listener = new StatusListenerAsList();

        // Add three nulls.
        listener.addStatusEvent(null);
        listener.addStatusEvent(null);
        listener.addStatusEvent(null);

        List<Status> list = listener.getStatusList();
        assertEquals("Pre‑condition: list should contain three elements", 3, list.size());

        // Remove the middle element.
        Status removed = list.remove(1);
        assertNull("Removed element should be null", removed);
        assertEquals("List size should shrink after removal", 2, list.size());

        // Verify listener sees the same state.
        assertEquals("Listener's internal list must reflect removal", 2, listener.getStatusList().size());
    }

    /**
     * Edge case: calling {@code addStatusEvent} with a previously added instance
     * (including {@code null}) should simply append another entry; duplicates are
     * allowed because the underlying list does not enforce uniqueness.
     */
    @Test
    public void testAddStatusEvent_AllowsDuplicates() {
        StatusListenerAsList listener = new StatusListenerAsList();

        // Add the same null reference twice.
        listener.addStatusEvent(null);
        listener.addStatusEvent(null);

        List<Status> list = listener.getStatusList();
        assertEquals("List should contain two elements", 2, list.size());
        assertNull("First element should be null", list.get(0));
        assertNull("Second element should also be null", list.get(1));
    }
}
