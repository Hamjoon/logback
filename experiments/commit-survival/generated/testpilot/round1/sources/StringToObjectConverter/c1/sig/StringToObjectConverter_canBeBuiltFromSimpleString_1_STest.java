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

    @Test
    public void testCanBeBuiltFromSimpleString() {
        // Positive cases – should be buildable from a simple string
        assertTrue("String should be buildable", 
                StringToObjectConverter.canBeBuiltFromSimpleString(String.class));
        assertTrue("primitive int should be buildable", 
                StringToObjectConverter.canBeBuiltFromSimpleString(int.class));
        assertTrue("enum should be buildable", 
                StringToObjectConverter.canBeBuiltFromSimpleString(TestEnum.class));
        assertTrue("java.io.File (has String ctor) should be buildable", 
                StringToObjectConverter.canBeBuiltFromSimpleString(File.class));
        assertTrue("custom class with String ctor should be buildable", 
                StringToObjectConverter.canBeBuiltFromSimpleString(WithStringCtor.class));

        // Negative cases – should NOT be buildable from a simple string
        assertFalse("java.util.Date (no String ctor) should NOT be buildable", 
                StringToObjectConverter.canBeBuiltFromSimpleString(Date.class));
        assertFalse("Object (no String ctor) should NOT be buildable", 
                StringToObjectConverter.canBeBuiltFromSimpleString(Object.class));
    }
}
