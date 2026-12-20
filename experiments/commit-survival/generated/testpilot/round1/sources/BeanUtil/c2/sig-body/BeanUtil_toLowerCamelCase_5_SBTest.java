package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class BeanUtil_toLowerCamelCase_5_SBTest {

    @Test
    public void testToLowerCamelCase() {
        // null input should return null
        assertNull(BeanUtil.toLowerCamelCase(null));

        // empty string should be returned unchanged
        assertEquals("", BeanUtil.toLowerCamelCase(""));

        // single character handling
        assertEquals("a", BeanUtil.toLowerCamelCase("A"));
        assertEquals("a", BeanUtil.toLowerCamelCase("a"));

        // normal conversion: first character lower‑cased, rest unchanged
        assertEquals("helloWorld", BeanUtil.toLowerCamelCase("HelloWorld"));
        assertEquals("test", BeanUtil.toLowerCamelCase("Test"));

        // strings that start with two uppercase letters should be left unchanged
        assertEquals("URLParser", BeanUtil.toLowerCamelCase("URLParser"));
        assertEquals("AB", BeanUtil.toLowerCamelCase("AB"));

        // already lower‑camel‑case strings remain unchanged
        assertEquals("alreadyLower", BeanUtil.toLowerCamelCase("alreadyLower"));
    }
}
