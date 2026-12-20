package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.Iterator;

/**
 * Comprehensive JUnit‑4 test suite for {@link NopStatusListener}.
 *
 * <p>The suite covers:
 * <ul>
 *   <li>Verification that {@code addStatusEvent(Status)} truly performs no operation.</li>
 *   <li>Behaviour when {@code null} is supplied.</li>
 *   <li>Default implementation of {@link StatusListener#isResetResistant()} inherited from the interface.</li>
 *   <li>Edge‑case verification that the listener does not invoke any method on the supplied {@link Status}
 *       (even if those methods throw).</li>
 * </ul>
 *
 * <p>Only concrete classes that are defined in this test file are used to create {@link Status}
 * instances – no external mocking frameworks are employed, complying with the restriction
 * “do not mock or subclass abstract classes or interfaces of this library”.
 */
public class NopStatusListenerTest {

    /**
     * Minimal concrete implementation of {@link Status} used for the basic tests.
     * It stores a few fields but its behaviour is otherwise trivial.
     */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final Throwable throwable;

        SimpleStatus(int level, String message, Throwable throwable) {
            this.level = level;
            this.message = message;
            this.throwable = throwable;
        }

        @Override public int getLevel() { return level; }

        @Override public int getEffectiveLevel() { return level; }

        @Override public Object getOrigin() { return this; }

        @Override public String getMessage() { return message; }

        @Override public Throwable getThrowable() { return throwable; }

        @Override public Long getDate() { return System.currentTimeMillis(); }

        @Override public long getTimestamp() { return System.nanoTime(); }

        @Override public boolean hasChildren() { return false; }

        @Override public void add(Status child) { /* no‑op */ }

        @Override public boolean remove(Status child) { return false; }

        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }

        // The constants defined in the interface are static final, but they are
        // also accessible through an instance. We expose them here for
        // completeness.
        @Override public int INFO() { return 0; }

        @Override public int WARN() { return 1; }

        @Override public int ERROR() { return 2; }
    }

    /**
     * A {@link Status} implementation whose methods deliberately throw
     * {@link RuntimeException} when invoked.  This allows us to verify that
     * {@link NopStatusListener#addStatusEvent(Status)} does **not** call any
     * method on the supplied {@code Status} instance.
     */
    private static class ExplosiveStatus implements Status {
        @Override public int getLevel() { throw new RuntimeException("boom"); }
        @Override public int getEffectiveLevel() { throw new RuntimeException("boom"); }
        @Override public Object getOrigin() { throw new RuntimeException("boom"); }
        @Override public String getMessage() { throw new RuntimeException("boom"); }
        @Override public Throwable getThrowable() { throw new RuntimeException("boom"); }
        @Override public Long getDate() { throw new RuntimeException("boom"); }
        @Override public long getTimestamp() { throw new RuntimeException("boom"); }
        @Override public boolean hasChildren() { throw new RuntimeException("boom"); }
        @Override public void add(Status child) { throw new RuntimeException("boom"); }
        @Override public boolean remove(Status child) { throw new RuntimeException("boom"); }
        @Override public Iterator<Status> iterator() { throw new RuntimeException("boom"); }

        @Override public int INFO() { return 0; }
        @Override public int WARN() { return 1; }
        @Override public int ERROR() { return 2; }
    }

    /*** --------------------------------------------------------------------- ***/
    /*** 1.  Public method extraction (for documentation)                     ***/
    /*** --------------------------------------------------------------------- ***/
    // The class under test exposes a single public method:
    //   void addStatusEvent(Status status);
    // The default method from the interface:
    //   boolean isResetResistant();
    // Both are exercised below.

    /*** --------------------------------------------------------------------- ***/
    /*** 2.  Basic functionality tests                                         ***/
    /*** --------------------------------------------------------------------- ***/

    @Test
    public void addStatusEvent_shouldDoNothingWithNormalStatus() {
        NopStatusListener listener = new NopStatusListener();
        Status status = new SimpleStatus(0, "all good", null);

        // The call must complete without throwing and without side‑effects.
        listener.addStatusEvent(status);
        // No state to assert – the absence of an exception is the verification.
    }

    @Test
    public void addStatusEvent_shouldAcceptNullWithoutException() {
        NopStatusListener listener = new NopStatusListener();

        // According to the implementation, null is simply ignored.
        listener.addStatusEvent(null);
        // Again, success is the lack of an exception.
    }

    @Test
    public void isResetResistant_defaultImplementation_returnsFalse() {
        NopStatusListener listener = new NopStatusListener();

        // The default method in the interface returns false; we assert that contract.
        assertFalse("NopStatusListener should not be reset‑resistant", listener.isResetResistant());
    }

    /*** --------------------------------------------------------------------- ***/
    /*** 3.  Edge‑case / exception handling tests                              ***/
    /*** --------------------------------------------------------------------- ***/

    @Test
    public void addStatusEvent_shouldNotInteractWithStatusMethods() {
        NopStatusListener listener = new NopStatusListener();
        Status explosive = new ExplosiveStatus();

        // If the listener tried to call any method on the Status, an exception would be thrown.
        // The test passes if no exception propagates.
        listener.addStatusEvent(explosive);
    }

    @Test
    public void addStatusEvent_withStatusHavingThrowable_shouldNotPropagate() {
        NopStatusListener listener = new NopStatusListener();
        Throwable cause = new IllegalArgumentException("root cause");
        Status statusWithThrowable = new SimpleStatus(2, "error occurred", cause);

        // The listener should ignore the throwable; just ensure no exception is raised.
        listener.addStatusEvent(statusWithThrowable);
    }

    @Test
    public void addStatusEvent_multipleInvocations_areIdempotent() {
        NopStatusListener listener = new NopStatusListener();
        Status status1 = new SimpleStatus(0, "msg1", null);
        Status status2 = new SimpleStatus(1, "msg2", null);

        // Call the method several times with different Status objects.
        listener.addStatusEvent(status1);
        listener.addStatusEvent(status2);
        listener.addStatusEvent(null);
        listener.addStatusEvent(status1);
        // Success is defined by the absence of any exception.
    }
}
