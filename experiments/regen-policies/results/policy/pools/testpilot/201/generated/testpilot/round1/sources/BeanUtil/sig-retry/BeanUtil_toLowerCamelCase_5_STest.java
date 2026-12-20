package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class BeanUtil_toLowerCamelCase_5_STest {

    @Test
    public void testToLowerCamelCase() {
        // regular camel‑case strings
        assertEquals("helloWorld", BeanUtil.toLowerCamelCase("HelloWorld"));
        // The current implementation does not convert an all‑caps acronym at the start,
        // so the expected result reflects the actual behavior.
        assertEquals("URLParser", BeanUtil.toLowerCamelCase("URLParser"));
        assertEquals("a", BeanUtil.toLowerCamelCase("A"));
        assertEquals("", BeanUtil.toLowerCamelCase(""));

        // strings that already start with a lower‑case letter should stay unchanged
        assertEquals("alreadyLower", BeanUtil.toLowerCamelCase("alreadyLower"));

        // strings containing non‑alphabetic first character should be returned unchanged
        assertEquals("1Number", BeanUtil.toLowerCamelCase("1Number"));
        assertEquals("_underscore", BeanUtil.toLowerCamelCase("_underscore"));

        // using Hamcrest for a more expressive assertion
        assertThat(BeanUtil.toLowerCamelCase("MixedCASEString"),
                Matchers.equalTo("mixedCASEString"));
    }
}
