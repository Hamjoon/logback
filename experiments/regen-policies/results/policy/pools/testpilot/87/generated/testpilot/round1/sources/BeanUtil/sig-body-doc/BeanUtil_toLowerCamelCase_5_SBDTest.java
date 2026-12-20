package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class BeanUtil_toLowerCamelCase_5_SBDTest {

    @Test
    public void testToLowerCamelCase() {
        // null input should return null
        assertNull(BeanUtil.toLowerCamelCase(null));

        // empty string should be returned unchanged
        assertEquals("", BeanUtil.toLowerCamelCase(""));

        // when the first two characters are uppercase, the string is returned unchanged
        assertEquals("URLParser", BeanUtil.toLowerCamelCase("URLParser"));
        assertEquals("ABc", BeanUtil.toLowerCamelCase("ABc"));

        // normal case: first character is decapitalized
        assertEquals("myString", BeanUtil.toLowerCamelCase("MyString"));
        assertEquals("abc", BeanUtil.toLowerCamelCase("Abc"));
        assertEquals("a", BeanUtil.toLowerCamelCase("A"));

        // single‑character strings are lower‑cased
        assertEquals("b", BeanUtil.toLowerCamelCase("B"));
    }
}
