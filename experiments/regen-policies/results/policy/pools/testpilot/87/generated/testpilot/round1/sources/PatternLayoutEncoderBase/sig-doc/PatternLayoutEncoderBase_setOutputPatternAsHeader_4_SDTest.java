package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutEncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PatternLayoutEncoderBase#setOutputPatternAsHeader(boolean)}.
 */
public class PatternLayoutEncoderBase_setOutputPatternAsHeader_4_SDTest {

    @Test
    public void testSetOutputPatternAsHeader() {
        // Create a real‑method mock of the abstract class.
        PatternLayoutEncoderBase<Object> encoder =
                Mockito.mock(PatternLayoutEncoderBase.class, Mockito.CALLS_REAL_METHODS);

        // The default value should be false.
        assertFalse("Default outputPatternAsHeader should be false", encoder.isOutputPatternAsHeader());

        // Set to true and verify.
        encoder.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setting true", encoder.isOutputPatternAsHeader());

        // Set back to false and verify.
        encoder.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after setting false", encoder.isOutputPatternAsHeader());
    }
}
