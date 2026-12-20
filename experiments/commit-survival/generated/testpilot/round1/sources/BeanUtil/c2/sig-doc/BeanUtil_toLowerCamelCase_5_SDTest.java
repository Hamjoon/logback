package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class BeanUtil_toLowerCamelCase_5_SDTest {

    @Test
    public void testToLowerCamelCase() {
        // null input should return null
        assertNull(BeanUtil.toLowerCamelCase(null));

        // empty string should be returned unchanged
        assertEquals("", BeanUtil.toLowerCamelCase(""));

        // already lower‑camel case stays the same
        assertEquals("myVariable", BeanUtil.toLowerCamelCase("myVariable"));

        // first character uppercase, second lowercase → decapitalize first letter
        assertEquals("myVariable", BeanUtil.toLowerCamelCase("MyVariable"));

        // first two characters are uppercase → string is returned unchanged
        assertEquals("URLParser", BeanUtil.toLowerCamelCase("URLParser"));
        assertEquals("HTML", BeanUtil.toLowerCamelCase("HTML"));
        assertEquals("ABc", BeanUtil.toLowerCamelCase("ABc"));

        // single‑character uppercase → decapitalize
        assertEquals("a", BeanUtil.toLowerCamelCase("A"));
    }
}
