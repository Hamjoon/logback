package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutEncoderBase_setOutputPatternAsPresentationHeader_6_STest {

    /**
     * Concrete implementation of {@link PatternLayoutEncoderBase} that
     * exposes the protected {@code getPresentationHeader()} method so the
     * test can verify its behaviour.
     */
    private static class TestEncoder extends PatternLayoutEncoderBase<Object> {
        @Override
        public void start() {
            // no‑op for the test
        }

        @Override
        public void stop() {
            // no‑op for the test
        }

        /** Public wrapper for the protected method in the superclass. */
        public byte[] getPresentationHeaderPublic() {
            return super.getPresentationHeader();
        }
    }

    @Test
    public void testSetOutputPatternAsPresentationHeader() {
        // Create the concrete test encoder
        TestEncoder encoder = new TestEncoder();

        // Define a simple pattern
        String pattern = "%msg";
        encoder.setPattern(pattern);

        // By default the flag is false – the presentation header must be null
        assertNull("Presentation header should be null when the flag is false",
                encoder.getPresentationHeaderPublic());

        // Enable the flag
        encoder.setOutputPatternAsPresentationHeader(true);

        // Now a header should be produced
        byte[] headerBytes = encoder.getPresentationHeaderPublic();
        assertNotNull("Presentation header should not be null when the flag is true", headerBytes);

        // The header must contain the pattern encoded with the encoder's charset
        String header = new String(headerBytes, encoder.getCharset());
        assertEquals("Presentation header should match the pattern", pattern, header);
    }
}
