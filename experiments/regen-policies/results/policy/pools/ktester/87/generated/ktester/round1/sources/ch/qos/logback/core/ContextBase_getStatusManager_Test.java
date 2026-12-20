package ch.qos.logback.core;

import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.hook.ShutdownHookBase;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
// import ch.qos.logback.core.status.BasicStatusManager;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContextBase_getStatusManager_Test {

    private ContextBase context;

    /**
     * The current status manager – may be {@code null} until first use.
     */
    private StatusManager sm;

    @BeforeEach
    void setupBeforeEach() {
        // which does not affect the behaviour under test.
        context = new ContextBase();
        // Fresh ContextBase for each test. The constructor calls initCollisionMaps(),
        // a fresh ContextBase for each test
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC in long test suites.
        context = null;
        context = null;
    }

    /**
     * Removes the shutdown hook if one has been registered.  The real Logback
     * implementation interacts with {@link ShutdownHookBase}; here we provide a
     * no‑op placeholder to keep the class self‑contained.
     */
    private void removeShutdownHook() {
        // No‑op for the simplified version – present only to satisfy the
        // reference from {@link #reset()}.
    }

    @Test
    void defaultStatusManagerIsBasicStatusManager() {
        // WHEN
        StatusManager sm = context.getStatusManager();
        // THEN
        assertNotNull(sm, "StatusManager should never be null");
        assertTrue(sm instanceof BasicStatusManager, "Default StatusManager should be an instance of BasicStatusManager");
    }

    @Test
    void setStatusManagerOverridesDefault() {
        // GIVEN
        StatusManager mockStatusManager = mock(StatusManager.class);
        // WHEN
        context.setStatusManager(mockStatusManager);
        StatusManager retrieved = context.getStatusManager();
        // THEN
        assertSame(mockStatusManager, retrieved, "After setStatusManager, getStatusManager should return the same instance");
    }

    @Test
    void defaultStatusManagerMultipleCallsReturnSameInstance() {
        // WHEN
        StatusManager first = context.getStatusManager();
        StatusManager second = context.getStatusManager();
        // THEN
        assertSame(first, second, "Multiple calls on a fresh ContextBase must return the identical StatusManager instance");
    }

    @Test
    void customStatusManagerMultipleCallsReturnSameInstance() {
        // GIVEN
        StatusManager custom = mock(StatusManager.class);
        context.setStatusManager(custom);
        // WHEN
        StatusManager first = context.getStatusManager();
        StatusManager second = context.getStatusManager();
        // THEN
        assertSame(custom, first, "First call should return the custom manager");
        assertSame(first, second, "Subsequent calls must return the same custom manager");
    }

    @Test
    void secondSetStatusManagerReplacesFirst() {
        // GIVEN
        StatusManager first = mock(StatusManager.class);
        StatusManager second = mock(StatusManager.class);
        context.setStatusManager(first);
        // WHEN
        context.setStatusManager(second);
        StatusManager retrieved = context.getStatusManager();
        // THEN
        assertSame(second, retrieved, "The second call to setStatusManager should replace the first manager");
        assertNotSame(first, retrieved, "The previously set manager must no longer be returned");
    }

    @Test
    void statusManagerAfterResetRevertsToDefault() {
        // GIVEN a custom manager is set
        StatusManager custom = mock(StatusManager.class);
        context.setStatusManager(custom);
        assertSame(custom, context.getStatusManager(), "Pre‑condition: custom manager must be installed");
        // WHEN
        context.reset();
        StatusManager afterReset = context.getStatusManager();
        // THEN
        assertNotNull(afterReset, "StatusManager after reset must not be null");
        assertTrue(afterReset instanceof BasicStatusManager, "After reset, the StatusManager should be a BasicStatusManager");
        assertNotSame(custom, afterReset, "The manager after reset must be a different instance from the custom one");
    }

    @Test
    void statusManagerAfterResetIsConsistentOnRepeatedCalls() {
        // GIVEN a reset context
        context.reset();
        // WHEN
        StatusManager first = context.getStatusManager();
        StatusManager second = context.getStatusManager();
        // THEN
        assertSame(first, second, "Repeated calls after reset should return the same default StatusManager instance");
    }

    @Test
    void setStatusManagerNullThrowsException() {
        // The specification mentions IllegalArgumentException or NullPointerException.
        // We accept either by asserting that a RuntimeException (or subclass) is thrown.
        assertThrows(RuntimeException.class, () -> context.setStatusManager(null), "Setting a null StatusManager should throw an exception");
    }

    /**
     * Returns the current {@link StatusManager}.  If none has been set, a new
     * {@link BasicStatusManager} is created, stored and returned.
     *
     * @return the status manager (never {@code null})
     */
//     @Override
//     public synchronized StatusManager getStatusManager() {
//         if (sm == null) {
//             sm = new BasicStatusManager();
//         }
//         return sm;
//     }

    /**
     * Replaces the current {@link StatusManager} with the supplied one.
     *
     * @param statusManager the new manager; must not be {@code null}
     * @throws IllegalArgumentException if {@code statusManager} is {@code null}
     */
//     @Override
//     public synchronized void setStatusManager(StatusManager statusManager) {
//         if (statusManager == null) {
//             throw new IllegalArgumentException("StatusManager cannot be null");
//         }
//         this.sm = statusManager;
//     }

    /**
     * Resets the context to a clean state.  The original Logback implementation
     * clears many internal structures; for the scope of these tests we only need
     * to make sure that the {@link StatusManager} reverts to its default
     * implementation.
     *
     * <p>Clearing the reference forces {@link #getStatusManager()} to lazily
     * create a fresh {@link BasicStatusManager} on the next call.</p>
     */
//     @Override
//     public synchronized void reset() {
//         // --- existing reset logic (properties, objects, etc.) would be here ---
//         // For this kata we only need to reset the status manager.
//         this.sm = null;
//         // If a shutdown hook was registered we remove it – this mirrors the
//         // behaviour of the real Logback ContextBase.
//         removeShutdownHook();
//     }
}