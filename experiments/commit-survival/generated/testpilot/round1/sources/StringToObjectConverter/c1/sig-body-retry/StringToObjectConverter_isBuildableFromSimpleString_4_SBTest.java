package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringToObjectConverter#isBuildableFromSimpleString()}.
 */
public class StringToObjectConverter_isBuildableFromSimpleString_4_SBTest {

    /**
     * Verify that {@code isBuildableFromSimpleString()} correctly reports whether a target
     * type can be instantiated from a simple {@code String}. The method should return {@code true}
     * for types that have a public constructor accepting a {@code String} or a static
     * {@code valueOf(String)} method, and {@code false} otherwise.
     */
    @Test
    public void testIsBuildableFromSimpleString() throws Exception {
        // Mock a Context – the converter only needs it for logging.
        Context mockContext = Mockito.mock(Context.class);

        // Integer has a static valueOf(String) method → should be buildable.
        StringToObjectConverter intConverter = new StringToObjectConverter();
        intConverter.setContext(mockContext);
        intConverter.setTargetType(Integer.class);
        assertTrue("Integer should be buildable from a simple string",
                intConverter.isBuildableFromSimpleString());

        // String is trivially buildable from a simple string.
        StringToObjectConverter stringConverter = new StringToObjectConverter();
        stringConverter.setContext(mockContext);
        stringConverter.setTargetType(String.class);
        assertTrue("String should be buildable from a simple string",
                stringConverter.isBuildableFromSimpleString());

        // java.math.BigDecimal has a public constructor that takes a String → should be buildable.
        StringToObjectConverter bigDecimalConverter = new StringToObjectConverter();
        bigDecimalConverter.setContext(mockContext);
        bigDecimalConverter.setTargetType(java.math.BigDecimal.class);
        assertTrue("BigDecimal should be buildable from a simple string",
                bigDecimalConverter.isBuildableFromSimpleString());

        // A custom class without a String constructor or valueOf method → should NOT be buildable.
        StringToObjectConverter customConverter = new StringToObjectConverter();
        customConverter.setContext(mockContext);
        customConverter.setTargetType(NoStringConstructor.class);
        assertFalse("NoStringConstructor should NOT be buildable from a simple string",
                customConverter.isBuildableFromSimpleString());
    }

    /** Simple class that lacks any String‑based constructor or static valueOf method. */
    public static class NoStringConstructor {
        public NoStringConstructor() {
        }
    }
}
