package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class TrivialStatusListener_addStatusEvent_Test {

    private TrivialStatusListener listener;

    @Mock
    private Status mockStatus;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        listener = new TrivialStatusListener();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the listener reference
        listener = null;
    }

    @Test
    @DisplayName("addStatusEvent does nothing when listener is not started")
    void whenNotStarted_thenStatusIsNotAdded() {
        // Given: listener is in its default (not started) state
        assertFalse(listener.isStarted(), "Listener should be not started by default");
        // When: we try to add a status event
        listener.addStatusEvent(mockStatus);
        // Then: the internal list must remain empty
        assertTrue(listener.list.isEmpty(), "Status list should remain empty when listener is not started");
    }

    @Test
    @DisplayName("addStatusEvent adds status when listener is started")
    void whenStarted_thenStatusIsAdded() {
        // Given: a spy that reports started = true
        TrivialStatusListener spyListener = Mockito.spy(listener);
        Mockito.doReturn(true).when(spyListener).isStarted();
        // Ensure the spy reports started
        assertTrue(spyListener.isStarted(), "Spy should report started");
        // When: we add a status event
        spyListener.addStatusEvent(mockStatus);
        // Then: the status should be stored in the list
        assertEquals(1, spyListener.list.size(), "Status list should contain exactly one element after adding");
        assertSame(mockStatus, spyListener.list.get(0), "The stored status should be the same instance that was added");
    }

    @Test
    @DisplayName("addStatusEvent preserves order when multiple statuses are added")
    void whenStarted_multipleAdds_preserveOrder() {
        // Given: a started spy and three distinct mock Status objects
        TrivialStatusListener spyListener = Mockito.spy(listener);
        Mockito.doReturn(true).when(spyListener).isStarted();
        Status first = Mockito.mock(Status.class);
        Status second = Mockito.mock(Status.class);
        Status third = Mockito.mock(Status.class);
        // When: we add the three statuses sequentially
        spyListener.addStatusEvent(first);
        spyListener.addStatusEvent(second);
        spyListener.addStatusEvent(third);
        // Then: list size is 3 and order matches insertion order
        assertEquals(3, spyListener.list.size(), "List should contain three elements");
        List<Status> expectedOrder = new ArrayList<>();
        expectedOrder.add(first);
        expectedOrder.add(second);
        expectedOrder.add(third);
        assertEquals(expectedOrder, spyListener.list, "Statuses should appear in the order they were added");
    }

    @Test
    @DisplayName("addStatusEvent adds null status when listener is started")
    void whenStarted_nullStatusIsAdded() {
        // Given: a started spy
        TrivialStatusListener spyListener = Mockito.spy(listener);
        Mockito.doReturn(true).when(spyListener).isStarted();
        // When: we add a null status
        spyListener.addStatusEvent(null);
        // Then: list size becomes 1 and the first element is null
        assertEquals(1, spyListener.list.size(), "List size should be 1 after adding a null status");
        assertNull(spyListener.list.get(0), "The stored element should be null");
    }

    @Test
    @DisplayName("addStatusEvent ignores events after listener is stopped")
    void whenStoppedAfterStart_subsequentAddsAreIgnored() {
        // Given: a spy whose isStarted() returns true on first call, then false
        TrivialStatusListener spyListener = Mockito.spy(listener);
        Mockito.when(spyListener.isStarted()).thenReturn(true, false);
        Status first = Mockito.mock(Status.class);
        Status second = Mockito.mock(Status.class);
        // When: first add (listener started) and second add (listener stopped)
        // should be recorded
        spyListener.addStatusEvent(first);
        // should be ignored
        spyListener.addStatusEvent(second);
        // Then: only the first status is present
        assertEquals(1, spyListener.list.size(), "List size should remain 1 because second add is ignored");
        assertSame(first, spyListener.list.get(0), "The stored status should be the first one added");
    }
}
