package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class BeanUtil_toLowerCamelCase_5_SDTest {

    @Test
    public void testToLowerCamelCase() {
        // null input should return null
        assertNull(BeanUtil.toLowerCamelCase(null));

        // empty string should return empty string
        assertEquals("", BeanUtil.toLowerCamelCase(""));

        // strings whose first two characters are uppercase must be returned unchanged
        assertEquals("URLParser", BeanUtil.toLowerCamelCase("URLParser"));
        assertEquals("XML", BeanUtil.toLowerCamelCase("XML"));

        // normal strings should have the first character lower‑cased
        assertEquals("myClass", BeanUtil.toLowerCamelCase("MyClass"));
        assertEquals("a", BeanUtil.toLowerCamelCase("A"));
        assertEquals("simple", BeanUtil.toLowerCamelCase("Simple"));

        // already lower‑camel‑case strings remain unchanged
        assertEquals("alreadyLower", BeanUtil.toLowerCamelCase("alreadyLower"));
    }
}
