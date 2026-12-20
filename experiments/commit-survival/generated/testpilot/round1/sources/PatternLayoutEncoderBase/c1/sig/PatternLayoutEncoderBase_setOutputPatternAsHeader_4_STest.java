package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayout;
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

        // By default the header should be null (outputPatternAsHeader defaults to false)
        assertNull("Header must be null when outputPatternAsHeader is false", encoder.getHeader());

        // Enable outputPatternAsHeader and verify that the header now reflects the pattern
        encoder.setOutputPatternAsHeader(true);
        assertEquals("Header must contain the layout pattern when enabled",
                "%msg", encoder.getHeader());

        // Disable again and ensure the header returns to null
        encoder.setOutputPatternAsHeader(false);
        assertNull("Header must be null after disabling outputPatternAsHeader", encoder.getHeader());
    }
}
