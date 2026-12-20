package ch.qos.logback.core;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BasicStatusManager_add_2_Test {

    /**
     * The object under test – created fresh for every test method.
     */
    private BasicStatusManager statusManager;

    /**
     * A generic {@link StatusListener} mock used in several tests.
     */
    @Mock
    private StatusListener genericListenerMock;

    @BeforeEach
    void setupBeforeEach() {
        // A new instance for each test guarantees isolation.
        statusManager = new BasicStatusManager();
    }

    /**
     * Verify that a regular {@link StatusListener} (i.e. not an {@link OnConsoleStatusListener})
     * can be added successfully and appears in the listener list.
     */
    @Test
    void addGenericListener_returnsTrue_andIsStored() {
        // when
        boolean result = statusManager.add(genericListenerMock);
        // then
        assertTrue(result, "Adding a generic listener should return true");
        List<StatusListener> listeners = statusManager.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size(), "Exactly one listener should be present");
        assertSame(genericListenerMock, listeners.get(0), "The stored listener should be the one that was added");
    }

    /**
     * Adding an {@link OnConsoleStatusListener} for the first time must succeed.
     */
    @Test
    void addFirstOnConsoleListener_returnsTrue_andIsStored() {
        // given
        OnConsoleStatusListener consoleListener = new OnConsoleStatusListener();
        // The real OnConsoleStatusListener expects start() to be called before use.
        consoleListener.start();
        // when
        boolean result = statusManager.add(consoleListener);
        // then
        assertTrue(result, "First OnConsoleStatusListener should be accepted");
        List<StatusListener> listeners = statusManager.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size(), "Listener list should contain exactly one element");
        assertSame(consoleListener, listeners.get(0), "Stored listener must be the one that was added");
    }

    /**
     * Adding a second {@link OnConsoleStatusListener} must be rejected – the method should
     * return {@code false} and the listener list must remain unchanged.
     */
    @Test
    void addSecondOnConsoleListener_returnsFalse_andDoesNotChangeList() {
        // given – first listener
        OnConsoleStatusListener first = new OnConsoleStatusListener();
        first.start();
        assertTrue(statusManager.add(first), "First OnConsoleStatusListener should be accepted");
        // when – second listener
        OnConsoleStatusListener second = new OnConsoleStatusListener();
        second.start();
        boolean secondResult = statusManager.add(second);
        // then
        assertFalse(secondResult, "Second OnConsoleStatusListener must be rejected");
        List<StatusListener> listeners = statusManager.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size(), "Listener list size must stay at 1 after duplicate attempt");
        assertSame(first, listeners.get(0), "The original listener must remain unchanged");
    }

    /**
     * Mixing a generic listener and an {@link OnConsoleStatusListener} works as expected:
     * the generic listener is always accepted, while a second console listener is rejected.
     */
    @Test
    void mixedListeners_behaviourIsConsistent() {
        // add generic mock
        assertTrue(statusManager.add(genericListenerMock), "Generic listener should be added");
        // add first console listener
        OnConsoleStatusListener console = new OnConsoleStatusListener();
        console.start();
        assertTrue(statusManager.add(console), "First console listener should be added");
        // attempt to add another console listener
        OnConsoleStatusListener consoleDup = new OnConsoleStatusListener();
        consoleDup.start();
        assertFalse(statusManager.add(consoleDup), "Duplicate console listener must be rejected");
        // verify final state
        List<StatusListener> listeners = statusManager.getCopyOfStatusListenerList();
        assertEquals(2, listeners.size(), "Two listeners should be present (generic + first console)");
        assertTrue(listeners.contains(genericListenerMock), "Generic listener must be present");
        assertTrue(listeners.contains(console), "First console listener must be present");
        assertFalse(listeners.contains(consoleDup), "Duplicate console listener must not be present");
    }
}
