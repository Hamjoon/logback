package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class BeanUtil_toLowerCamelCase_5_SBDTest {

    @Test
    public void testToLowerCamelCase() {
        // null input should return null
        assertNull(BeanUtil.toLowerCamelCase(null));

        // empty string should be returned unchanged
        assertEquals("", BeanUtil.toLowerCamelCase(""));

        // normal case: first character is upper case, rest lower
        assertEquals("myString", BeanUtil.toLowerCamelCase("MyString"));

        // single character upper case should be lower‑cased
        assertEquals("a", BeanUtil.toLowerCamelCase("A"));

        // already lower camel case should stay the same
        assertEquals("iPhone", BeanUtil.toLowerCamelCase("iPhone"));

        // two consecutive leading upper case letters should be left unchanged
        assertEquals("URL", BeanUtil.toLowerCamelCase("URL"));
        assertEquals("XMLParser", BeanUtil.toLowerCamelCase("XMLParser"));
    }
}
