package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the deprecated {@code setOutputPatternAsPresentationHeader(boolean)} method.
 * The method should delegate to {@code setOutputPatternAsHeader(boolean)} and thus
 * affect the {@code outputPatternAsHeader} flag exposed via {@code isOutputPatternAsHeader()}.
 *
 * The original test attempted to set a {@link Layout} on the encoder, which is not
 * allowed for {@link PatternLayoutEncoderBase} (its {@code setLayout} method throws
 * {@link UnsupportedOperationException}).  The layout is not needed for this test,
 * because we only verify the behaviour of the flag‑setting methods.
 */
public class PatternLayoutEncoderBase_setOutputPatternAsPresentationHeader_6_SDTest {

    @Test
    public void testSetOutputPatternAsPresentationHeader() {
        // Create a minimal concrete instance of the abstract class.
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<Object>() {
            @Override
            public void start() {
                // No‑op for the test.
            }
        };

        // Verify that setting the deprecated flag to true updates the underlying flag.
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue(
                "outputPatternAsHeader should be true after setting presentation header true",
                encoder.isOutputPatternAsHeader()
        );

        // Verify that setting the deprecated flag to false updates the underlying flag.
        encoder.setOutputPatternAsPresentationHeader(false);
        assertFalse(
                "outputPatternAsHeader should be false after setting presentation header false",
                encoder.isOutputPatternAsHeader()
        );
    }
}
