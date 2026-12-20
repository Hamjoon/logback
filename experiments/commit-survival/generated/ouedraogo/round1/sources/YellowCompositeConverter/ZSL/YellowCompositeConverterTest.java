package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.ColorConstants;
import ch.qos.logback.core.pattern.color.YellowCompositeConverter;
import ch.qos.logback.core.pattern.color.ForegroundCompositeConverterBase;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Collections;

import static org.junit.Assert.*;

public class YellowCompositeConverterTest {

    /**
     * Utility method to invoke a protected method via reflection.
     */
    private static Object invokeProtected(Object target, String methodName, Class<?>[] paramTypes, Object... args)
            throws Exception {
        Method method = target.getClass().getDeclaredMethod(methodName, paramTypes);
        method.setAccessible(true);
        return method.invoke(target, args);
    }

    @Test
    public void testGetForegroundColorCode_returnsYellowConstant() throws Exception {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();
        // getForegroundColorCode is protected; use reflection.
        String colorCode = (String) invokeProtected(converter, "getForegroundColorCode",
                new Class<?>[]{Object.class}, (Object) null);
        assertEquals("Foreground color code should be the ANSI yellow constant",
                ANSIConstants.YELLOW_FG, colorCode);
    }

    @Test
    public void testTransformWrapsInputWithAnsiCodes() throws Exception {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();
        String input = "sample message";

        // invoke the protected transform method
        String result = (String) invokeProtected(converter, "transform",
                new Class<?>[]{Object.class, String.class}, null, input);

        // The result should start with the yellow foreground code
        assertTrue("Result should start with the yellow ANSI code",
                result.startsWith(ANSIConstants.YELLOW_FG));

        // The result should end with the reset code (ANSIConstants.DEFAULT is the usual reset)
        // If DEFAULT is not defined, fall back to checking that the string contains the reset escape.
        String resetCode = ANSIConstants.DEFAULT != null ? ANSIConstants.DEFAULT : "\u001b[0m";
        assertTrue("Result should end with the reset ANSI code",
                result.endsWith(resetCode));

        // The original message should be present in the middle
        assertTrue("Result should contain the original message",
                result.contains(input));
    }

    @Test
    public void testLifecycleMethods() {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();

        // By default the converter should not be started
        assertFalse("Converter should not be started initially", converter.isStarted());

        // Start and verify
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Stop and verify
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    @Test
    public void testChildConverterSetAndGet() {
        YellowCompositeConverter<Object> parent = new YellowCompositeConverter<>();
        YellowCompositeConverter<Object> child = new YellowCompositeConverter<>();

        // Initially there is no child
        assertNull("Initial child converter should be null", parent.getChildConverter());

        // Set the child and verify
        parent.setChildConverter(child);
        assertSame("Child converter retrieved should be the same instance that was set",
                child, parent.getChildConverter());
    }

    @Test
    public void testConvertReturnsNullWhenNoChild() {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();

        // No child converter set – convert should return null (as per CompositeConverter contract)
        assertNull("convert() should return null when no child converter is present",
                converter.convert(new Object()));
    }

    @Test
    public void testConvertDelegatesToChildAndWrapsResult() throws Exception {
        // Parent converter (the one we are testing)
        YellowCompositeConverter<Object> parent = new YellowCompositeConverter<>();

        // Child converter – use another YellowCompositeConverter as a concrete instance.
        // This child will have no further child, so its convert() will return null.
        // To get a non‑null payload we set a simple literal child using the built‑in
        // LiteralConverter via reflection (the library provides it as a concrete class).
        // Since we cannot subclass library abstract classes, we rely on the existing
        // LiteralConverter implementation.

        // Create a LiteralConverter that simply returns a fixed string.
        // The class name in Logback is ch.qos.logback.core.pattern.LiteralConverter.
        // We instantiate it via reflection to avoid direct compile‑time dependency.
        Class<?> literalConverterClass = Class.forName("ch.qos.logback.core.pattern.LiteralConverter");
        Converter<Object> literalConverter = (Converter<Object>) literalConverterClass.getDeclaredConstructor().newInstance();

        // Set the literal value (the field is named "literal").
        java.lang.reflect.Field literalField = literalConverterClass.getDeclaredField("literal");
        literalField.setAccessible(true);
        literalField.set(literalConverter, "inner payload");

        // Assemble the hierarchy: parent -> child (yellow) -> literal
        YellowCompositeConverter<Object> child = new YellowCompositeConverter<>();
        child.setChildConverter(literalConverter);
        parent.setChildConverter(child);

        // Convert using the parent; we expect the output to be wrapped twice with the yellow code.
        String result = parent.convert(new Object());

        // Verify that the result contains the yellow code twice (once for each yellow converter)
        String yellow = ANSIConstants.YELLOW_FG;
        int firstIdx = result.indexOf(yellow);
        assertTrue("Result should contain the yellow ANSI code", firstIdx >= 0);
        int secondIdx = result.indexOf(yellow, firstIdx + yellow.length());
        assertTrue("Result should contain the yellow ANSI code a second time", secondIdx >= 0);

        // Verify that the original payload is present
        assertTrue("Result should contain the literal payload", result.contains("inner payload"));
    }
}
