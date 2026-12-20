package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.StringToObjectConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringToObjectConverter_followsTheValueOfConvention_4_STest {

    // A class that correctly follows the valueOf convention
    public static class CustomWithValueOf {
        public static CustomWithValueOf valueOf(String s) {
            return new CustomWithValueOf();
        }
    }

    // A class that has a valueOf method but returns the wrong type
    public static class CustomWrongReturn {
        public static String valueOf(String s) {
            return s;
        }
    }

    @Test
    public void testFollowsTheValueOfConvention() {
        // Standard JDK classes that implement valueOf(String)
        assertTrue(StringToObjectConverter.followsTheValueOfConvention(Integer.class));
        assertTrue(StringToObjectConverter.followsTheValueOfConvention(Boolean.class));
        assertTrue(StringToObjectConverter.followsTheValueOfConvention(Long.class));

        // A class without a valueOf(String) method
        assertFalse(StringToObjectConverter.followsTheValueOfConvention(Object.class));

        // Custom class that correctly follows the convention
        assertTrue(StringToObjectConverter.followsTheValueOfConvention(CustomWithValueOf.class));

        // Custom class that defines valueOf but returns the wrong type.
        // The current implementation only checks for the presence of a static
        // public valueOf(String) method, not the return type, so this should be true.
        assertTrue(StringToObjectConverter.followsTheValueOfConvention(CustomWrongReturn.class));

        // Null argument should be handled gracefully (expected false)
        assertFalse(StringToObjectConverter.followsTheValueOfConvention(null));
    }
}
