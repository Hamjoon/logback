package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link PatternLayoutEncoderBase#setPattern(String)}.
 */
public class PatternLayoutEncoderBase_setPattern_2_SBTest {

    @Test
    public void testSetPattern() throws Exception {
        // Create a minimal concrete instance of the abstract class.
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<Object>() {
            @Override
            public Layout<Object> getLayout() {
                return null;
            }

            @Override
            public void start() {
                // no‑op for this test
            }

            @Override
            public void stop() {
                // no‑op for this test
            }
        };

        // First, set a non‑null pattern and verify the internal field.
        String firstPattern = "test-%msg%n";
        encoder.setPattern(firstPattern);

        Field patternField = PatternLayoutEncoderBase.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        Object storedPattern = patternField.get(encoder);
        assertEquals("The pattern field should contain the value passed to setPattern()", firstPattern, storedPattern);

        // Next, set a null pattern and verify that the field is cleared.
        encoder.setPattern(null);
        assertNull("The pattern field should be null after setting a null pattern", patternField.get(encoder));
    }
}
