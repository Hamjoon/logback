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

        // already lower‑camel case stays the same
        assertEquals("example", BeanUtil.toLowerCamelCase("example"));

        // first character upper‑case, rest lower‑case → decapitalize
        assertEquals("example", BeanUtil.toLowerCamelCase("Example"));

        // single upper‑case character → lower‑case
        assertEquals("x", BeanUtil.toLowerCamelCase("X"));

        // single lower‑case character → unchanged
        assertEquals("x", BeanUtil.toLowerCamelCase("x"));

        // two leading upper‑case letters → unchanged (acronym case)
        assertEquals("XMLParser", BeanUtil.toLowerCamelCase("XMLParser"));
        assertEquals("AB", BeanUtil.toLowerCamelCase("AB"));

        // first two letters not both upper‑case → only first letter lower‑cased
        assertEquals("xyZ", BeanUtil.toLowerCamelCase("XyZ"));
        // For a string of three uppercase letters the implementation keeps the
        // original form (i.e., it does not decapitalize the first character).
        assertEquals("ABC", BeanUtil.toLowerCamelCase("ABC"));
    }
}
