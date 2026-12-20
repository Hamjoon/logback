package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PatternLayoutEncoderBase_setOutputPatternAsPresentationHeader_Test {

    private TestEncoder encoder;

    /**
     * Simple concrete encoder that records warning messages and counts invocations.
     */
    private static class TestEncoder extends PatternLayoutEncoderBase<String> {

        /**
         * The most recent warning message captured.
         */
        String warnedMessage = null;

        /**
         * Counter for how many times {@code addWarn} has been called.
         */
        int warnCount = 0;

        @Override
        public void addWarn(String msg) {
            // Capture the warning instead of delegating to the real status manager
            warnedMessage = msg;
            warnCount++;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder for each test
        encoder = new TestEncoder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        encoder = null;
    }

    @Test
    void shouldLogDeprecationWarningAndSetFlagWhenTrue() {
        // GIVEN
        assertFalse(encoder.isOutputPatternAsHeader(), "Pre‑condition: flag should be false before invocation");
        // WHEN
        encoder.setOutputPatternAsPresentationHeader(true);
        // THEN
        // 1. The deprecation warning must have been recorded
        assertNotNull(encoder.warnedMessage, "A warning message should have been emitted for the deprecated property");
        assertEquals("[outputPatternAsPresentationHeader] property is deprecated. Please use [outputPatternAsHeader] option instead.", encoder.warnedMessage, "Warning message content does not match the expected deprecation notice");
        assertEquals(1, encoder.warnCount, "addWarn should have been called exactly once");
        // 2. The underlying flag must reflect the supplied value
        assertTrue(encoder.isOutputPatternAsHeader(), "The outputPatternAsHeader flag should be true after setting true");
    }

    @Test
    void shouldLogDeprecationWarningAndSetFlagWhenFalse() {
        // GIVEN
        // set to true first to prove it can be switched
        encoder.setOutputPatternAsHeader(true);
        assertTrue(encoder.isOutputPatternAsHeader(), "Pre‑condition: flag should be true before invocation");
        // WHEN
        encoder.setOutputPatternAsPresentationHeader(false);
        // THEN
        assertNotNull(encoder.warnedMessage, "A warning message should have been emitted for the deprecated property");
        assertEquals("[outputPatternAsPresentationHeader] property is deprecated. Please use [outputPatternAsHeader] option instead.", encoder.warnedMessage, "Warning message content does not match the expected deprecation notice");
        assertEquals(1, encoder.warnCount, "addWarn should have been called exactly once");
        // The flag must now be false
        assertFalse(encoder.isOutputPatternAsHeader(), "The outputPatternAsHeader flag should be false after setting false");
    }

    @Test
    void shouldLogWarningEachInvocationWhenCalledTwice_falseThenTrue() {
        // FIRST INVOCATION: false
        encoder.setOutputPatternAsPresentationHeader(false);
        assertEquals(1, encoder.warnCount, "First call should produce one warning");
        assertFalse(encoder.isOutputPatternAsHeader(), "Flag should be false after first call with false");
        // SECOND INVOCATION: true
        encoder.setOutputPatternAsPresentationHeader(true);
        assertEquals(2, encoder.warnCount, "Second call should produce a second warning");
        assertTrue(encoder.isOutputPatternAsHeader(), "Flag should be true after second call with true");
        // The last captured warning must be the expected deprecation notice
        assertEquals("[outputPatternAsPresentationHeader] property is deprecated. Please use [outputPatternAsHeader] option instead.", encoder.warnedMessage, "Warning message content does not match the expected deprecation notice");
    }

    @Test
    void shouldLogWarningEachInvocationWhenCalledTwice_trueThenFalse() {
        // FIRST INVOCATION: true
        encoder.setOutputPatternAsPresentationHeader(true);
        assertEquals(1, encoder.warnCount, "First call should produce one warning");
        assertTrue(encoder.isOutputPatternAsHeader(), "Flag should be true after first call with true");
        // SECOND INVOCATION: false
        encoder.setOutputPatternAsPresentationHeader(false);
        assertEquals(2, encoder.warnCount, "Second call should produce a second warning");
        assertFalse(encoder.isOutputPatternAsHeader(), "Flag should be false after second call with false");
        // The last captured warning must be the expected deprecation notice
        assertEquals("[outputPatternAsPresentationHeader] property is deprecated. Please use [outputPatternAsHeader] option instead.", encoder.warnedMessage, "Warning message content does not match the expected deprecation notice");
    }
}
