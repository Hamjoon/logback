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

        // first two characters are uppercase -> unchanged
        assertEquals("URL", BeanUtil.toLowerCamelCase("URL"));
        assertEquals("ABc", BeanUtil.toLowerCamelCase("ABc"));
        assertEquals("ABC", BeanUtil.toLowerCamelCase("ABC"));

        // normal decapitalize
        assertEquals("myClass", BeanUtil.toLowerCamelCase("MyClass"));
        assertEquals("a", BeanUtil.toLowerCamelCase("A"));
        assertEquals("simple", BeanUtil.toLowerCamelCase("Simple"));
        // first two characters are uppercase, so it should stay unchanged
        assertEquals("IPhone", BeanUtil.toLowerCamelCase("IPhone"));

        // already lower‑camel case stays the same
        assertEquals("alreadyLower", BeanUtil.toLowerCamelCase("alreadyLower"));
        assertEquals("aBC", BeanUtil.toLowerCamelCase("aBC"));
    }
}
