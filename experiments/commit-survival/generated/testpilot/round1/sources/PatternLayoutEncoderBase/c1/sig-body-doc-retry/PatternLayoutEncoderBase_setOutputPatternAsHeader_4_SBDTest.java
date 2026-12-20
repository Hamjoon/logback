package ch.qos.logback.core.pattern;

import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutEncoderBase_setOutputPatternAsHeader_4_SBDTest {

    @Test
    public void testSetOutputPatternAsHeader() {
        // Use the concrete PatternLayoutEncoder from logback‑classic; it extends
        // PatternLayoutEncoderBase and therefore provides the flag handling we want to test.
        PatternLayoutEncoder encoder = new PatternLayoutEncoder();

        // By default the flag should be false
        assertFalse("Default outputPatternAsHeader should be false",
                encoder.isOutputPatternAsHeader());

        // Enable the header output
        encoder.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setting to true",
                encoder.isOutputPatternAsHeader());

        // Disable the header output again
        encoder.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after setting to false",
                encoder.isOutputPatternAsHeader());
    }
}
