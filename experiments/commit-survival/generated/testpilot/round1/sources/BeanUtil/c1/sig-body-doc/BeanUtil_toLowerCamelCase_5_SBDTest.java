package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class BeanUtil_toLowerCamelCase_5_SBDTest {

    @Test
    public void testToLowerCamelCase() {
        // null input should return null
        assertNull(BeanUtil.toLowerCamelCase(null));

        // empty string should be returned unchanged
        assertEquals("", BeanUtil.toLowerCamelCase(""));

        // single character uppercase should be lower‑cased
        assertEquals("a", BeanUtil.toLowerCamelCase("A"));

        // first character already lower case – unchanged
        assertEquals("xYz", BeanUtil.toLowerCamelCase("xYz"));

        // normal case: first letter upper case, second not upper – decapitalize
        assertEquals("myString", BeanUtil.toLowerCamelCase("MyString"));

        // two consecutive leading upper case letters – unchanged
        assertEquals("URL", BeanUtil.toLowerCamelCase("URL"));
        assertEquals("XMLParser", BeanUtil.toLowerCamelCase("XMLParser"));

        // using Hamcrest for readability
        assertThat(BeanUtil.toLowerCamelCase("SimpleTest"), Matchers.equalTo("simpleTest"));
        assertThat(BeanUtil.toLowerCamelCase("ABcDef"), Matchers.equalTo("ABcDef"));
    }
}
