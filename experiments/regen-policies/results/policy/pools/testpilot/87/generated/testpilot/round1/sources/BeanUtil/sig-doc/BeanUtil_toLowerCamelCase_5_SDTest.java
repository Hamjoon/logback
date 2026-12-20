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

        // already lower‑camel case should stay unchanged
        assertEquals("alreadyLower", BeanUtil.toLowerCamelCase("alreadyLower"));

        // normal decapitalize: first letter upper, second lower
        assertEquals("myString", BeanUtil.toLowerCamelCase("MyString"));

        // single character should be lower‑cased
        assertEquals("a", BeanUtil.toLowerCamelCase("A"));

        // first two letters are uppercase → string must stay unchanged
        assertEquals("AB", BeanUtil.toLowerCamelCase("AB"));
        assertEquals("URLParser", BeanUtil.toLowerCamelCase("URLParser"));
        assertEquals("IPod", BeanUtil.toLowerCamelCase("IPod"));
    }
}
