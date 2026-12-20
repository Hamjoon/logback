package ch.qos.logback.core.joran.util;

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

    /**
     * Helper that creates a {@link StringToObjectConverter}, sets the target type
     * and the {@link ContextAware} instance.
     */
    private StringToObjectConverter createConverter(Class<?> target, ContextAware context) {
        StringToObjectConverter converter = new StringToObjectConverter();
        converter.setTargetType(target);
        converter.setContextAware(context);
        return converter;
    }

    @Test
    public void testIsBuildableFromSimpleString() {
        // Mock a ContextAware – the converter only needs it for logging, not for the logic we test.
        ContextAware mockContext = Mockito.mock(ContextAware.class);

        // 1. Types that are known to be buildable from a simple string.
        StringToObjectConverter intConverter = createConverter(Integer.class, mockContext);
        assertTrue("Integer should be buildable from a simple string", intConverter.isBuildableFromSimpleString());

        StringToObjectConverter stringConverter = createConverter(String.class, mockContext);
        assertTrue("String should be buildable from a simple string", stringConverter.isBuildableFromSimpleString());

        StringToObjectConverter boolConverter = createConverter(Boolean.class, mockContext);
        assertTrue("Boolean should be buildable from a simple string", boolConverter.isBuildableFromSimpleString());

        // 2. A custom class without a suitable constructor or factory method should NOT be buildable.
        StringToObjectConverter customConverter = createConverter(NoStringCtor.class, mockContext);
        assertFalse("Custom class without String ctor/factory should not be buildable",
                customConverter.isBuildableFromSimpleString());

        // 3. A class that has a public constructor taking a single String argument should be buildable.
        StringToObjectConverter dateConverter = createConverter(java.util.Date.class, mockContext);
        // java.util.Date has a deprecated String‑ctor; Logback treats it as buildable.
        assertTrue("java.util.Date should be considered buildable from a simple string",
                dateConverter.isBuildableFromSimpleString());
    }
}
