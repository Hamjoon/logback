package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.regex.Pattern;

/**
 * Tests for {@link ReplacingCompositeConverter#start()}.
 */
public class ReplacingCompositeConverter_start_1_STest {

    /**
     * Helper that sets a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    public void testStart() throws Exception {
        // ---------- valid regex ----------
        ReplacingCompositeConverter<Object> good = new ReplacingCompositeConverter<Object>();

        // set the private fields directly (the public setters are not available in this version)
        setPrivateField(good, "regex", "foo");
        setPrivateField(good, "replacement", "bar");

        // the private 'pattern' field should be null before start()
        Field patternField = ReplacingCompositeConverter.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        assertNull("Pattern should be null before start()", patternField.get(good));

        // invoke start()
        good.start();

        // after a successful start the pattern must be compiled
        Object patternObj = patternField.get(good);
        assertNotNull("Pattern should be non‑null after successful start()", patternObj);
        assertTrue("Pattern field must be a java.util.regex.Pattern", patternObj instanceof Pattern);
        // sanity check – the compiled pattern must match the supplied regex
        assertEquals("Compiled pattern must reflect the supplied regex", "foo", ((Pattern) patternObj).pattern());

        // ---------- invalid regex ----------
        ReplacingCompositeConverter<Object> bad = new ReplacingCompositeConverter<Object>();
        setPrivateField(bad, "regex", "[unclosed"); // malformed regex
        setPrivateField(bad, "replacement", "x");

        // start() should not throw and the pattern must stay null
        bad.start();
        assertNull("Pattern must remain null when regex is invalid", patternField.get(bad));
    }
}
