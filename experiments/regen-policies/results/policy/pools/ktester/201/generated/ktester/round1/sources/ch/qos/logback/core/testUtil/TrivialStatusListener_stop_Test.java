package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Collections;

@ExtendWith(MockitoExtension.class)
class TrivialStatusListener_stop_Test {

    private TrivialStatusListener listener;

    /**
     * Simple data holder for the parameterised test.
     */
    private static class StopScenario {

        final String description;

        final boolean startInitially;

        final List<Status> initialList;

        StopScenario(String description, boolean startInitially, List<Status> initialList) {
            this.description = description;
            this.startInitially = startInitially;
            this.initialList = initialList;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        listener = new TrivialStatusListener();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        listener = null;
    }

    private static Stream<Arguments> stopBehaviorScenarios() {
        List<Status> empty = Collections.emptyList();
        List<Status> listWithNullAndStatus = new ArrayList<>();
        listWithNullAndStatus.add(null);
        listWithNullAndStatus.add(mock(Status.class));
        return Stream.of(Arguments.of(new StopScenario("started with empty list", true, empty)), Arguments.of(new StopScenario("stopped with empty list", false, empty)), Arguments.of(new StopScenario("started with list containing null and status", true, listWithNullAndStatus)));
    }

    @Test
    void stop_shouldSetStartedFlagToFalse() {
        // given: the listener is started
        // rely on the public start() method
        listener.start();
        Assertions.assertTrue(listener.isStarted(), "Pre‑condition: listener must be started");
        // when: stop() is invoked
        listener.stop();
        // then: the started flag is cleared
        assertFalse(listener.isStarted(), "Listener should report not started after stop()");
    }

    @Test
    void stop_whenAlreadyStopped_shouldRemainNotStarted() {
        // given: the listener has never been started (default state)
        assertFalse(listener.isStarted(), "Listener should be not started initially");
        // when: stop() is invoked
        listener.stop();
        // then: the state stays not started
        assertFalse(listener.isStarted(), "Listener should still be not started after stop()");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stopBehaviorScenarios")
    void stop_behavior_variants(StopScenario scenario) {
        if (scenario.startInitially) {
            listener.start();
            assertTrue(listener.isStarted(), "Pre‑condition start flag must be true");
        } else {
            listener.stop();
            assertFalse(listener.isStarted(), "Pre‑condition start flag must be false");
        }
        // reset the internal list to the scenario's initial contents
        listener.list.clear();
        listener.list.addAll(scenario.initialList);
        assertEquals(scenario.initialList.size(), listener.list.size(), "Pre‑condition list size mismatch");
        List<Status> beforeStopReference = listener.list;
        List<Status> beforeStopCopy = new ArrayList<>(listener.list);
        listener.stop();
        assertFalse(listener.isStarted(), "After stop() the listener must report not started");
        assertSame(beforeStopReference, listener.list, "The internal list reference must not be changed by stop()");
        assertEquals(beforeStopCopy, listener.list, "The list contents must remain unchanged after stop()");
    }

    @Test
    void stop_withLargeStatusList_shouldNotModifyList() {
        listener.start();
        assertTrue(listener.isStarted(), "Pre‑condition: listener must be started");
        List<Status> largeList = new ArrayList<>(1000);
        for (int i = 0; i < 1000; i++) {
            largeList.add(mock(Status.class));
        }
        listener.list.clear();
        listener.list.addAll(largeList);
        assertEquals(1000, listener.list.size(), "Pre‑condition: list should contain 1000 elements");
        List<Status> beforeStopCopy = new ArrayList<>(listener.list);
        listener.stop();
        assertFalse(listener.isStarted(), "Listener must be not started after stop()");
        assertEquals(1000, listener.list.size(), "List size must stay 1000 after stop()");
        assertEquals(beforeStopCopy, listener.list, "List contents must stay unchanged after stop()");
    }

    @Test
    void stop_afterMultipleStartStopCycles_withStatuses() {
        listener.start();
        listener.list.add(mock(Status.class));
        listener.list.add(mock(Status.class));
        listener.list.add(mock(Status.class));
        listener.stop();
        listener.start();
        listener.list.add(mock(Status.class));
        listener.list.add(mock(Status.class));
        listener.stop();
        assertFalse(listener.isStarted(), "Listener must be not started after final stop()");
        assertEquals(5, listener.list.size(), "List must contain all 5 added Status objects after multiple cycles");
    }

    @Test
    void stop_afterMultipleStartStopCycles_withoutStatuses() {
        listener.start();
        listener.stop();
        listener.start();
        listener.stop();
        assertFalse(listener.isStarted(), "Listener must be not started after second stop()");
        assertTrue(listener.list.isEmpty(), "List must stay empty when no statuses were added");
    }

    @Test
    void stop_afterClearingStatusList_shouldLeaveListEmpty() {
        listener.start();
        listener.list.add(mock(Status.class));
        listener.list.add(mock(Status.class));
        assertEquals(2, listener.list.size(), "Pre‑condition: list should have 2 elements");
        listener.list.clear();
        assertTrue(listener.list.isEmpty(), "Pre‑condition: list cleared");
        listener.stop();
        assertFalse(listener.isStarted(), "Listener must be not started after stop()");
        assertTrue(listener.list.isEmpty(), "List must remain empty after stop()");
    }

    @Test
    void stop_withNullEntriesInList_shouldPreserveNulls() {
        listener.start();
        Status validStatus = mock(Status.class);
        listener.list.add(null);
        listener.list.add(validStatus);
        assertEquals(2, listener.list.size(), "Pre‑condition: list should contain two entries (null + status)");
        assertNull(listener.list.get(0), "First entry should be null");
        assertSame(validStatus, listener.list.get(1), "Second entry should be the mocked Status");
        List<Status> beforeStopCopy = new ArrayList<>(listener.list);
        listener.stop();
        assertFalse(listener.isStarted(), "Listener must be not started after stop()");
        assertEquals(2, listener.list.size(), "List size must stay 2 after stop()");
        assertEquals(beforeStopCopy, listener.list, "List contents (including null) must stay unchanged");
    }
}
