package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.encoder.PatternLayoutEncoderBase;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link PatternLayoutEncoderBase#setOutputPatternAsHeader(boolean)}.
 */
public class PatternLayoutEncoderBase_setOutputPatternAsHeader_4_SBDTest {

    /**
     * Minimal concrete implementation of {@link PatternLayoutEncoderBase}
     * required to instantiate the abstract class.
     */
    private static class DummyEncoder extends PatternLayoutEncoderBase<Object> {
        @Override
        protected PatternLayoutBase<Object> getPatternLayout() {
            // Not needed for this test – return null.
            return null;
        }
    }

    /**
     * Verifies that {@code setOutputPatternAsHeader(boolean)} correctly
     * updates the internal {@code outputPatternAsHeader} flag.
     */
    @Test
    public void testSetOutputPatternAsHeader() throws Exception {
        DummyEncoder encoder = new DummyEncoder();

        // Initially the flag should be false (default value).
        assertFalse("Default outputPatternAsHeader should be false",
                (boolean) getPrivateField(encoder, "outputPatternAsHeader"));

        // Set to true and verify.
        encoder.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setting true",
                (boolean) getPrivateField(encoder, "outputPatternAsHeader"));

        // Set back to false and verify again.
        encoder.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after setting false",
                (boolean) getPrivateField(encoder, "outputPatternAsHeader"));
    }

    /**
     * Utility method to read a private (or protected) field via reflection.
     *
     * @param target the object from which to read the field
     * @param fieldName the name of the field
     * @return the field value
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getSuperclass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
