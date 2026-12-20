package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class TrivialStatusListener_addStatusEvent_Test {

    private TrivialStatusListener listener;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        listener = new TrivialStatusListener();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required
        listener = null;
    }

    private static Stream<Arguments> notStartedProvider() {
        // case 1 – a regular (mock) status
        Status mockStatus = org.mockito.Mockito.mock(Status.class);
        // case 2 – null status
        return Stream.of(arguments(mockStatus), arguments((Status) null));
    }

    private static Stream<Arguments> startedSingleStatusProvider() {
        Status mockStatus = org.mockito.Mockito.mock(Status.class);
        return Stream.of(// non‑null status
        arguments(mockStatus), // null status – should be added as‑is
        arguments((Status) null));
    }

    @Test
    void shouldAddStatusWhenListenerIsStarted(@Mock Status mockStatus) {
        // given: the listener has been started
        listener.start();
        assertTrue(listener.isStarted(), "Listener should be started");
        // when: a status event is added (could be null)
        listener.addStatusEvent(mockStatus);
        // then: the status is stored in the internal list
        assertEquals(1, listener.list.size(), "List should contain exactly one status after addStatusEvent");
        assertSame(mockStatus, listener.list.get(0), "The stored status should be the same instance that was added");
    }

    @Test
    void shouldIgnoreStatusWhenListenerIsNotStarted(@Mock Status mockStatus) {
        // given: the listener has NOT been started (default state)
        assertFalse(listener.isStarted(), "Listener should not be started initially");
        // when: a status event is added (could be null)
        listener.addStatusEvent(mockStatus);
        // then: the internal list must remain empty and no exception is thrown
        assertTrue(listener.list.isEmpty(), "List must remain empty when listener is not started");
    }

    @Test
    void shouldAccumulateMultipleStatusesWhenListenerIsStarted() {
        // given: the listener is started
        listener.start();
        assertTrue(listener.isStarted(), "Listener should be started");
        // create three distinct mock statuses
        Status s1 = org.mockito.Mockito.mock(Status.class);
        Status s2 = org.mockito.Mockito.mock(Status.class);
        Status s3 = org.mockito.Mockito.mock(Status.class);
        // when: statuses are added sequentially
        listener.addStatusEvent(s1);
        listener.addStatusEvent(s2);
        listener.addStatusEvent(s3);
        // then: they appear in the list in the same order
        assertEquals(3, listener.list.size(), "List should contain three elements");
        assertSame(s1, listener.list.get(0), "First element should be the first status added");
        assertSame(s2, listener.list.get(1), "Second element should be the second status added");
        assertSame(s3, listener.list.get(2), "Third element should be the third status added");
    }

    @Test
    void shouldIgnoreStatusAfterListenerHasBeenStopped(@Mock Status mockStatus) {
        // given: listener is started and then stopped
        listener.start();
        assertTrue(listener.isStarted(), "Listener should be started before stopping");
        listener.stop();
        assertFalse(listener.isStarted(), "Listener should report not started after stop()");
        // when: a status event is added
        listener.addStatusEvent(mockStatus);
        // then: the internal list must stay unchanged (empty)
        assertTrue(listener.list.isEmpty(), "List must remain empty after adding status to a stopped listener");
    }
}
