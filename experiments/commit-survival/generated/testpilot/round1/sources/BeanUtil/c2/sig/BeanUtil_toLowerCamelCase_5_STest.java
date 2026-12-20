package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class BeanUtil_toLowerCamelCase_5_STest {

    @Test
    public void testToLowerCamelCase() {
        // Normal mixed‑case input: first character should be lower‑cased
        assertEquals("fooBar", BeanUtil.toLowerCamelCase("FooBar"));

        // Already lower‑camel‑case input: should remain unchanged
        assertEquals("fooBar", BeanUtil.toLowerCamelCase("fooBar"));

        // Empty string should be returned unchanged
        assertEquals("", BeanUtil.toLowerCamelCase(""));

        // Single‑character input: should be lower‑cased
        assertEquals("a", BeanUtil.toLowerCamelCase("A"));
    }
}
