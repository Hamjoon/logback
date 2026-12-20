package ch.qos.logback.core.pattern;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutEncoderBase_setOutputPatternAsPresentationHeader_6_SDTest {

    @Test
    public void testSetOutputPatternAsPresentationHeader() {
        // -----------------------------------------------------------------
        // 1. Verify default behaviour (header not emitted)
        // -----------------------------------------------------------------
        PatternLayoutEncoder encoder = new PatternLayoutEncoder();
        encoder.setContext(new ContextBase());
        encoder.setPattern("%msg%n");               // any simple pattern
        encoder.start();                            // initialise internal layout
        assertNull("When the flag is false the presentation header must be null",
                encoder.getPresentationHeader());
        encoder.stop();

        // -----------------------------------------------------------------
        // 2. Enable the deprecated flag and verify that the pattern is used
        //    as the presentation header.
        // -----------------------------------------------------------------
        encoder = new PatternLayoutEncoder();
        encoder.setContext(new ContextBase());
        encoder.setPattern("%msg%n");
        // The method under test – deprecated but still functional
        encoder.setOutputPatternAsPresentationHeader(true);
        encoder.start();
        assertEquals("When the flag is true the presentation header must equal the pattern",
                "%msg%n", encoder.getPresentationHeader());
        encoder.stop();
    }
}
