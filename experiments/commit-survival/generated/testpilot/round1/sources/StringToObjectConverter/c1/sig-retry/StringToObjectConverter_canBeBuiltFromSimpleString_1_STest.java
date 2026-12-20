package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.StringToObjectConverter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.util.Date;

/**
 * Tests for {@link StringToObjectConverter#canBeBuiltFromSimpleString(Class)}.
 */
public class StringToObjectConverter_canBeBuiltFromSimpleString_1_STest {

    // Simple enum for testing enum handling
    private enum TestEnum {
        ONE, TWO
    }

    // Simple class that has a public constructor taking a single String argument
    private static class WithStringCtor {
        public WithStringCtor(String s) {
        }
    }

    // Simple class that has a static valueOf(String) method (another way the converter can build an instance)
    private static class WithValueOf {
        public static WithValueOf valueOf(String s) {
            return new WithValueOf();
        }
    }

    @Test
    public void testCanBeBuiltFromSimpleString() {
        // Positive cases – should be buildable from a simple string
        assertTrue("String should be buildable",
                StringToObjectConverter.canBeBuiltFromSimpleString(String.class));
        assertTrue("primitive int should be buildable",
                StringToObjectConverter.canBeBuiltFromSimpleString(int.class));
        assertTrue("enum should be buildable",
                StringToObjectConverter.canBeBuiltFromSimpleString(TestEnum.class));
        assertTrue("custom class with String ctor should be buildable",
                StringToObjectConverter.canBeBuiltFromSimpleString(WithStringCtor.class));
        assertTrue("custom class with static valueOf(String) should be buildable",
                StringToObjectConverter.canBeBuiltFromSimpleString(WithValueOf.class));

        // Negative cases – should NOT be buildable from a simple string
        assertFalse("java.io.File (no static valueOf/fromString) should NOT be buildable",
                StringToObjectConverter.canBeBuiltFromSimpleString(File.class));
        assertFalse("java.util.Date (no String ctor) should NOT be buildable",
                StringToObjectConverter.canBeBuiltFromSimpleString(Date.class));
        assertFalse("Object (no String ctor) should NOT be buildable",
                StringToObjectConverter.canBeBuiltFromSimpleString(Object.class));
    }
}
