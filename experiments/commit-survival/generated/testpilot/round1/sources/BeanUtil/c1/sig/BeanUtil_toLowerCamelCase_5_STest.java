package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class BeanUtil_toLowerCamelCase_5_STest {

    @Test
    public void testToLowerCamelCase() {
        // null input should return null
        assertNull(BeanUtil.toLowerCamelCase(null));

        // empty string should be returned unchanged
        assertEquals("", BeanUtil.toLowerCamelCase(""));

        // typical conversion: first character lower‑cased
        assertEquals("myClass", BeanUtil.toLowerCamelCase("MyClass"));
        assertEquals("myClass", BeanUtil.toLowerCamelCase("myClass"));

        // single‑character strings
        assertEquals("my", BeanUtil.toLowerCamelCase("My"));
        assertEquals("m", BeanUtil.toLowerCamelCase("M"));
    }
}
