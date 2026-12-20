package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutEncoderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutEncoderBase_isOutputPatternAsHeader_3_STest {

    @Test
    public void testIsOutputPatternAsHeader() {
        // Create an anonymous concrete instance of the abstract class
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<Object>() {};

        // By default the flag should be false
        assertFalse("Default outputPatternAsHeader should be false", encoder.isOutputPatternAsHeader());

        // Set the flag to true and verify
        encoder.setOutputPatternAsHeader(true);
        assertTrue("After setting true, outputPatternAsHeader should be true", encoder.isOutputPatternAsHeader());

        // Set the flag back to false and verify again
        encoder.setOutputPatternAsHeader(false);
        assertFalse("After setting false, outputPatternAsHeader should be false", encoder.isOutputPatternAsHeader());
    }
}
