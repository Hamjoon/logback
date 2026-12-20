package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class BeanUtil_toLowerCamelCase_5_SBTest {

    @Test
    public void testToLowerCamelCase() {
        // null input returns null
        assertNull(BeanUtil.toLowerCamelCase(null));

        // empty string returns itself
        assertEquals("", BeanUtil.toLowerCamelCase(""));

        // single lower‑case character stays unchanged
        assertEquals("a", BeanUtil.toLowerCamelCase("a"));

        // single upper‑case character is lower‑cased
        assertEquals("z", BeanUtil.toLowerCamelCase("Z"));

        // normal case: first character upper case, rest lower
        assertEquals("myBean", BeanUtil.toLowerCamelCase("MyBean"));

        // already lower‑camel case stays unchanged
        assertEquals("myBean", BeanUtil.toLowerCamelCase("myBean"));

        // two leading upper‑case letters – method should return the original string unchanged (same reference)
        String twoUpper = "XMLParser";
        assertSame(twoUpper, BeanUtil.toLowerCamelCase(twoUpper));

        // three leading upper‑case letters – only the first character is lower‑cased because the second is also upper case
        assertEquals("aBC", BeanUtil.toLowerCamelCase("ABC"));

        // first character is not a letter – it is left as‑is (a new String instance is created)
        assertEquals("1Value", BeanUtil.toLowerCamelCase("1Value"));
    }
}
