package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrivialStatusListener_addStatusEvent_Test {

    /**
     * The listener under test – created as a Mockito spy so we can control its
     *  {@code isStarted()} behaviour without touching private state.
     */
    private TrivialStatusListener listener;

    /**
     * A mock {@link Status} instance used as the argument to {@code addStatusEvent}.
     */
    @Mock
    private Status mockStatus;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy for each test.
        listener = spy(new TrivialStatusListener());
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the list to avoid cross‑test contamination (good practice even though a new
        // instance is created per test).
        listener.list.clear();
    }

    @Test
    void whenListenerIsStarted_statusIsAddedToList() {
        // GIVEN: the listener reports that it is started.
        doReturn(true).when(listener).isStarted();
        // WHEN: we add a status event.
        listener.addStatusEvent(mockStatus);
        // THEN: the status should be stored in the public list.
        assertEquals(1, listener.list.size(), "List should contain exactly one status when listener is started");
        assertSame(mockStatus, listener.list.get(0), "The stored status should be the same instance that was passed in");
    }

    @Test
    void whenListenerIsNotStarted_statusIsNotAddedToList() {
        // GIVEN: the listener reports that it is NOT started.
        doReturn(false).when(listener).isStarted();
        // WHEN: we attempt to add a status event.
        listener.addStatusEvent(mockStatus);
        // THEN: the list must remain empty.
        assertTrue(listener.list.isEmpty(), "List should remain empty when listener is not started");
    }

    @Test
    void whenListenerIsNotStarted_andStatusIsNull_listRemainsEmpty() {
        // GIVEN: listener not started and a null status argument.
        doReturn(false).when(listener).isStarted();
        // WHEN / THEN: method should return silently without throwing.
        assertDoesNotThrow(() -> listener.addStatusEvent(null), "addStatusEvent(null) must not throw when listener is not started");
        assertTrue(listener.list.isEmpty(), "List should remain empty after adding null while not started");
    }

    @Test
    void whenListenerIsStarted_andStatusIsNull_nullIsAddedToList() {
        // GIVEN: listener started, null status argument.
        doReturn(true).when(listener).isStarted();
        // WHEN: add null status.
        assertDoesNotThrow(() -> listener.addStatusEvent(null), "addStatusEvent(null) must not throw when listener is started");
        // THEN: list size is 1 and the element is null.
        assertEquals(1, listener.list.size(), "List size should be 1 after adding null status");
        assertNull(listener.list.get(0), "The stored element should be null");
    }

    @Test
    void whenListenerIsStarted_multipleCalls_statusesAreAppendedInOrder() {
        // GIVEN: listener started.
        doReturn(true).when(listener).isStarted();
        // Create two distinct mock Status objects.
        Status status1 = mock(Status.class);
        Status status2 = mock(Status.class);
        // WHEN: add them sequentially.
        listener.addStatusEvent(status1);
        listener.addStatusEvent(status2);
        // THEN: list size is 2 and order is preserved.
        assertEquals(2, listener.list.size(), "List should contain two elements after two addStatusEvent calls");
        assertSame(status1, listener.list.get(0), "First element should be the first status added");
        assertSame(status2, listener.list.get(1), "Second element should be the second status added");
    }
}
