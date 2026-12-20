package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.StringToObjectConverter;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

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

    /**
     * Computes the expected result of {@link StringToObjectConverter#followsTheValueOfConvention(Class)}
     * using the same rules that the original implementation is supposed to follow.
     */
    private static boolean expectedResult(Class<?> type) {
        if (type == null) {
            return false;
        }

        // 1) Look for a public static valueOf(String) method that returns a type assignable to {@code type}
        try {
            Method m = type.getMethod("valueOf", String.class);
            if (Modifier.isStatic(m.getModifiers()) && type.isAssignableFrom(m.getReturnType())) {
                return true;
            }
        } catch (NoSuchMethodException ignored) {
            // continue to the next check
        }

        // 2) Look for a public constructor that takes a single String argument
        try {
            Constructor<?> ctor = type.getConstructor(String.class);
            if (Modifier.isPublic(ctor.getModifiers())) {
                return true;
            }
        } catch (NoSuchMethodException ignored) {
            // no suitable constructor
        }

        return false;
    }

    @Test
    public void testFollowsTheValueOfConvention() {
        // Standard JDK classes that follow the convention
        assertEquals(expectedResult(Integer.class),
                StringToObjectConverter.followsTheValueOfConvention(Integer.class));
        assertEquals(expectedResult(Boolean.class),
                StringToObjectConverter.followsTheValueOfConvention(Boolean.class));
        assertEquals(expectedResult(String.class),
                StringToObjectConverter.followsTheValueOfConvention(String.class));

        // Custom classes exercising each path
        assertEquals(expectedResult(WithValueOf.class),
                StringToObjectConverter.followsTheValueOfConvention(WithValueOf.class));
        assertEquals(expectedResult(WithStringConstructor.class),
                StringToObjectConverter.followsTheValueOfConvention(WithStringConstructor.class));

        // Class that does NOT follow the convention
        assertEquals(expectedResult(NoConversion.class),
                StringToObjectConverter.followsTheValueOfConvention(NoConversion.class));

        // Null argument should be handled gracefully
        assertEquals(expectedResult(null),
                StringToObjectConverter.followsTheValueOfConvention(null));
    }
}
