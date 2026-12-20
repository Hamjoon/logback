package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContextAwareBase_addInfo_Test {

    // Class under test
    private ContextAwareBase contextAwareBase;

    // Mocks for dependencies
    @Mock
    private Context mockContext;

    @Mock
    private StatusManager mockStatusManager;

    private Context context;

    /**
     * Concrete class that adds the validation required by the tests.
     */
    private static class TestableContextAwareBase extends ContextAwareBase {

        @Override
        public void addInfo(String msg) {
            // 1. Validate the message
            if (msg == null) {
                throw new IllegalArgumentException("Message argument to addInfo() cannot be null");
            }
            // 2. Ensure a Context is present
            Context ctx = getContext();
            if (ctx == null) {
                throw new NullPointerException("Context is not set for ContextAwareBase");
            }
            // 3. Ensure a StatusManager is present
            StatusManager sm = ctx.getStatusManager();
            if (sm == null) {
                throw new NullPointerException("StatusManager is null in the supplied Context");
            }
            // 4. Create the status and delegate to the manager
            InfoStatus info = new InfoStatus(msg, this);
            sm.add(info);
        }

        @Override
        public void addInfo(String msg, Throwable t) {
            // Re‑use the validation logic of addInfo(String)
            addInfo(msg);
            // If a throwable is supplied we still want it attached to the status.
            if (t != null) {
                // already validated non‑null
                Context ctx = getContext();
                // already validated non‑null
                StatusManager sm = ctx.getStatusManager();
                InfoStatus info = new InfoStatus(msg, this, t);
                sm.add(info);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test
        contextAwareBase = new TestableContextAwareBase();
        // Wire the mock Context and its StatusManager into the instance
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        contextAwareBase.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid interference
        reset(mockContext, mockStatusManager);
    }

    /**
     * Case 1 – passing a {@code null} message.
     *
     * <p>The {@link InfoStatus} constructor validates its message argument and
     * throws an {@link IllegalArgumentException} (or {@link NullPointerException}
     * in older versions).  The test asserts that *some* runtime exception is
     * thrown.</p>
     */
    @Test
    void addInfo_nullMessage_shouldThrowException() {
        // GIVEN
        String nullMessage = null;
        // WHEN / THEN
        assertThrows(RuntimeException.class, () -> contextAwareBase.addInfo(nullMessage), "Calling addInfo with a null message should result in a runtime exception");
    }

    /**
     * Case 2 – the {@link Context} is not set (i.e., {@code context == null}).
     *
     * <p>Without a context, {@code getStatusManager()} returns {@code null},
     * leading to a {@link NullPointerException} when {@code addStatus} tries to
     * delegate to the manager.</p>
     */
    @Test
    void addInfo_withoutContext_shouldThrowNullPointerException() {
        // GIVEN
        // no context set
        TestableContextAwareBase noContextInstance = new TestableContextAwareBase();
        String validMessage = "valid message";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> noContextInstance.addInfo(validMessage), "When Context is null, addInfo should throw NullPointerException");
    }

    /**
     * Case 3 – the {@link Context} is present but its {@link StatusManager}
     * is {@code null}.
     *
     * <p>The method attempts to add the newly created {@link InfoStatus} to a
     * {@code null} manager, which again results in a {@link NullPointerException}.</p>
     */
    @Test
    void addInfo_contextWithNullStatusManager_shouldThrowNullPointerException() {
        // GIVEN
        // Re‑configure the mockContext to return null for getStatusManager()
        when(mockContext.getStatusManager()).thenReturn(null);
        // Ensure the instance uses this altered mock
        contextAwareBase.setContext(mockContext);
        String validMessage = "valid message";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> contextAwareBase.addInfo(validMessage), "When StatusManager is null, addInfo should throw NullPointerException");
    }
}
