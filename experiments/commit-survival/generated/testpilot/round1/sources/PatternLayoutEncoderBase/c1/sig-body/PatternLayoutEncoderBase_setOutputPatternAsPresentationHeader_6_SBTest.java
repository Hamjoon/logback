package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the deprecated {@code setOutputPatternAsPresentationHeader(boolean)} method.
 * Verifies that the method sets the {@code outputPatternAsHeader} flag and emits the
 * expected deprecation warning via {@code addWarn}.
 */
public class PatternLayoutEncoderBase_setOutputPatternAsPresentationHeader_6_SBTest {

    /**
     * Minimal concrete implementation of {@link PatternLayoutEncoderBase} required for testing.
     */
    private static class TestEncoder extends PatternLayoutEncoderBase<Object> {
        @Override
        public PatternLayoutBase<Object> getPatternLayout() {
            // Not needed for this test
            return null;
        }

        @Override
        public Layout<Object> getLayout() {
            // Not needed for this test
            return null;
        }
    }

    @Test
    public void testSetOutputPatternAsPresentationHeader() {
        // Create a spy so we can verify the protected addWarn call
        TestEncoder encoder = Mockito.spy(new TestEncoder());

        // Invoke the deprecated method
        encoder.setOutputPatternAsPresentationHeader(true);

        // Verify that the internal flag was set
        // The flag is exposed via the public getter isOutputPatternAsHeader()
        assertTrue("outputPatternAsHeader should be true after setting presentation header",
                encoder.isOutputPatternAsHeader());

        // Verify that the deprecation warning was logged
        Mockito.verify(encoder).addWarn("[outputPatternAsPresentationHeader] property is deprecated. Please use [outputPatternAsHeader] option instead.");
    }
}
