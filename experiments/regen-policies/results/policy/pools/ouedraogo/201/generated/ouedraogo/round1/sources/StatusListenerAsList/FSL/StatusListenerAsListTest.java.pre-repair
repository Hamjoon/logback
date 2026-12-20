package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusListenerAsList;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit tests for {@link StatusListenerAsList}.
 *
 * The tests focus on the contract of {@code addStatusEvent} and {@code getStatusList}
 * – ensuring that the internal list is correctly populated, preserves insertion order,
 * is mutable, and behaves as expected when {@code null} is added.
 *
 * No concrete {@link Status} implementation is available in the provided sources,
 * therefore Mockito is used to create lightweight mock instances.
 */
public class StatusListenerAsListTest {

    private StatusListenerAsList listener;

    @Before
    public void setUp() {
        listener = new StatusListenerAsList();
    }

    @Test
    public void initialStatusListIsEmpty() {
        assertNotNull("The internal list should never be null", listener.getStatusList());
        assertTrue("The list must be empty before any events are added", listener.getStatusList().isEmpty());
    }

    @Test
    public void addSingleStatusEvent() {
        Status mockStatus = Mockito.mock(Status.class);
        listener.addStatusEvent(mockStatus);

        List<Status> list = listener.getStatusList();
        assertEquals("List size should be 1 after adding a single event", 1, list.size());
        assertSame("The stored element must be the exact instance that was added", mockStatus, list.get(0));
    }

    @Test
    public void addMultipleStatusEventsPreserveOrder() {
        Status first = Mockito.mock(Status.class);
        Status second = Mockito.mock(Status.class);
        Status third = Mockito.mock(Status.class);

        listener.addStatusEvent(first);
        listener.addStatusEvent(second);
        listener.addStatusEvent(third);

        List<Status> list = listener.getStatusList();
        assertEquals("List size should reflect number of added events", 3, list.size());
        assertThat("Insertion order must be preserved",
                list, contains(first, second, third));
    }

    @Test
    public void addNullStatusIsAccepted() {
        // The contract of the listener does not forbid null; we verify the behaviour.
        listener.addStatusEvent(null);

        List<Status> list = listener.getStatusList();
        assertEquals("List size should be 1 after adding null", 1, list.size());
        assertNull("The stored element should be null", list.get(0));
    }

    @Test
    public void getStatusListReturnsLiveReference() {
        List<Status> externalReference = listener.getStatusList();
        assertTrue("Initially the external reference should be empty", externalReference.isEmpty());

        Status status = Mockito.mock(Status.class);
        listener.addStatusEvent(status);

        // Because the returned list is the actual internal list, modifications reflect immediately.
        assertEquals("External reference must see the newly added element", 1, externalReference.size());
        assertSame("Element in external reference must be the same instance added", status, externalReference.get(0));

        // Removing via the external reference should affect the listener's view.
        externalReference.remove(0);
        assertTrue("After removal, the listener's internal list must be empty", listener.getStatusList().isEmpty());
    }
}
