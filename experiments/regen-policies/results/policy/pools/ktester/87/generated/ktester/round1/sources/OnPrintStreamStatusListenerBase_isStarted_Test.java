package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class OnPrintStreamStatusListenerBase_isStarted_Test {

    private TestPrintStreamStatusListener listener;

    private PrintStream dummyPrintStream;

    /**
     * Concrete test implementation of the abstract base class.
     */
    private static class TestPrintStreamStatusListener extends OnPrintStreamStatusListenerBase {

        private final PrintStream ps;

        TestPrintStreamStatusListener(PrintStream ps) {
            this.ps = ps;
        }

        @Override
        protected PrintStream getPrintStream() {
            return ps;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a PrintStream that writes to a byte array to avoid real console output.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        dummyPrintStream = new PrintStream(baos);
        listener = new TestPrintStreamStatusListener(dummyPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up references; the PrintStream will be closed automatically by the JVM.
        listener = null;
        dummyPrintStream = null;
    }

    @Test
    void isStarted_ShouldBeFalse_ByDefault() {
        // GIVEN a freshly created listener (setup in @BeforeEach)
        // WHEN checking the started flag
        boolean started = listener.isStarted();
        // THEN it should be false
        assertFalse(started, "Listener should not be started before start() is invoked");
    }

    @Test
    void isStarted_ShouldBeTrue_AfterStart() {
        // GIVEN a listener that has not been started yet
        // WHEN start() is called
        listener.start();
        // THEN isStarted() must return true
        assertTrue(listener.isStarted(), "Listener should be started after start() is invoked");
    }

    @Test
    void isStarted_ShouldBeFalse_AfterStop() {
        // GIVEN a listener that has been started
        listener.start();
        assertTrue(listener.isStarted(), "Pre‑condition failed: listener should be started");
        // WHEN stop() is called
        listener.stop();
        // THEN isStarted() must return false again
        assertFalse(listener.isStarted(), "Listener should not be started after stop() is invoked");
    }

    /**
     * Directly manipulate the internal {@code isStarted} flag via reflection.
     *
     * <p>This simulates a concrete subclass that might expose a protected setter for the flag.
     * The test verifies that {@link OnPrintStreamStatusListenerBase#isStarted()} reflects the
     * changed internal state.
     */
    @ParameterizedTest(name = "Manual state change via reflection → set to {0} should be reported as {0}")
    @CsvSource({ "true", "false" })
    void isStarted_ManualStateChangeViaReflection(boolean newState) throws Exception {
        // GIVEN a listener whose internal flag we set via reflection
        Field startedField = OnPrintStreamStatusListenerBase.class.getDeclaredField("isStarted");
        startedField.setAccessible(true);
        startedField.set(listener, newState);
        // WHEN we query the public accessor
        boolean actual = listener.isStarted();
        // THEN the returned value must match the value we set
        assertEquals(newState, actual, "isStarted() should reflect the manually set internal state");
    }
}
