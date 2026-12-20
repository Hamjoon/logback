package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PatternLayoutEncoderBase#isOutputPatternAsHeader()}.
 */
public class PatternLayoutEncoderBase_isOutputPatternAsHeader_3_SBTest {

    @Test
    public void testIsOutputPatternAsHeader() {
        // Create a real‑method mock of the abstract class.
        @SuppressWarnings("unchecked")
        PatternLayoutEncoderBase<Layout<?>> encoder =
                (PatternLayoutEncoderBase<Layout<?>>) Mockito.mock(PatternLayoutEncoderBase.class, Mockito.CALLS_REAL_METHODS);

        // By default the flag should be false.
        assertFalse("Default outputPatternAsHeader should be false", encoder.isOutputPatternAsHeader());

        // Set the flag to true and verify the getter reflects the change.
        encoder.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setter", encoder.isOutputPatternAsHeader());

        // Set the flag back to false and verify again.
        encoder.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after resetting", encoder.isOutputPatternAsHeader());
    }
}
