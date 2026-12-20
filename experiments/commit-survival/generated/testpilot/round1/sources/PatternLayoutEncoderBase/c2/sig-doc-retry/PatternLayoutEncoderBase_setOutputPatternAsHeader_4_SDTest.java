package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PatternLayoutEncoderBase#setOutputPatternAsHeader(boolean)}.
 */
public class PatternLayoutEncoderBase_setOutputPatternAsHeader_4_SDTest {

    @Test
    public void testSetOutputPatternAsHeader() {
        // Create a minimal concrete subclass of the abstract PatternLayoutEncoderBase
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<Object>() {
            @SuppressWarnings("unchecked")
            @Override
            protected PatternLayoutBase<Object> getLayout() {
                // The layout is not used in this test, so a mock is sufficient.
                return (PatternLayoutBase<Object>) Mockito.mock(PatternLayoutBase.class);
            }
        };

        // Verify the default value is false
        assertFalse("Default outputPatternAsHeader should be false", encoder.isOutputPatternAsHeader());

        // Set to true and verify
        encoder.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setting true", encoder.isOutputPatternAsHeader());

        // Set back to false and verify
        encoder.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after setting false", encoder.isOutputPatternAsHeader());
    }
}
