package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the deprecated {@code setOutputPatternAsPresentationHeader(boolean)} method.
 * The method should delegate to {@code setOutputPatternAsHeader(boolean)} and thus
 * affect the {@code outputPatternAsHeader} flag exposed via {@code isOutputPatternAsHeader()}.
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

        // Provide a mock Layout to satisfy the internal contract (some methods may
        // access the layout during start/stop, but we never invoke them here).
        Layout<Object> mockLayout = Mockito.mock(Layout.class);
        encoder.setLayout(mockLayout);

        // Verify that setting the deprecated flag to true updates the underlying flag.
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue("outputPatternAsHeader should be true after setting presentation header true",
                encoder.isOutputPatternAsHeader());

        // Verify that setting the deprecated flag to false updates the underlying flag.
        encoder.setOutputPatternAsPresentationHeader(false);
        assertFalse("outputPatternAsHeader should be false after setting presentation header false",
                encoder.isOutputPatternAsHeader());
    }
}
