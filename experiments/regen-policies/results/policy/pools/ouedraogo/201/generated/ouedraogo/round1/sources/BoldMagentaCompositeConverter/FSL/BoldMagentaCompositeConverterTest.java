package ch.qos.logback.core.pattern.color;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.FormattingConverter;


import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class BoldMagentaCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that returns the event string unchanged.
     */
    private static class EchoConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /**
     * Helper to invoke the protected {@code getForegroundColorCode} method via reflection.
     */
    private String invokeGetForegroundColorCode(BoldMagentaCompositeConverter<String> converter, String event) throws Exception {
        Method m = BoldMagentaCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event);
    }

    /**
     * Helper to invoke the protected {@code transform} method via reflection.
     */
    private String invokeTransform(BoldMagentaCompositeConverter<String> converter, String event, String in) throws Exception {
        Method m = BoldMagentaCompositeConverter.class.getSuperclass().getSuperclass()
                .getDeclaredMethod("transform", Object.class, String.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event, in);
    }

    @Test
    public void testGetForegroundColorCode_returnsBoldMagenta() throws Exception {
        BoldMagentaCompositeConverter<String> converter = new BoldMagentaCompositeConverter<>();
        String code = invokeGetForegroundColorCode(converter, null);
        assertEquals(ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG, code);
    }

    @Test
    public void testTransform_addsBoldMagentaPrefix_andLeavesPayloadIntact() throws Exception {
        BoldMagentaCompositeConverter<String> converter = new BoldMagentaCompositeConverter<>();
        String payload = "sample-text";
        String result = invokeTransform(converter, null, payload);

        // The result must start with the bold‑magenta ANSI code.
        assertTrue("Result should start with the bold‑magenta prefix",
                result.startsWith(ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG));

        // The original payload must appear somewhere after the prefix.
        assertTrue("Result should contain the original payload",
                result.contains(payload));
    }

    @Test
    public void testConvert_usesChildConverter_andAppliesColor() {
        // Arrange
        BoldMagentaCompositeConverter<String> converter = new BoldMagentaCompositeConverter<>();
        EchoConverter child = new EchoConverter();
        converter.setChildConverter(child);
        converter.start(); // start the lifecycle as required by the framework

        String event = "hello‑world";

        // Act
        String result = converter.convert(event);

        // Assert
        // The result should be the child output wrapped with the bold‑magenta prefix.
        assertNotNull("convert must not return null", result);
        assertTrue("Result must start with the bold‑magenta prefix",
                result.startsWith(ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG));
        assertTrue("Result must contain the original child output",
                result.contains(event));
    }

    @Test
    public void testConvert_whenChildReturnsNull_returnsOnlyColorCodes() {
        // Child that deliberately returns null
        Converter<String> nullReturningChild = new Converter<String>() {
            @Override
            public String convert(String event) {
                return null;
            }
        };

        BoldMagentaCompositeConverter<String> converter = new BoldMagentaCompositeConverter<>();
        converter.setChildConverter(nullReturningChild);
        converter.start();

        String result = converter.convert("any-event");

        // The implementation of the base class normally appends a reset code after the payload.
        // When the payload is null we expect at least the prefix to be present and no NPE.
        assertNotNull("Result should not be null even when child returns null", result);
        assertTrue("Result should start with the bold‑magenta prefix",
                result.startsWith(ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG));
    }

    @Test
    public void testInheritanceStructure_isCorrect() {
        BoldMagentaCompositeConverter<String> converter = new BoldMagentaCompositeConverter<>();

        // Verify that the concrete class is a subclass of the expected abstract base classes.
        assertTrue("Should be instance of ForegroundCompositeConverterBase",
                converter instanceof ForegroundCompositeConverterBase);
        assertTrue("Should be instance of CompositeConverter",
                converter instanceof CompositeConverter);
        assertTrue("Should be instance of DynamicConverter",
                converter instanceof DynamicConverter);
        assertTrue("Should be instance of FormattingConverter",
                converter instanceof FormattingConverter);
        assertTrue("Should be instance of Converter",
                converter instanceof Converter);
    }
}
