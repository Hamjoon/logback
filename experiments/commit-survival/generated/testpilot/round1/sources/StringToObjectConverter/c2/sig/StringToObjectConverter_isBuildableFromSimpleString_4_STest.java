package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.StringToObjectConverter;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringToObjectConverter#isBuildableFromSimpleString()}.
 */
public class StringToObjectConverter_isBuildableFromSimpleString_4_STest {

    // A simple class without any String‑based constructor or static factory method.
    public static class NoStringCtor {
        public NoStringCtor() {}
    }

    @Test
    public void testIsBuildableFromSimpleString() {
        // Mock a ContextAware – the converter only needs it for logging, not for the logic we test.
        ContextAware mockContext = Mockito.mock(ContextAware.class);

        // 1. Types that are known to be buildable from a simple string.
        StringToObjectConverter intConverter = new StringToObjectConverter(Integer.class, mockContext);
        assertTrue("Integer should be buildable from a simple string", intConverter.isBuildableFromSimpleString());

        StringToObjectConverter stringConverter = new StringToObjectConverter(String.class, mockContext);
        assertTrue("String should be buildable from a simple string", stringConverter.isBuildableFromSimpleString());

        StringToObjectConverter boolConverter = new StringToObjectConverter(Boolean.class, mockContext);
        assertTrue("Boolean should be buildable from a simple string", boolConverter.isBuildableFromSimpleString());

        // 2. A custom class without a suitable constructor or factory method should NOT be buildable.
        StringToObjectConverter customConverter = new StringToObjectConverter(NoStringCtor.class, mockContext);
        assertFalse("Custom class without String ctor/factory should not be buildable", customConverter.isBuildableFromSimpleString());

        // 3. A class that has a public constructor taking a single String argument should be buildable.
        StringToObjectConverter dateConverter = new StringToObjectConverter(java.util.Date.class, mockContext);
        // java.util.Date has a deprecated String‑ctor; Logback treats it as buildable.
        assertTrue("java.util.Date should be considered buildable from a simple string", dateConverter.isBuildableFromSimpleString());
    }
}
