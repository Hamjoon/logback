package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.Collections;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class WhiteCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that returns a predefined string.
     */
    private static class StubConverter extends Converter<Object> {
        private final String payload;

        StubConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(Object event) {
            return payload;
        }
    }

    /**
     * Helper to invoke a protected method via reflection.
     */
    private static Object invokeProtected(Object target, String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    @Test
    public void testGetForegroundColorCode_returnsWhiteConstant() throws Exception {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        // getForegroundColorCode is protected, use reflection to call it
        String code = (String) invokeProtected(converter, "getForegroundColorCode",
                new Class<?>[]{Object.class}, new Object[]{null});
        assertEquals("Foreground color code must match the ANSI white constant",
                ANSIConstants.WHITE_FG, code);
    }

    @Test
    public void testConvert_whenStartedAndChildPresent_wrapsWithWhiteAnsiCodes() throws Exception {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();

        // Set a simple child that returns a known string
        StubConverter child = new StubConverter("payload");
        converter.setChildConverter(child);

        // The converter must be started before conversion
        converter.start();
        assertTrue("Converter should report started after start()", converter.isStarted());

        // Perform conversion
        String result = converter.convert(new Object());

        // Verify that the result contains the original payload and the white ANSI code
        assertThat("Result must contain the original child output", result, containsString("payload"));
        assertThat("Result must start with the white foreground ANSI code",
                result, startsWith(ANSIConstants.WHITE_FG));

        // Most implementations also terminate with a reset code; if such a constant exists we check it,
        // otherwise we just ensure the result is longer than the payload.
        if (ANSIConstants.DEFAULT != null) {
            assertThat("Result should end with the default/reset ANSI code",
                    result, endsWith(ANSIConstants.DEFAULT));
        }
        assertTrue("Result should be longer than the plain payload",
                result.length() > "payload".length());
    }

    @Test
    public void testConvert_whenNotStarted_returnsEmptyString() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        // Do NOT start the converter
        assertFalse("Converter must report not started before start()", converter.isStarted());

        // Even with a child set, conversion should yield an empty string
        converter.setChildConverter(new StubConverter("any"));
        String result = converter.convert(new Object());
        assertEquals("When not started, convert() must return an empty string", "", result);
    }

    @Test
    public void testConvert_whenChildIsNull_returnsEmptyString() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        // No child converter is set
        converter.start(); // start the converter so that the only gating factor is the missing child
        assertTrue(converter.isStarted());

        String result = converter.convert(new Object());
        assertEquals("When child converter is null, convert() must return an empty string", "", result);
    }

    @Test
    public void testTransform_isConsistentWithConvert() throws Exception {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        StubConverter child = new StubConverter("xyz");
        converter.setChildConverter(child);
        converter.start();

        // Use the protected transform method directly
        String transformed = (String) invokeProtected(converter, "transform",
                new Class<?>[]{Object.class, String.class},
                new Object[]{new Object(), "xyz"});

        // The public convert() method should delegate to transform() for the same input
        String converted = converter.convert(new Object());

        assertEquals("convert() should produce the same output as transform()", transformed, converted);
    }
}
