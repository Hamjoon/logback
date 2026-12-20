package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link PatternLayoutEncoderBase#setOutputPatternAsHeader(boolean)} method.
 */
public class PatternLayoutEncoderBase_setOutputPatternAsHeader_4_SBTest {

    @Test
    public void testSetOutputPatternAsHeader() throws Exception {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<String>() {
            // No additional behaviour needed for this test.
        };
        // Provide a dummy layout to satisfy the encoder's contract (not used in this test).
        Layout<String> dummyLayout = new Layout<String>() {
            @Override
            public String doLayout(String event) {
                return null;
            }

            @Override
            public void start() {
                // no-op
            }

            @Override
            public void stop() {
                // no-op
            }

            @Override
            public boolean isStarted() {
                return true;
            }

            @Override
            public String getContentType() {
                // Return null or a dummy content type; not relevant for this test.
                return null;
            }
        };
        encoder.setLayout(dummyLayout);

        // Helper to read the private field 'outputPatternAsHeader' via reflection.
        Field field = PatternLayoutEncoderBase.class.getDeclaredField("outputPatternAsHeader");
        field.setAccessible(true);

        // Verify the default value (should be false).
        assertFalse("Default outputPatternAsHeader should be false", (Boolean) field.get(encoder));

        // Set to true and verify.
        encoder.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setting true", (Boolean) field.get(encoder));

        // Set back to false and verify.
        encoder.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after setting false", (Boolean) field.get(encoder));
    }
}
