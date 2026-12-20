package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;

/**
 * Tests for {@link SaxEventRecorder#isSpaceOnly(String)}.
 * The method is package‑private, so we access it via reflection.
 */
public class SaxEventRecorder_isSpaceOnly_9_STest {

    @Test
    public void testIsSpaceOnly() throws Exception {
        // Create a minimal Context required by SaxEventRecorder's constructor
        Context context = new ContextBase();

        // Use the constructor that accepts only a Context
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // Obtain the package‑private method via reflection
        Method isSpaceOnlyMethod = SaxEventRecorder.class.getDeclaredMethod("isSpaceOnly", String.class);
        isSpaceOnlyMethod.setAccessible(true);

        // Helper lambda to invoke the method and cast the result
        java.util.function.Function<String, Boolean> invoke = (String s) -> {
            try {
                return (Boolean) isSpaceOnlyMethod.invoke(recorder, s);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // 1. Empty string – should be considered “space only”
        assertTrue("Empty string should be space‑only", invoke.apply(""));

        // 2. String containing only ordinary spaces
        assertTrue("String with only spaces should be space‑only", invoke.apply("    "));

        // 3. String containing various whitespace characters (space, tab, newline, carriage‑return)
        assertTrue("String with mixed whitespace should be space‑only", invoke.apply("\t \n\r  "));

        // 4. String containing a non‑whitespace character among spaces
        assertFalse("String with a non‑whitespace character should not be space‑only", invoke.apply(" a "));

        // 5. String with only non‑whitespace characters
        assertFalse("String with only letters should not be space‑only", invoke.apply("abc"));

        // 6. Null input – the implementation returns false (no NPE)
        assertFalse("Null input should be treated as not space‑only", invoke.apply(null));
    }
}
