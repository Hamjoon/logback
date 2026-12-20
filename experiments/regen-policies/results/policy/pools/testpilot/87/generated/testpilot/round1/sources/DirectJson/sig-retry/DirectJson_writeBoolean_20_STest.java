package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link DirectJson#writeBoolean(boolean)}.
 *
 * The original test failed because {@code DirectJson} does not override {@code toString()}
 * in the version of Logback used for the kata, so calling {@code toString()} returned the
 * default {@code Object#toString()} representation (e.g. {@code ch.qos.logback.core.util.DirectJson@51c668e3}).
 *
 * To make the test robust across Logback versions we retrieve the internal {@code StringBuilder}
 * that actually holds the generated JSON via reflection and compare its content.
 */
public class DirectJson_writeBoolean_20_STest {

    /**
     * Returns the JSON string that {@code DirectJson} has built so far.
     * <p>
     * The method first tries to read the private {@code sb} field (the name used in the
     * reference implementation). If that field is not present it falls back to the
     * {@code toString()} result, which works for newer Logback versions where
     * {@code DirectJson#toString()} is overridden.
     *
     * @param dj the {@code DirectJson} instance
     * @return the JSON text generated up to this point
     */
    private static String getJson(DirectJson dj) {
        try {
            Field sbField = dj.getClass().getDeclaredField("sb");
            sbField.setAccessible(true);
            Object sb = sbField.get(dj);
            return sb.toString();
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the internal field name changed or is inaccessible, fall back to toString()
            return dj.toString();
        }
    }

    @Test
    public void testWriteBoolean() {
        // Test true
        DirectJson djTrue = new DirectJson();
        djTrue.writeBoolean(true);
        assertEquals("true", getJson(djTrue));

        // Test false
        DirectJson djFalse = new DirectJson();
        djFalse.writeBoolean(false);
        assertEquals("false", getJson(djFalse));

        // Test consecutive writes to ensure proper appending without separators
        DirectJson djBoth = new DirectJson();
        djBoth.writeBoolean(true);
        djBoth.writeBoolean(false);
        assertEquals("truefalse", getJson(djBoth));
    }
}
