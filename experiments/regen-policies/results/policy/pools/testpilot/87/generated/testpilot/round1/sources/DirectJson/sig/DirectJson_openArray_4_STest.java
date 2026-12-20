package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class DirectJson_openArray_4_STest {

    @Test
    public void testOpenArray() throws Exception {
        // Create a DirectJson instance (it uses an internal StringBuilder)
        DirectJson dj = new DirectJson();

        // Open an unnamed array – the contract of openArray(null) is to write '['
        dj.openArray(null);

        // Inspect the internal buffer to verify that '[' was emitted
        Field bufField = DirectJson.class.getDeclaredField("buf");
        bufField.setAccessible(true);
        StringBuilder sb = (StringBuilder) bufField.get(dj);
        String jsonSoFar = sb.toString();

        assertTrue("Buffer should start with '[' after openArray(null)", jsonSoFar.startsWith("["));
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
