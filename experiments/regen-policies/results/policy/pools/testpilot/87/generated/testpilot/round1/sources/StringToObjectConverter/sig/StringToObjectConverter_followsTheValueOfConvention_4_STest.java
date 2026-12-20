package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.StringToObjectConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringToObjectConverter_followsTheValueOfConvention_4_STest {

    // Class with a static valueOf(String) method
    public static class WithValueOf {
        public static WithValueOf valueOf(String s) {
            return new WithValueOf();
        }
    }

    // Class with a public constructor that takes a single String argument
    public static class WithStringConstructor {
        public WithStringConstructor(String s) {
        }
    }

    // Class that has neither a valueOf(String) method nor a String constructor
    public static class NoConversion {
        public NoConversion() {
        }
    }

    @Test
    public void testFollowsTheValueOfConvention() {
        // Standard JDK classes that follow the convention
        assertTrue(StringToObjectConverter.followsTheValueOfConvention(Integer.class));
        assertTrue(StringToObjectConverter.followsTheValueOfConvention(Boolean.class));
        assertTrue(StringToObjectConverter.followsTheValueOfConvention(String.class));

        // Custom classes exercising each path
        assertTrue(StringToObjectConverter.followsTheValueOfConvention(WithValueOf.class));
        assertTrue(StringToObjectConverter.followsTheValueOfConvention(WithStringConstructor.class));

        // Class that does NOT follow the convention
        assertFalse(StringToObjectConverter.followsTheValueOfConvention(NoConversion.class));

        // Null argument should be handled gracefully
        assertFalse(StringToObjectConverter.followsTheValueOfConvention(null));
    }
}
