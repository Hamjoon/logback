package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PatternLayoutEncoderBase#isOutputPatternAsPresentationHeader()}.
 */
public class PatternLayoutEncoderBase_isOutputPatternAsPresentationHeader_5_STest {

    // Minimal concrete subclass of the abstract PatternLayoutEncoderBase
    private static class TestEncoder extends PatternLayoutEncoderBase<Layout<?>> {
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

        @Override
        public void setLayout(Layout<?> layout) {
            super.setLayout(layout);
        }
    }

    @Test
    public void testIsOutputPatternAsPresentationHeader() {
        // Arrange: create encoder with a mocked layout
        TestEncoder encoder = new TestEncoder();
        encoder.setLayout(Mockito.mock(Layout.class));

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
