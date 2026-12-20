package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatternLayoutEncoderBase_setOutputPatternAsPresentationHeader_Test {

    /**
     * The encoder under test – created as a spy so we can verify protected calls.
     */
    private PatternLayoutEncoderBase<String> encoderSpy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and then spy on it.
        PatternLayoutEncoderBase<String> realEncoder = new PatternLayoutEncoderBase<>();
        // NOTE:
        // PatternLayoutEncoderBase deliberately disallows setting a Layout via setLayout()
        // (it throws UnsupportedOperationException). The encoder does not need an
        // explicit Layout for the behaviour we are testing (setting the deprecated
        // flag), so we simply omit that call.
        // This avoids the UnsupportedOperationException observed in the original test.
        // Spy enables verification of the protected addWarn method.
        encoderSpy = Mockito.spy(realEncoder);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference – helps the garbage collector and isolates tests.
        encoderSpy = null;
    }

    @Test
    void whenSettingOutputPatternAsPresentationHeader_true_shouldLogWarningAndSetFlag() {
        // GIVEN
        final boolean expectedFlag = true;
        final String expectedWarning = "[outputPatternAsPresentationHeader] property is deprecated. Please use [outputPatternAsHeader] option instead.";
        // WHEN
        encoderSpy.setOutputPatternAsPresentationHeader(expectedFlag);
        // THEN
        // Verify that the deprecation warning was emitted.
        verify(encoderSpy).addWarn(expectedWarning);
        // Verify that the flag is stored and exposed via the public accessor.
        assertTrue(encoderSpy.isOutputPatternAsHeader(), "outputPatternAsHeader should be true after setting it to true");
        // The deprecated accessor should mirror the same value.
        assertTrue(encoderSpy.isOutputPatternAsPresentationHeader(), "isOutputPatternAsPresentationHeader should reflect the same state");
    }

    @Test
    void whenSettingOutputPatternAsPresentationHeader_false_shouldLogWarningAndClearFlag() {
        // GIVEN
        // First set true to ensure a state change.
        encoderSpy.setOutputPatternAsPresentationHeader(true);
        // Reset interactions so we only verify the second call.
        reset(encoderSpy);
        final boolean expectedFlag = false;
        final String expectedWarning = "[outputPatternAsPresentationHeader] property is deprecated. Please use [outputPatternAsHeader] option instead.";
        // WHEN
        encoderSpy.setOutputPatternAsPresentationHeader(expectedFlag);
        // THEN
        verify(encoderSpy).addWarn(expectedWarning);
        assertFalse(encoderSpy.isOutputPatternAsHeader(), "outputPatternAsHeader should be false after setting it to false");
        assertFalse(encoderSpy.isOutputPatternAsPresentationHeader(), "isOutputPatternAsPresentationHeader should reflect the same state");
    }
}
