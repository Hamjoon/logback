package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;

// ---------------------------------------------------------------------------
// Test class OnPrintStreamStatusListenerBase_isResetResistant_Test#isResetResistant()
// ---------------------------------------------------------------------------
@ExtendWith(MockitoExtension.class)
class OnPrintStreamStatusListenerBase_isResetResistant_Test {

    // -----------------------------------------------------------------------
    @Mock
    private PrintStream mockPrintStream;

    private TestPrintStreamStatusListener listener;

    // -----------------------------------------------------------------------
    private static class TestPrintStreamStatusListener extends OnPrintStreamStatusListenerBase {

        private final PrintStream printStream;

        TestPrintStreamStatusListener(PrintStream printStream) {
            this.printStream = printStream;
        }

        @Override
        protected PrintStream getPrintStream() {
            return printStream;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh listener before each test
        listener = new TestPrintStreamStatusListener(mockPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC in larger suites
        listener = null;
    }

    @Test
    void defaultIsResetResistant_isFalse() {
        // GIVEN – a freshly created listener (setup in @BeforeEach)
        // WHEN
        boolean result = listener.isResetResistant();
        // THEN
        assertFalse(result, "A new listener should not be reset‑resistant by default");
    }

    @Test
    void setResetResistant_toTrue_returnsTrue() {
        // GIVEN
        listener.setResetResistant(true);
        // WHEN
        boolean result = listener.isResetResistant();
        // THEN
        assertTrue(result, "After setting resetResistant to true, isResetResistant() must return true");
    }

    @Test
    void setResetResistant_toTrueThenFalse_returnsFalse() {
        // GIVEN
        listener.setResetResistant(true);
        assertTrue(listener.isResetResistant(), "Pre‑condition check – should be true after first set");
        // WHEN
        listener.setResetResistant(false);
        boolean result = listener.isResetResistant();
        // THEN
        assertFalse(result, "After resetting to false, isResetResistant() must return false");
    }

    @Test
    void isResetResistant_beforeStart_returnsDefaultFalse() {
        // GIVEN – listener not started (default state)
        // WHEN
        boolean result = listener.isResetResistant();
        // THEN
        assertFalse(result, "Calling isResetResistant() before start should still return default false");
    }

    @Test
    void isResetResistant_afterStart_whenSetTrue_returnsTrue() {
        // GIVEN
        listener.setResetResistant(true);
        // start the listener
        listener.start();
        // WHEN
        boolean result = listener.isResetResistant();
        // THEN
        assertTrue(result, "After start, with resetResistant set to true, isResetResistant() should return true");
    }

    @Test
    void repeatedlySetResetResistant_true_staysTrue() {
        // GIVEN – repeatedly invoke the setter
        for (int i = 0; i < 5; i++) {
            listener.setResetResistant(true);
            assertTrue(listener.isResetResistant(), "After iteration " + i + ", isResetResistant() must be true");
        }
    }

    @Test
    void setTrue_start_thenSetFalse_returnsFalse() {
        // GIVEN
        listener.setResetResistant(true);
        listener.start();
        // WHEN
        listener.setResetResistant(false);
        boolean result = listener.isResetResistant();
        // THEN
        assertFalse(result, "Setting to false after start must be reflected by isResetResistant()");
    }

    @Test
    void setTrue_start_stop_stillTrue() {
        // GIVEN
        listener.setResetResistant(true);
        listener.start();
        listener.stop();
        // WHEN
        boolean result = listener.isResetResistant();
        // THEN
        assertTrue(result, "stop() must not alter resetResistant flag");
    }

    @Test
    void setTrue_changeOtherProperties_stillTrue() {
        // GIVEN
        listener.setResetResistant(true);
        listener.setPrefix("myPrefix");
        listener.setRetrospective(1234L);
        // WHEN
        boolean result = listener.isResetResistant();
        // THEN
        assertTrue(result, "Changing unrelated properties must not affect resetResistant");
    }

    @Test
    void toggleBeforeStart_reflectsLastValueAfterStart() {
        // GIVEN
        listener.setResetResistant(true);
        // last value = false
        listener.setResetResistant(false);
        listener.start();
        // WHEN
        boolean result = listener.isResetResistant();
        // THEN
        assertFalse(result, "After start, isResetResistant() should reflect the last set value (false)");
    }

    @Test
    void setFalse_startStop_thenSetTrue_returnsTrue() {
        // GIVEN
        listener.setResetResistant(false);
        listener.start();
        listener.stop();
        // WHEN
        listener.setResetResistant(true);
        boolean result = listener.isResetResistant();
        // THEN
        assertTrue(result, "Setting to true after a start/stop cycle must be reflected");
    }

    @Test
    void anonymousSubclass_setTrue_returnsTrue() {
        // GIVEN – an anonymous concrete subclass
        OnPrintStreamStatusListenerBase anonymousListener = new OnPrintStreamStatusListenerBase() {

            @Override
            protected PrintStream getPrintStream() {
                return mockPrintStream;
            }
        };
        anonymousListener.setResetResistant(true);
        // WHEN
        boolean result = anonymousListener.isResetResistant();
        // THEN
        assertTrue(result, "Anonymous subclass should inherit correct isResetResistant behavior");
    }
}
