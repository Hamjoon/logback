package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link PatternLayoutEncoderBase#setOutputPatternAsHeader(boolean)}.
 */
public class PatternLayoutEncoderBase_setOutputPatternAsHeader_4_SBTest {

    /**
     * Verifies that the {@code outputPatternAsHeader} flag is correctly stored
     * when {@code setOutputPatternAsHeader} is invoked. The test uses reflection
     * to read the private field because the class does not expose a public getter.
     */
    @Test
    public void testSetOutputPatternAsHeader() throws Exception {
        // Create a minimal concrete subclass of the abstract PatternLayoutEncoderBase
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<Object>() {
            @Override
            public void start() {
                // no‑op for test
            }

            @Override
            public void stop() {
                // no‑op for test
            }

            @Override
            public void setLayout(Layout<Object> layout) {
                // no‑op for test
            }

            @Override
            public Layout<Object> getLayout() {
                return null;
            }
        };

        // Helper to read the private boolean field 'outputPatternAsHeader'
        Field field = PatternLayoutEncoderBase.class.getDeclaredField("outputPatternAsHeader");
        field.setAccessible(true);

        // Default value should be false (as per Logback's source)
        assertFalse("Default outputPatternAsHeader should be false", field.getBoolean(encoder));

        // Set to true and verify
        encoder.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setting true", field.getBoolean(encoder));

        // Set back to false and verify
        encoder.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after setting false", field.getBoolean(encoder));
    }
}
