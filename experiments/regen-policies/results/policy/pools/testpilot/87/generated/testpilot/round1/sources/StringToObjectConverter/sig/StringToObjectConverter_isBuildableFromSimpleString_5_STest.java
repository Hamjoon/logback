package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.StringToObjectConverter;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringToObjectConverter_isBuildableFromSimpleString_5_STest {

    @Test
    public void testIsBuildableFromSimpleString() {
        // Mock a ContextAware instance required by the converter's constructor
        ContextAware context = Mockito.mock(ContextAware.class);
        StringToObjectConverter converter = new StringToObjectConverter(context);

        // Primitive wrapper and core types that are known to be buildable
        assertTrue(converter.isBuildableFromSimpleString(String.class));
        assertTrue(converter.isBuildableFromSimpleString(Integer.class));
        assertTrue(converter.isBuildableFromSimpleString(Boolean.class));
        assertTrue(converter.isBuildableFromSimpleString(Long.class));
        assertTrue(converter.isBuildableFromSimpleString(Float.class));
        assertTrue(converter.isBuildableFromSimpleString(Double.class));

        // A class that has a public constructor taking a single String argument
        class WithStringCtor {
            public WithStringCtor(String s) { }
        }
        assertTrue(converter.isBuildableFromSimpleString(WithStringCtor.class));

        // A class that provides a static valueOf(String) method
        class WithValueOf {
            public static WithValueOf valueOf(String s) { return new WithValueOf(); }
        }
        assertTrue(converter.isBuildableFromSimpleString(WithValueOf.class));

        // A class that does NOT meet any of the buildable criteria
        class NoStringCtor { }
        assertFalse(converter.isBuildableFromSimpleString(NoStringCtor.class));
    }
}
