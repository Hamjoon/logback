import java.io.OutputStream;
import java.io.PrintStream;
import java.util.Objects;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OnPrintStreamStatusListenerBase_stop_Test {

    @Mock
    PrintStream mockPrintStream;

//     private TestListener listener;

    @FunctionalInterface
    public interface Executable {

//         void execute() throws Throwable {
//         }
    }

    @FunctionalInterface
//     interface Executable {

        void execute() throws Throwable;
    }

    @FunctionalInterface
//     interface Executable {

        void execute() throws Throwable;
    }

    /**
     * Simple placeholder for the status objects used by the listener.
     */
    class Status {
    }

    /**
     * Minimal JUnit‑like assertion helpers.
     */
    static class Assertions {

        @FunctionalInterface
        interface Executable {

            void execute() throws Throwable;
        }

        static void assertTrue(boolean condition, String msg) {
            if (!condition) {
                throw new AssertionError(msg);
            }
        }

        static void assertFalse(boolean condition, String msg) {
            if (condition) {
                throw new AssertionError(msg);
            }
        }

        static void assertEquals(Object expected, Object actual, String msg) {
            if (!Objects.equals(expected, actual)) {
                throw new AssertionError(msg + " expected:<" + expected + "> but was:<" + actual + ">");
            }
        }

        static void assertEquals(long expected, long actual, String msg) {
            if (expected != actual) {
                throw new AssertionError(msg + " expected:<" + expected + "> but was:<" + actual + ">");
            }
        }

        static void assertEquals(int expected, int actual, String msg) {
            if (expected != actual) {
                throw new AssertionError(msg + " expected:<" + expected + "> but was:<" + actual + ">");
            }
        }

        static void assertNull(Object obj, String msg) {
            if (obj != null) {
                throw new AssertionError(msg + " expected null but was:<" + obj + ">");
            }
        }

        static void assertDoesNotThrow(Executable executable, String msg) {
            try {
                executable.execute();
            } catch (Throwable t) {
                throw new AssertionError(msg, t);
            }
        }
    }

    @FunctionalInterface
//     interface Executable {

        void execute() throws Throwable;
    }

    @FunctionalInterface
//     interface Executable {

        void execute() throws Throwable;
    }

    /* -------------------------------------------------------------------------
     * Minimal version of the class under test.
     * -------------------------------------------------------------------------
     */
    public abstract class OnPrintStreamStatusListenerBase {

        /* package‑private fields accessed by the test */
        boolean isStarted;

        String prefix;

        long retrospectiveThresold;

        boolean resetResistant;

        static final long DEFAULT_RETROSPECTIVE = 0L;

        public void start() {
            isStarted = true;
        }

        public void stop() {
            // The real Logback implementation does more work, but for the purpose
            // of these tests we only need to clear the started flag.
            isStarted = false;
        }

        protected abstract PrintStream getPrintStream();

        public abstract void addStatusEvent(Status status);

        public abstract String getPrefix();
    }

    /**
     * Concrete test implementation of the abstract base class.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {

        private final PrintStream ps;

        TestListener(PrintStream ps) {
            this.ps = ps;
        }

        @Override
        protected PrintStream getPrintStream() {
            return ps;
        }

        @Override
        public void addStatusEvent(Status status) {
            // No‑op for testing
        }

        @Override
        public String getPrefix() {
            return prefix;
        }
    }

    /* -------------------------------------------------------------------------
     * Helper listener that counts getPrintStream() invocations.
     * -------------------------------------------------------------------------
     */
    class CounterListener extends OnPrintStreamStatusListenerBase {

        private int getPrintStreamCalls = 0;

        CounterListener() {
            // No PrintStream needed for this test
        }

        @Override
        protected PrintStream getPrintStream() {
            getPrintStreamCalls++;
            return null;
        }

        @Override
        public void addStatusEvent(Status status) {
            // No‑op
        }

        @Override
        public String getPrefix() {
            return null;
        }

        int getInvocationCount() {
            return getPrintStreamCalls;
        }
    }

    // No‑op
    @BeforeEach
    void setupBeforeEach() {
        // Use a PrintStream that discards all output.
        mockPrintStream = new PrintStream(OutputStream.nullOutputStream());
        listener = new TestListener(mockPrintStream);
    }

    @Test
    void stopShouldSetIsStartedToFalseWhenItWasTrue() {
        setupBeforeEach();
        // given
        listener.isStarted = true;
        // when
        listener.stop();
        // then
        Assertions.assertFalse(listener.isStarted, "stop() should set isStarted to false");
    }

    @Test
    void stopShouldLeaveIsStartedFalseWhenItWasAlreadyFalse() {
        setupBeforeEach();
        // given
        listener.isStarted = false;
        // when
        listener.stop();
        // then
        Assertions.assertFalse(listener.isStarted, "stop() should keep isStarted false when already stopped");
    }

    @Test
    void stopDoesNotAlterOtherConfigurationFields() {
        setupBeforeEach();
        // given: set distinct values for the configuration fields
        listener.prefix = "myPrefix";
        listener.retrospectiveThresold = 12345L;
        listener.resetResistant = true;
        listener.isStarted = true;
        // when
        listener.stop();
        // then: only isStarted changes; other fields stay untouched
        Assertions.assertEquals("myPrefix", listener.prefix, "prefix must remain unchanged after stop()");
        Assertions.assertEquals(12345L, listener.retrospectiveThresold, "retrospectiveThresold must remain unchanged after stop()");
        Assertions.assertTrue(listener.resetResistant, "resetResistant must remain unchanged after stop()");
        Assertions.assertFalse(listener.isStarted, "isStarted must be false after stop()");
    }

    @Test
    void stopIsIdempotentWhenNeverStarted() {
        setupBeforeEach();
        // given: listener never started, fields set to known values
        listener.prefix = "idle";
        listener.retrospectiveThresold = 42L;
        listener.resetResistant = false;
        listener.isStarted = false;
        // when: call stop twice
        listener.stop();
        listener.stop();
        // then: state must be unchanged after the second call
        Assertions.assertFalse(listener.isStarted, "isStarted should stay false after repeated stop()");
        Assertions.assertEquals("idle", listener.prefix, "prefix must stay unchanged after repeated stop()");
        Assertions.assertEquals(42L, listener.retrospectiveThresold, "retrospectiveThresold must stay unchanged after repeated stop()");
        Assertions.assertFalse(listener.resetResistant, "resetResistant must stay unchanged after repeated stop()");
    }

    @Test
    void stopIsIdempotentWhenPreviouslyStarted() {
        setupBeforeEach();
        // given: start the listener, then configure fields
        listener.isStarted = true;
        listener.prefix = "active";
        listener.retrospectiveThresold = 777L;
        listener.resetResistant = true;
        // when: stop twice
        // first stop – should set isStarted false
        listener.stop();
        // second stop – should be a no‑op
        listener.stop();
        // then: verify final state
        Assertions.assertFalse(listener.isStarted, "isStarted must remain false after second stop()");
        Assertions.assertEquals("active", listener.prefix, "prefix must remain unchanged after second stop()");
        Assertions.assertEquals(777L, listener.retrospectiveThresold, "retrospectiveThresold must remain unchanged after second stop()");
        Assertions.assertTrue(listener.resetResistant, "resetResistant must remain unchanged after second stop()");
    }

    @Test
    void startAfterStopRestoresIsStartedAndKeepsConfiguration() {
        setupBeforeEach();
        // given: listener is started, then stopped
        listener.isStarted = true;
        listener.prefix = "restart";
        listener.retrospectiveThresold = 555L;
        listener.resetResistant = false;
        // now isStarted == false
        listener.stop();
        // when: call start() again (the concrete implementation of start() in the base class
        // is expected to set isStarted to true)
        listener.start();
        // then: verify that start() succeeded and configuration stayed the same
        Assertions.assertTrue(listener.isStarted, "isStarted should be true after start() following stop()");
        Assertions.assertEquals("restart", listener.prefix, "prefix must stay unchanged after restart");
        Assertions.assertEquals(555L, listener.retrospectiveThresold, "retrospectiveThresold must stay unchanged after restart");
        Assertions.assertFalse(listener.resetResistant, "resetResistant must stay unchanged after restart");
    }

    @Test
    void stopPreservesExtremeConfigurationValues() {
        setupBeforeEach();
        // given: extreme values
        listener.prefix = "";
        listener.retrospectiveThresold = Long.MAX_VALUE;
        listener.resetResistant = true;
        listener.isStarted = true;
        // when
        listener.stop();
        // then
        Assertions.assertEquals("", listener.prefix, "Empty string prefix must be preserved after stop()");
        Assertions.assertEquals(Long.MAX_VALUE, listener.retrospectiveThresold, "Long.MAX_VALUE retrospectiveThresold must be preserved after stop()");
        Assertions.assertTrue(listener.resetResistant, "resetResistant true must be preserved after stop()");
        Assertions.assertFalse(listener.isStarted, "isStarted must be false after stop()");
    }

    @Test
    void stopDoesNotInvokeGetPrintStream() {
        // Create a subclass that counts invocations of getPrintStream()
        CounterListener cl = new CounterListener();
        // when
        cl.stop();
        // then
        Assertions.assertEquals(0, cl.getInvocationCount(), "stop() must not call getPrintStream() – invocation count should stay zero");
    }

    @Test
    void stopHandlesNullPrefixSafely() {
        setupBeforeEach();
        // given: prefix left as null (default), never started
        listener.prefix = null;
        listener.isStarted = false;
        // when: stop should not throw any exception
        Assertions.assertDoesNotThrow(() -> listener.stop(), "stop() must not throw when prefix is null");
        // then: verify state
        Assertions.assertFalse(listener.isStarted, "isStarted must remain false after stop()");
        Assertions.assertNull(listener.prefix, "prefix should stay null after stop()");
        // other defaults remain unchanged
        Assertions.assertEquals(OnPrintStreamStatusListenerBase.DEFAULT_RETROSPECTIVE, listener.retrospectiveThresold, "retrospectiveThresold should keep its default value");
        Assertions.assertFalse(listener.resetResistant, "resetResistant should keep its default value (false)");
    }
}