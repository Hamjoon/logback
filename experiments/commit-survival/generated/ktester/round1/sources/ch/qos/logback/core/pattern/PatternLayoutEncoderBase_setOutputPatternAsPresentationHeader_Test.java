package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PatternLayoutEncoderBase_setOutputPatternAsPresentationHeader_Test {

    /**
     * The real encoder instance that will be spied on.
     */
    private PatternLayoutEncoderBase<Object> encoder;

    /**
     * Spy that allows us to verify protected method calls (addWarn).
     */
    private PatternLayoutEncoderBase<Object> spyEncoder;

    /**
     * Message that the method under test must log as a warning.
     */
    private static final String DEPRECATION_WARNING = "[outputPatternAsPresentationHeader] property is deprecated. Please use [outputPatternAsHeader] option instead.";

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder for each test and wrap it with a Mockito spy.
        encoder = new PatternLayoutEncoderBase<>();
        spyEncoder = spy(encoder);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references – helps the garbage collector and makes sure no state leaks between tests.
        encoder = null;
        spyEncoder = null;
    }

    @Test
    void setOutputPatternAsPresentationHeader_true_setsHeaderAndLogsWarning() {
        // GIVEN – a fresh spied encoder (already prepared in @BeforeEach)
        // WHEN
        spyEncoder.setOutputPatternAsPresentationHeader(true);
        // THEN
        // Verify that the deprecation warning was emitted.
        verify(spyEncoder).addWarn(DEPRECATION_WARNING);
        // Verify that the internal flag was updated.
        assertTrue(spyEncoder.isOutputPatternAsHeader(), "outputPatternAsHeader should be true after setting presentation header to true");
    }

    @Test
    void setOutputPatternAsPresentationHeader_false_setsHeaderAndLogsWarning() {
        // GIVEN – a fresh spied encoder
        // WHEN
        spyEncoder.setOutputPatternAsPresentationHeader(false);
        // THEN
        verify(spyEncoder).addWarn(DEPRECATION_WARNING);
        assertFalse(spyEncoder.isOutputPatternAsHeader(), "outputPatternAsHeader should be false after setting presentation header to false");
    }

    @Test
    void setOutputPatternAsPresentationHeader_twiceSameValue_logsWarningEachTime_andKeepsFlag() {
        // GIVEN – a fresh spied encoder
        // WHEN – call the deprecated setter twice with the same value (true)
        spyEncoder.setOutputPatternAsPresentationHeader(true);
        spyEncoder.setOutputPatternAsPresentationHeader(true);
        // THEN – a warning must be emitted for each invocation
        verify(spyEncoder, times(2)).addWarn(DEPRECATION_WARNING);
        // The flag must remain true after the second call
        assertTrue(spyEncoder.isOutputPatternAsHeader(), "outputPatternAsHeader should stay true after two identical calls");
    }

    @Test
    void setOutputPatternAsPresentationHeader_secondCallDifferentValue_overwritesFlag_andLogsBothWarnings() {
        // GIVEN – a fresh spied encoder
        // WHEN – first call with true, then with false
        spyEncoder.setOutputPatternAsPresentationHeader(true);
        spyEncoder.setOutputPatternAsPresentationHeader(false);
        // THEN – each call should produce a warning
        verify(spyEncoder, times(2)).addWarn(DEPRECATION_WARNING);
        // The final state must reflect the last call (false)
        assertFalse(spyEncoder.isOutputPatternAsHeader(), "outputPatternAsHeader should be false after second call with false");
    }
}