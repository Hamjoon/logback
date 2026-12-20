package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutEncoderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class PatternLayoutEncoderBase_isOutputPatternAsHeader_3_STest {

    @Test
    public void testIsOutputPatternAsHeader() {
        // Create a minimal concrete subclass of the abstract PatternLayoutEncoderBase
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<Object>() {
            @Override
            public Layout<Object> getLayout() {
                // Return a mock Layout; its behavior is irrelevant for this test
                return Mockito.mock(Layout.class);
            }
        };

        // By default the flag should be false
        assertFalse("Default outputPatternAsHeader should be false", encoder.isOutputPatternAsHeader());

        // Set the flag to true and verify
        encoder.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setting to true", encoder.isOutputPatternAsHeader());

        // Set the flag back to false and verify again
        encoder.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after setting to false", encoder.isOutputPatternAsHeader());
    }
}
