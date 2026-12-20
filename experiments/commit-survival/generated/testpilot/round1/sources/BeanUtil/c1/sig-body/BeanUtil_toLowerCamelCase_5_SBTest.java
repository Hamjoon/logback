package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class BeanUtil_toLowerCamelCase_5_SBTest {

    @Test
    public void testToLowerCamelCase() {
        // null input should return null
        assertNull("Null input must return null", BeanUtil.toLowerCamelCase(null));

        // empty string should be returned unchanged
        assertEquals("Empty string must be unchanged", "", BeanUtil.toLowerCamelCase(""));

        // single character uppercase should be lower‑cased
        assertEquals("Single uppercase character should be lower‑cased", "a", BeanUtil.toLowerCamelCase("A"));

        // first two characters uppercase -> unchanged
        assertEquals("String with two leading uppercase letters must be unchanged", "ABc", BeanUtil.toLowerCamelCase("ABc"));

        // normal conversion: first char uppercase, second lowercase
        assertEquals("Normal conversion to lower camel case", "myName", BeanUtil.toLowerCamelCase("MyName"));

        // already lower‑camel case should stay the same
        assertEquals("Already lower‑camel case must stay unchanged", "alreadyLower", BeanUtil.toLowerCamelCase("alreadyLower"));
    }
}
