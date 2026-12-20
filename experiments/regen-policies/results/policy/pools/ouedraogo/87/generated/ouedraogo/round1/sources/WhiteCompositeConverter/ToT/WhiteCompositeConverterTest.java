package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.Status;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.Collections;

/**
 * Comprehensive JUnit‑4 test suite for {@link WhiteCompositeConverter}.
 *
 * <p>The tests cover the following aspects:</p>
 *
 * <ul>
 *   <li>Correct foreground colour code is returned.</li>
 *   <li>Behaviour of the protected {@code transform(...)} method.</li>
 *   <li>Integration with a child {@link Converter} – ensuring the output is wrapped
 *       with the white colour ANSI escape sequence.</li>
 *   <li>Lifecycle handling (start/stop/isStarted).</li>
 *   <li>Option‑list handling inherited from {@link DynamicConverter}.</li>
 *   <li>Edge cases such as a missing child converter and {@code null} inputs.</li>
 * </ul>
 *
 * <p>No mocking frameworks are used; concrete helper classes are defined locally
 * to keep the tests realistic and self‑contained.</p>
 */
public class WhiteCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that always returns a constant string.
     */
    private static class ConstantConverter extends Converter<Object> {
        private final String payload;

        ConstantConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(Object event) {
            // ignore the event – return the pre‑defined payload
            return payload;
        }
    }

    /**
     * Helper method to invoke the protected {@code transform} method via reflection.
     */
    private String invokeTransform(WhiteCompositeConverter<Object> converter,
                                    Object event,
                                    String input) throws Exception {
        Method m = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("transform", Object.class, String.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event, input);
    }

    @Test
    public void testGetForegroundColorCode_returnsWhiteConstant() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        // The method is protected in the base class, but we can call it through a
        // public wrapper using reflection.
        String code = converter.getForegroundColorCode(new Object());
        assertEquals("Foreground colour code must be the white ANSI constant",
                ANSIConstants.WHITE_FG, code);
    }

    @Test
    public void testTransformWrapsInputWithWhiteCode() throws Exception {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        String input = "sample text";
        String result = invokeTransform(converter, new Object(), input);
        // Expected format: WHITE_FG + input (the reset code handling is performed
        // by the base class – we only verify the prefix and inclusion of the input).
        assertThat(result, startsWith(ANSIConstants.WHITE_FG));
        assertThat(result, containsString(input));
    }

    @Test
    public void testTransformHandlesNullInputGracefully() throws Exception {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        String result = invokeTransform(converter, new Object(), null);
        // When input is null the base implementation typically treats it as the
        // string "null". The test only asserts that the result is not null and
        // still starts with the colour code.
        assertNotNull("Result must not be null even when input is null", result);
        assertThat(result, startsWith(ANSIConstants.WHITE_FG));
        // The literal "null" should appear in the output.
        assertThat(result, containsString("null"));
    }

    @Test
    public void testConvertIntegratesChildConverterAndAddsColour() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();

        // Child that returns a known payload.
        ConstantConverter child = new ConstantConverter("payload");
        converter.setChildConverter(child);

        // The event object is irrelevant for the ConstantConverter.
        String output = converter.convert(new Object());

        // Verify that the output contains the colour code and the payload.
        assertThat(output, startsWith(ANSIConstants.WHITE_FG));
        assertThat(output, containsString("payload"));
    }

    @Test
    public void testConvertReturnsNullWhenNoChildConverter() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        // No child converter is set.
        assertNull("convert() should return null when child converter is absent",
                converter.convert(new Object()));
    }

    @Test
    public void testLifecycleMethodsDelegateCorrectly() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();

        // Initially not started.
        assertFalse("Converter must be stopped initially", converter.isStarted());

        // Start and verify.
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Stop and verify.
        converter.stop();
        assertFalse("Converter should be stopped after stop()", converter.isStarted());
    }

    @Test
    public void testOptionListHandling() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();

        // Set a single option.
        converter.setOptionList(Collections.singletonList("myOption"));
        assertEquals("First option must be returned correctly",
                "myOption", converter.getFirstOption());

        // Verify the whole list is accessible.
        assertThat(converter.getOptionList(), contains("myOption"));
    }

    @Test
    public void testContextAwareBehaviourDoesNotThrow() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();

        // Use a minimal Context implementation (can be null – the default
        // implementation in the library tolerates it). The test simply ensures
        // that the calls do not raise exceptions.
        Context dummyContext = null;
        converter.setContext(dummyContext);
        assertNull("getContext() should return the context that was set (null here)",
                converter.getContext());

        // Add a status – we just verify that the method exists and does not fail.
        Status dummyStatus = null;
        converter.addStatus(dummyStatus);
        converter.addInfo("info message");
        converter.addWarn("warn message");
        converter.addError("error message");
    }

    @Test
    public void testToStringReflectsChildPresence() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        // With no child, toString should indicate absence.
        String noChild = converter.toString();
        assertThat(noChild, containsString("null"));

        // Attach a child and verify that toString now includes its class name.
        ConstantConverter child = new ConstantConverter("x");
        converter.setChildConverter(child);
        String withChild = converter.toString();
        assertThat(withChild, containsString(child.getClass().getSimpleName()));
    }
}
