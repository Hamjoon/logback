package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutEncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code setOutputPatternAsHeader(boolean)} method of
 * {@link PatternLayoutEncoderBase}. The test verifies that the internal
 * flag is correctly updated and can be observed via the corresponding
 * {@code isOutputPatternAsHeader()} accessor.
 */
public class PatternLayoutEncoderBase_setOutputPatternAsHeader_4_SBTest {

    @Test
    public void testSetOutputPatternAsHeader() {
        // Create a mock of the abstract class that calls real methods.
        PatternLayoutEncoderBase<?> encoder =
                Mockito.mock(PatternLayoutEncoderBase.class, Mockito.CALLS_REAL_METHODS);

        // Default value should be false (as per Logback's implementation).
        assertFalse("Default outputPatternAsHeader should be false", encoder.isOutputPatternAsHeader());

        // Set to true and verify.
        encoder.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setting true", encoder.isOutputPatternAsHeader());

        // Set back to false and verify.
        encoder.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after setting false", encoder.isOutputPatternAsHeader());
    }
}
