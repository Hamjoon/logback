package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PatternLayoutEncoderBase#isOutputPatternAsPresentationHeader()}.
 */
public class PatternLayoutEncoderBase_isOutputPatternAsPresentationHeader_5_STest {

    /**
     * Minimal concrete subclass of the abstract {@link PatternLayoutEncoderBase}.
     * The generic type parameter is {@code Object} because the encoder does not
     * depend on a specific logging event type for this test.
     */
    private static class TestEncoder extends PatternLayoutEncoderBase<Object> {
        @Override
        public void start() {
            // no‑op for testing
        }

        @Override
        public void stop() {
            // no‑op for testing
        }

        @Override
        protected void encode(Object event) {
            // no‑op for testing
        }
    }

    @Test
    public void testIsOutputPatternAsPresentationHeader() {
        // Arrange: create encoder with a mocked layout
        TestEncoder encoder = new TestEncoder();
        Layout<Object> layout = Mockito.mock(Layout.class);
        encoder.setLayout(layout);

        // Assert default value is false
        assertFalse("Default outputPatternAsPresentationHeader should be false",
                encoder.isOutputPatternAsPresentationHeader());

        // Act: enable the flag
        encoder.setOutputPatternAsPresentationHeader(true);
        // Assert it is now true
        assertTrue("outputPatternAsPresentationHeader should be true after setting true",
                encoder.isOutputPatternAsPresentationHeader());

        // Act: disable the flag again
        encoder.setOutputPatternAsPresentationHeader(false);
        // Assert it is false again
        assertFalse("outputPatternAsPresentationHeader should be false after setting false",
                encoder.isOutputPatternAsPresentationHeader());
    }
}
