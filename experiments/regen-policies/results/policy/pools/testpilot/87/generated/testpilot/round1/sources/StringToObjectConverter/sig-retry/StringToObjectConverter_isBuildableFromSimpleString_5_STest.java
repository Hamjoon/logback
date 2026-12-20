package ch.qos.logback.core.joran.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class StringToObjectConverter_isBuildableFromSimpleString_5_STest {

    @Test
    public void testIsBuildableFromSimpleString() {
        // Primitive wrapper and core types that are known to be buildable
        assertTrue(StringToObjectConverter.isBuildableFromSimpleString(String.class));
        assertTrue(StringToObjectConverter.isBuildableFromSimpleString(Integer.class));
        assertTrue(StringToObjectConverter.isBuildableFromSimpleString(Boolean.class));
        assertTrue(StringToObjectConverter.isBuildableFromSimpleString(Long.class));
        assertTrue(StringToObjectConverter.isBuildableFromSimpleString(Float.class));
        assertTrue(StringToObjectConverter.isBuildableFromSimpleString(Double.class));

        // A class that has a public constructor taking a single String argument
        class WithStringCtor {
            public WithStringCtor(String s) { }
        }
        assertTrue(StringToObjectConverter.isBuildableFromSimpleString(WithStringCtor.class));

        // A class that provides a static valueOf(String) method
        class WithValueOf {
            public static WithValueOf valueOf(String s) { return new WithValueOf(); }
        }
        assertTrue(StringToObjectConverter.isBuildableFromSimpleString(WithValueOf.class));

        // A class that does NOT meet any of the buildable criteria
        class NoStringCtor { }
        assertFalse(StringToObjectConverter.isBuildableFromSimpleString(NoStringCtor.class));
    }
}
