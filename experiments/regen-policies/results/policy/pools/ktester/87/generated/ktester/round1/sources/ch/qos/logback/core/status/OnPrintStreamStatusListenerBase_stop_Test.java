package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OnPrintStreamStatusListenerBase_stop_Test {

    private TestListener listener;

    private PrintStream dummyPrintStream;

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
    }

    @BeforeEach
    void setupBeforeEach() {
        // A dummy PrintStream is sufficient – we never write to it in these tests.
        dummyPrintStream = new PrintStream(System.out);
        listener = new TestListener(dummyPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the listener does not keep any state between tests.
        listener = null;
        dummyPrintStream = null;
    }

    @Test
    @DisplayName("stop() should set isStarted to false when it was true")
    void stopWhenStarted() {
        // given – simulate a started listener
        // package‑private access is allowed in the same package
        listener.isStarted = true;
        // when
        listener.stop();
        // then
        assertFalse(listener.isStarted, "isStarted should be false after stop()");
    }

    @Test
    @DisplayName("stop() should leave isStarted false when it was already false")
    void stopWhenAlreadyStopped() {
        // given – listener is already stopped
        listener.isStarted = false;
        // when
        listener.stop();
        // then
        assertFalse(listener.isStarted, "isStarted should remain false after stop()");
    }

    @Test
    @DisplayName("stop() must not modify other state fields")
    void stopDoesNotAffectOtherFields() {
        // given – initialise other mutable fields with distinct values
        listener.resetResistant = true;
        listener.retrospectiveThresold = 12345L;
        listener.prefix = "TEST_PREFIX";
        // also set isStarted to true to ensure stop() runs its normal path
        listener.isStarted = true;
        // when
        listener.stop();
        // then – only isStarted changes; the rest stay unchanged
        assertFalse(listener.isStarted, "isStarted should be false after stop()");
        assertTrue(listener.resetResistant, "resetResistant must retain its original value");
        assertEquals(12345L, listener.retrospectiveThresold, "retrospectiveThresold must retain its original value");
        assertEquals("TEST_PREFIX", listener.prefix, "prefix must retain its original value");
    }
}
