package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.classic.PatternLayout;
import ch.qos.logback.core.pattern.PatternLayoutEncoderBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class PatternLayoutEncoderBase_setOutputPatternAsHeader_4_STest {

    @Test
    public void testSetOutputPatternAsHeader() {
        // Create a concrete instance of the abstract encoder
        PatternLayoutEncoderBase encoder = new PatternLayoutEncoderBase() {
            @Override
            protected Layout createLayout() {
                return new PatternLayout();
            }
        };

        // Initialise the underlying PatternLayout with a known pattern
        PatternLayout layout = (PatternLayout) encoder.getLayout();
        layout.setPattern("%msg");
        layout.start();

        // Before the encoder is started the header must be null
        assertNull("Header must be null before encoder start", encoder.getHeader());

        // Start the encoder with the default setting (outputPatternAsHeader = false)
        encoder.start();
        assertNull("Header must be null when outputPatternAsHeader is false", encoder.getHeader());

        // Enable outputPatternAsHeader and restart the encoder
        encoder.setOutputPatternAsHeader(true);
        encoder.stop();   // reset the encoder state
        encoder.start();  // recompute the header
        assertEquals("Header must contain the layout pattern when enabled",
                "%msg", encoder.getHeader());

        // Disable again and restart the encoder
        encoder.setOutputPatternAsHeader(false);
        encoder.stop();
        encoder.start();
        assertNull("Header must be null after disabling outputPatternAsHeader", encoder.getHeader());
    }
}
