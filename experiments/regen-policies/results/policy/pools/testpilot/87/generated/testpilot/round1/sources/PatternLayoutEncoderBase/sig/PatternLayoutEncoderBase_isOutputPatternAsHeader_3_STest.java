package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PatternLayoutEncoderBase#isOutputPatternAsHeader()}.
 */
public class PatternLayoutEncoderBase_isOutputPatternAsHeader_3_STest {

    /**
     * Verifies the default value of {@code outputPatternAsHeader} is {@code false}
     * and that the setter correctly changes the value.
     */
    @Test
    public void testIsOutputPatternAsHeader() {
        // Create a concrete instance of the abstract class.
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<Object>() {
            // Provide a dummy Layout implementation required by the abstract method.
            private final Layout<Object> layout = Mockito.mock(Layout.class);

            @Override
            public Layout<Object> getLayout() {
                return layout;
            }
        };

        // By default the flag should be false.
        assertFalse("Default outputPatternAsHeader should be false", encoder.isOutputPatternAsHeader());

        // Change the flag to true and verify the getter reflects the change.
        encoder.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setter", encoder.isOutputPatternAsHeader());

        // Reset to false and verify again.
        encoder.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after resetting", encoder.isOutputPatternAsHeader());
    }
}
