package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutEncoderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class PatternLayoutEncoderBase_setOutputPatternAsHeader_4_STest {

    @Test
    public void testSetOutputPatternAsHeader() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<Object>() {
            @Override
            public void start() {
                // No-op for this test
            }

            @Override
            public void stop() {
                // No-op for this test
            }
        };

        // Verify the default value is false.
        assertFalse("Default outputPatternAsHeader should be false", encoder.isOutputPatternAsHeader());

        // Set to true and verify.
        encoder.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setting true", encoder.isOutputPatternAsHeader());

        // Set back to false and verify.
        encoder.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after setting false", encoder.isOutputPatternAsHeader());
    }
}
