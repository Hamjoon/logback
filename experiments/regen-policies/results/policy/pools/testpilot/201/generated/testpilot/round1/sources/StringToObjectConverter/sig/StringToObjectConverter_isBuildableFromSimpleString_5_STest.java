package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.StringToObjectConverter;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringToObjectConverter#isBuildableFromSimpleString()}.
 */
public class StringToObjectConverter_isBuildableFromSimpleString_5_STest {

    @Test
    public void testIsBuildableFromSimpleString() {
        // Mock a ContextAware – the converter does not use it for the logic we test.
        ContextAware context = Mockito.mock(ContextAware.class);

        // 1. Simple built‑in types that are known to be buildable from a string.
        StringToObjectConverter stringConv = new StringToObjectConverter(String.class, context);
        assertTrue("String should be buildable from a simple string", stringConv.isBuildableFromSimpleString());

        StringToObjectConverter integerConv = new StringToObjectConverter(Integer.class, context);
        assertTrue("Integer should be buildable from a simple string (valueOf)", integerConv.isBuildableFromSimpleString());

        // 2. A class that has a public constructor taking a single String argument.
        class WithStringCtor {
            public WithStringCtor(String s) { /* no‑op */ }
        }
        StringToObjectConverter ctorConv = new StringToObjectConverter(WithStringCtor.class, context);
        assertTrue("Class with a String constructor should be buildable", ctorConv.isBuildableFromSimpleString());

        // 3. A class that provides a public static fromString(String) method.
        class WithFromString {
            public static WithFromString fromString(String s) { return new WithFromString(); }
        }
        StringToObjectConverter fromStringConv = new StringToObjectConverter(WithFromString.class, context);
        assertTrue("Class with a static fromString(String) method should be buildable", fromStringConv.isBuildableFromSimpleString());

        // 4. A class that has neither a suitable constructor nor a static factory method.
        class NoStringCtorOrFactory { /* empty */ }
        StringToObjectConverter noneConv = new StringToObjectConverter(NoStringCtorOrFactory.class, context);
        assertFalse("Class without String constructor or factory should NOT be buildable", noneConv.isBuildableFromSimpleString());
    }
}
