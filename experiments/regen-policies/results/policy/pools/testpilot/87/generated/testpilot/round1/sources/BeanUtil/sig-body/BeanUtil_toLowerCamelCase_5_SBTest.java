package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class BeanUtil_toLowerCamelCase_5_SBTest {

    @Test
    public void testToLowerCamelCase() {
        // null input
        assertNull(BeanUtil.toLowerCamelCase(null));

        // empty string
        assertEquals("", BeanUtil.toLowerCamelCase(""));

        // single character conversion
        assertEquals("a", BeanUtil.toLowerCamelCase("A"));
        assertEquals("a", BeanUtil.toLowerCamelCase("a"));

        // first two characters are uppercase -> unchanged
        assertEquals("ABc", BeanUtil.toLowerCamelCase("ABc"));
        assertEquals("ABC", BeanUtil.toLowerCamelCase("ABC"));

        // normal conversion (first uppercase, second lowercase)
        assertEquals("myName", BeanUtil.toLowerCamelCase("MyName"));
        assertEquals("abc", BeanUtil.toLowerCamelCase("Abc"));

        // already lower‑camel case stays the same
        assertEquals("myName", BeanUtil.toLowerCamelCase("myName"));

        // non‑letter first character (digit) – conversion does not affect it
        assertEquals("1Test", BeanUtil.toLowerCamelCase("1Test"));
    }
}
