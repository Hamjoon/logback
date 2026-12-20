package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class YellowCompositeConverterTest {

    /**
     * Helper method to create a YellowCompositeConverter with a simple child
     * converter that concatenates a fixed prefix with the event string.
     */
    private YellowCompositeConverter<String> createConverterWithChild() {
        YellowCompositeConverter<String> converter = new YellowCompositeConverter<>();

        // Simple child converter that returns a predictable string
        Converter<String> child = new Converter<String>() {
            @Override
            public String convert(String event) {
                return "child-" + (event == null ? "null" : event);
            }
        };

        converter.setChildConverter(child);
        return converter;
    }

    @Test
    public void testGetForegroundColorCode_returnsYellowConstant() throws Exception {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();

        // The method is protected, use reflection to invoke it
        Method method = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String result = (String) method.invoke(converter, new Object());

        assertEquals("Foreground color code should be the YELLOW constant",
                ANSIConstants.YELLOW_FG, result);
    }

    @Test
    public void testConvert_wrapsChildOutputWithYellowAnsiCodes() {
        YellowCompositeConverter<String> converter = createConverterWithChild();

        String event = "testEvent";
        String result = converter.convert(event);

        // Expected child output
        String expectedChildOutput = "child-" + event;

        // Verify that the result contains the child output
        assertTrue("Result should contain the child converter output",
                result.contains(expectedChildOutput));

        // Verify that the result starts with the yellow ANSI code
        assertTrue("Result should start with the yellow ANSI code",
                result.startsWith(ANSIConstants.YELLOW_FG));

        // The reset code is usually defined; if present, it should be at the end.
        // We simply check that the string is longer than the child output + prefix.
        assertTrue("Result should be longer than just the child output",
                result.length() > expectedChildOutput.length() + ANSIConstants.YELLOW_FG.length());
    }

    @Test
    public void testConvert_withNullChildConverter_returnsOnlyColorCodes() {
        YellowCompositeConverter<String> converter = new YellowCompositeConverter<>();
        // Do NOT set a child converter (remains null)

        String result = converter.convert("anyEvent");

        // When no child is set, the base class typically returns just the color code
        // and possibly a reset. We assert that the result at least starts with the yellow code.
        assertTrue("Result should start with the yellow ANSI code even when child is null",
                result.startsWith(ANSIConstants.YELLOW_FG));
    }

    @Test
    public void testConvert_childReturnsNull_handledGracefully() {
        YellowCompositeConverter<String> converter = new YellowCompositeConverter<>();

        // Child converter that deliberately returns null
        Converter<String> nullReturningChild = new Converter<String>() {
            @Override
            public String convert(String event) {
                return null;
            }
        };
        converter.setChildConverter(nullReturningChild);

        String result = converter.convert("event");

        // The base implementation should not throw; it should still produce the color codes.
        assertNotNull("Result should not be null even if child returns null", result);
        assertTrue("Result should start with the yellow ANSI code", result.startsWith(ANSIConstants.YELLOW_FG));
    }

    @Test
    public void testConvert_withNullEvent_passedToChild() {
        YellowCompositeConverter<String> converter = createConverterWithChild();

        // Pass null as the event; the child is designed to handle null safely.
        String result = converter.convert(null);

        String expectedChildOutput = "child-null";

        assertTrue("Result should contain the child output for null event",
                result.contains(expectedChildOutput));
        assertTrue("Result should start with the yellow ANSI code", result.startsWith(ANSIConstants.YELLOW_FG));
    }

    @Test
    public void testTransform_directInvocation_matchesConvertLogic() throws Exception {
        // The transform method is protected in the base class; we invoke it via reflection.
        YellowCompositeConverter<String> converter = createConverterWithChild();

        Method transformMethod = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String childOutput = "raw-output";
        String transformed = (String) transformMethod.invoke(converter, "anyEvent", childOutput);

        // The transformed string should be wrapped with the yellow ANSI code.
        assertTrue("Transformed output should start with yellow ANSI code",
                transformed.startsWith(ANSIConstants.YELLOW_FG));
        assertTrue("Transformed output should contain the original child output",
                transformed.contains(childOutput));
    }
}
