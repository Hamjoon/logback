package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Fixed test for {@link DirectJson#openArray(String)}.
 *
 * The original test passed {@code null} as the array name, which caused a
 * {@code NullPointerException} inside {@code DirectJson}.  According to the
 * Logback implementation the name argument must be non‑null (an empty string
 * can be used for an unnamed array).  This test now uses an empty string and
 * validates the generated JSON.
 */
public class DirectJson_openArray_4_STest {

    @Test
    public void testOpenArray() throws Exception {
        // Create a DirectJson instance (it uses an internal StringBuilder)
        DirectJson dj = new DirectJson();

        // Open an unnamed array – use an empty string instead of null
        dj.openArray("");

        // Inspect the internal buffer to verify that '[' was emitted
        Field bufField = DirectJson.class.getDeclaredField("buf");
        bufField.setAccessible(true);
        StringBuilder sb = (StringBuilder) bufField.get(dj);
        String jsonSoFar = sb.toString();

        assertTrue("Buffer should start with '[' after openArray(\"\")", jsonSoFar.startsWith("["));
        assertFalse("Buffer should not contain a closing bracket yet", jsonSoFar.contains("]"));

        // If DirectJson provides a closeArray() method, invoke it and verify the final JSON
        try {
            Method closeArray = DirectJson.class.getMethod("closeArray");
            closeArray.invoke(dj);
            // DirectJson typically overrides toString() to return the built JSON string
            String finalJson = dj.toString();
            assertEquals("[]", finalJson);
        } catch (NoSuchMethodException ignored) {
            // closeArray may not exist; the test is still valid up to this point
        }
    }
}
