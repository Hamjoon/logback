package ch.qos.logback.core.hook;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ShutdownHookBase}.
 *
 * <p>The suite covers:
 * <ul>
 *   <li>Public constructor</li>
 *   <li>Protected {@code stop()} method – normal behaviour, null context, exception propagation</li>
 *   <li>Verification that the informational status is recorded via {@code addInfo}</li>
 * </ul>
 *
 * <p>Because {@code ShutdownHookBase} is abstract, a minimal concrete subclass is defined
 * inside the test class.  No mocking frameworks are used – all collaborators are real
 * objects or tiny test‑specific implementations that fulfil the required interfaces.
 */
public class ShutdownHookBaseTest {

    /** Simple concrete implementation used only for exercising the protected {@code stop()} method. */
    private static class TestShutdownHook extends ShutdownHookBase implements Runnable {
        @Override
        public void run() {
            // No‑op – the test does not rely on the Runnable contract.
        }

        /** Expose the protected {@code stop()} method to the test code. */
        void invokeStop() {
            super.stop();
        }
    }

    /** Minimal {@link StatusManager} that records every {@link Status} it receives. */
    private static class RecordingStatusManager implements StatusManager {

        private final List<Status> recorded = new ArrayList<>();

        @Override
        public void add(Status status) {
            recorded.add(status);
        }

        // The remaining methods are not needed for the current tests; they are implemented as no‑ops.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, String s) {}
        @Override public void add(Status status, int i, String s, String s2) {}
        @Override public void add(Status status, int i, String s, Throwable t) {}
        @Override public void add(Status status, int i, String s, String s2, String s3) {}
        @Override public void add(Status status, int i, String s, String s2, Throwable t) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, Throwable t) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4, Throwable t) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4, String s5, Throwable t) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, Throwable t) {}
        @Override public void add(Status status, int i, String s, String... strings) {}
        @Override public void add(Status status, int i, Throwable t) {}
        @Override public void add(Status status) {}
        @Override public boolean isErrorFree() { return true; }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(recorded); }
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int i) {}
        @Override public void clear() { recorded.clear(); }
    }

    /** Subclass of {@link ContextBase} that throws a RuntimeException when {@code stop()} is invoked. */
    private static class ExplodingContext extends ContextBase {
        @Override
        public void stop() {
            throw new IllegalStateException("Intentional failure in stop()");
        }
    }

    // -------------------------------------------------------------------------
    //  1.  Public constructor – basic instantiation test
    // -------------------------------------------------------------------------

    @Test
    public void constructorCreatesInstance() {
        TestShutdownHook hook = new TestShutdownHook();
        assertNotNull("Instance should be created", hook);
    }

    // -------------------------------------------------------------------------
    //  2.  Normal behaviour of protected stop()
    // -------------------------------------------------------------------------

    @Test
    public void stopInvokesContextStopWhenContextIsContextBase() {
        // Arrange
        ContextBase ctx = new ContextBase();
        ctx.start();                     // make the context started
        TestShutdownHook hook = new TestShutdownHook();
        hook.setContext(ctx);            // ContextAwareBase#setContext

        // Act
        hook.invokeStop();

        // Assert
        assertFalse("ContextBase.stop() should have been called, leaving the context not started",
                ctx.isStarted());
    }

    @Test
    public void stopAddsInfoStatusMessage() {
        // Arrange
        ContextBase ctx = new ContextBase();
        RecordingStatusManager sm = new RecordingStatusManager();
        ctx.setStatusManager(sm);
        TestShutdownHook hook = new TestShutdownHook();
        hook.setContext(ctx);

        // Act
        hook.invokeStop();

        // Assert
        assertEquals("Exactly one status should have been recorded", 1, sm.getCopyOfStatusList().size());
        // The concrete Status implementation used by Logback stores the message; we only verify that a status exists.
    }

    // -------------------------------------------------------------------------
    //  3.  Edge‑case: null context
    // -------------------------------------------------------------------------

    @Test
    public void stopWithNullContextDoesNotThrow() {
        // Arrange
        TestShutdownHook hook = new TestShutdownHook();
        // No context is set – getContext() will return null.

        // Act / Assert
        try {
            hook.invokeStop();   // should be a no‑op apart from addInfo
        } catch (Exception e) {
            fail("stop() must not throw when context is null, but threw: " + e);
        }
    }

    // -------------------------------------------------------------------------
    //  4.  Edge‑case: context.stop() throws an exception – should propagate
    // -------------------------------------------------------------------------

    @Test(expected = IllegalStateException.class)
    public void stopPropagatesExceptionFromContextStop() {
        // Arrange
        ExplodingContext exploding = new ExplodingContext();
        TestShutdownHook hook = new TestShutdownHook();
        hook.setContext(exploding);

        // Act – the IllegalStateException from ExplodingContext.stop() must bubble up
        hook.invokeStop();
    }

    // -------------------------------------------------------------------------
    //  5.  Public methods inherited from ContextAware (sanity check)
    // -------------------------------------------------------------------------

    @Test
    public void setAndGetContextWorkCorrectly() {
        TestShutdownHook hook = new TestShutdownHook();
        ContextBase ctx = new ContextBase();
        hook.setContext(ctx);
        assertSame("getContext() should return the instance previously set", ctx, hook.getContext());
    }

    @Test
    public void addInfoDoesNotThrowWhenStatusManagerIsNull() {
        // ContextAwareBase adds a status via its StatusManager; if none is set, the call should still be safe.
        TestShutdownHook hook = new TestShutdownHook();
        // No StatusManager attached to any context.
        try {
            hook.addInfo("message without a status manager");
        } catch (Exception e) {
            fail("addInfo should tolerate a null StatusManager, but threw: " + e);
        }
    }
}
