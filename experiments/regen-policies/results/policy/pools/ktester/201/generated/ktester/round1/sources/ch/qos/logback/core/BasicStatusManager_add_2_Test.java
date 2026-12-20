package ch.qos.logback.core;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
//import ch.qos.logback.core.status.testUtil.StatusChecker;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.Status;

@ExtendWith(MockitoExtension.class)
class BasicStatusManager_add_2_Test {

    private BasicStatusManager bsm;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test to avoid cross‑test contamination.
        bsm = new BasicStatusManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the manager is cleared so that any internal buffers do not retain state.
        bsm.clear();
    }

    @Test
    void add_NonOnConsoleListener_ReturnsTrueAndIsAdded() {
        // GIVEN a generic StatusListener implementation (using an anonymous class)
        StatusListener genericListener = new StatusListener() {

            @Override
            public void addStatusEvent(Status status) {
                // no‑op for test
            }
        };
        // WHEN adding the listener
        boolean result = bsm.add(genericListener);
        // THEN the addition succeeds and the listener is present
        assertTrue(result, "Expected add() to return true for a non‑OnConsoleStatusListener");
        List<StatusListener> listeners = bsm.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size(), "Exactly one listener should be registered");
        assertSame(genericListener, listeners.get(0), "The registered listener should be the one that was added");
    }

    @Test
    void add_FirstOnConsoleListener_ReturnsTrueAndIsAdded() {
        // GIVEN a freshly started OnConsoleStatusListener
        OnConsoleStatusListener consoleListener = new OnConsoleStatusListener();
        consoleListener.start();
        // WHEN adding the listener
        boolean result = bsm.add(consoleListener);
        // THEN the addition succeeds and the listener is present
        assertTrue(result, "Expected first OnConsoleStatusListener addition to succeed");
        List<StatusListener> listeners = bsm.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size(), "Exactly one listener should be registered after first addition");
        assertSame(consoleListener, listeners.get(0), "The registered listener should be the OnConsoleStatusListener that was added");
    }

    @Test
    void add_DuplicateOnConsoleListener_ReturnsFalseAndDoesNotAdd() {
        // GIVEN two distinct OnConsoleStatusListener instances
        OnConsoleStatusListener first = new OnConsoleStatusListener();
        first.start();
        OnConsoleStatusListener second = new OnConsoleStatusListener();
        second.start();
        // WHEN adding the first listener
        boolean firstResult = bsm.add(first);
        // AND attempting to add the second listener of the same class
        boolean secondResult = bsm.add(second);
        // THEN the first addition succeeds
        assertTrue(firstResult, "First OnConsoleStatusListener should be added successfully");
        // AND the second addition is rejected
        assertFalse(secondResult, "Duplicate OnConsoleStatusListener should be rejected");
        // AND only one listener is present in the manager
        List<StatusListener> listeners = bsm.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size(), "Only one OnConsoleStatusListener should be registered");
        assertSame(first, listeners.get(0), "The registered listener should be the first one added");
    }
}