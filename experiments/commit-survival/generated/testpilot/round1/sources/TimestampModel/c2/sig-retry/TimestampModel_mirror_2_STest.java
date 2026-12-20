package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code mirror(Model)} method of {@link TimestampModel}.
 * The test creates a source {@code TimestampModel}, injects a value into its
 * pattern property (using a setter if available, otherwise via reflection on the
 * private field), invokes {@code mirror} on a fresh target instance and then
 * verifies that the target now contains the same pattern value.
 */
public class TimestampModel_mirror_2_STest {

    /**
     * Helper that tries to set the pattern on a {@link TimestampModel} instance.
     * It first looks for a public/protected {@code setPattern(String)} method;
     * if none is found it falls back to direct field access (named {@code pattern}
     * or any {@code String} field).
     */
    private void setPattern(TimestampModel model, String pattern) throws Exception {
        // try setter method first
        try {
            Method setter = TimestampModel.class.getDeclaredMethod("setPattern", String.class);
            setter.setAccessible(true);
            setter.invoke(model, pattern);
            return;
        } catch (NoSuchMethodException ignored) {
            // fall‑back to field access
        }

        // look for a field named "pattern"
        try {
            Field f = TimestampModel.class.getDeclaredField("pattern");
            f.setAccessible(true);
            f.set(model, pattern);
            return;
        } catch (NoSuchFieldException ignored) {
            // continue – maybe the field has a different name
        }

        // as a last resort, pick the first String field we can find
        for (Field f : TimestampModel.class.getDeclaredFields()) {
            if (f.getType() == String.class) {
                f.setAccessible(true);
                f.set(model, pattern);
                return;
            }
        }

        throw new IllegalStateException("Unable to set pattern on TimestampModel");
    }

    /**
     * Helper that retrieves the pattern from a {@link TimestampModel} instance.
     * It first looks for a {@code getPattern()} method; if none is found it
     * falls back to direct field access.
     */
    private String getPattern(TimestampModel model) throws Exception {
        // try getter method first
        try {
            Method getter = TimestampModel.class.getDeclaredMethod("getPattern");
            getter.setAccessible(true);
            return (String) getter.invoke(model);
        } catch (NoSuchMethodException ignored) {
            // fall‑back to field access
        }

        // look for a field named "pattern"
        try {
            Field f = TimestampModel.class.getDeclaredField("pattern");
            f.setAccessible(true);
            return (String) f.get(model);
        } catch (NoSuchFieldException ignored) {
            // continue – maybe the field has a different name
        }

        // as a last resort, pick the first String field we can find
        for (Field f : TimestampModel.class.getDeclaredFields()) {
            if (f.getType() == String.class) {
                f.setAccessible(true);
                return (String) f.get(model);
            }
        }

        throw new IllegalStateException("Unable to retrieve pattern from TimestampModel");
    }

    @Test
    public void testMirror() throws Exception {
        // Arrange: create source model and set its pattern property
        TimestampModel source = new TimestampModel();
        String expectedPattern = "yyyy-MM-dd HH:mm:ss,SSS";
        setPattern(source, expectedPattern);

        // Act: create a fresh target and invoke the protected mirror method
        TimestampModel target = new TimestampModel();

        Method mirrorMethod = TimestampModel.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(target, source);

        // Assert: the target's pattern should now equal the source's value
        String actualPattern = getPattern(target);
        assertEquals(
                "The pattern should be copied from source to target via mirror()",
                expectedPattern,
                actualPattern
        );
    }
}
