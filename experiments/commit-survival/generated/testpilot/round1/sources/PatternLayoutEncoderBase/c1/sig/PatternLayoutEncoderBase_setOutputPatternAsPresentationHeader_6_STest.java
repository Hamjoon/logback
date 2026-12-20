package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutEncoderBase_setOutputPatternAsPresentationHeader_6_STest {

    @Test
    public void testSetOutputPatternAsPresentationHeader() {
        // Create a minimal concrete subclass of the abstract PatternLayoutEncoderBase
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<Object>() {
            @Override
            public void start() {
                // no‑op for the test
            }

            @Override
            public void stop() {
                // no‑op for the test
            }
        };

        // Define a simple pattern
        String pattern = "%msg";
        encoder.setPattern(pattern);

        // By default the flag is false – the presentation header must be null
        assertNull("Presentation header should be null when the flag is false",
                encoder.getPresentationHeader());

        // Enable the flag
        encoder.setOutputPatternAsPresentationHeader(true);

        // Now a header should be produced
        byte[] headerBytes = encoder.getPresentationHeader();
        assertNotNull("Presentation header should not be null when the flag is true", headerBytes);

        // The header must contain the pattern encoded with the encoder's charset
        String header = new String(headerBytes, encoder.getCharset());
        assertEquals("Presentation header should match the pattern", pattern, header);
    }
}
