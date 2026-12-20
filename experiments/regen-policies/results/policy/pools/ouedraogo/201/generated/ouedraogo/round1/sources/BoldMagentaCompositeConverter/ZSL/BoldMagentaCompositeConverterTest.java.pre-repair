package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldMagentaCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.Collections;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BoldMagentaCompositeConverterTest {

    /**
     * Helper child converter that simply returns a predefined string.
     */
    private static class FixedStringConverter extends Converter<Object> {
        private final String payload;

        FixedStringConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(Object event) {
            return payload;
        }

        @Override
        public void write(StringBuilder buf, Object event) {
            buf.append(payload);
        }
    }

    /**
     * Retrieves the protected {@code getForegroundColorCode} method via reflection
     * and invokes it on the supplied converter instance.
     */
    private String invokeGetForegroundColorCode(BoldMagentaCompositeConverter<Object> converter,
                                                Object event) throws Exception {
        Method m = BoldMagentaCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event);
    }

    /**
     * Retrieves the protected {@code transform} method via reflection and invokes it.
     */
    private String invokeTransform(BoldMagentaCompositeConverter<Object> converter,
                                   Object event, String in) throws Exception {
        Method m = BoldMagentaCompositeConverter.class
                .getDeclaredMethod("transform", Object.class, String.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event, in);
    }

    @Test
    public void testGetForegroundColorCode_returnsBoldMagenta() throws Exception {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();
        String code = invokeGetForegroundColorCode(converter, null);
        // The expected code is the concatenation of BOLD and MAGENTA_FG constants.
        String expected = ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG;
        assertEquals("Foreground color code should be bold magenta", expected, code);
    }

    @Test
    public void testTransformWrapsInputWithColorCodes() throws Exception {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();
        String input = "sample message";

        String result = invokeTransform(converter, null, input);
        assertNotNull("Result of transform must not be null for non‑null input", result);

        // Verify that the result starts with the expected ANSI prefix.
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG;
        assertThat(result, startsWith(expectedPrefix));

        // Verify that the original payload appears unchanged inside the result.
        assertThat(result, containsString(input));
    }

    @Test
    public void testConvertDelegatesToChildAndAddsColorCodes() throws Exception {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();

        // Child that returns a known string.
        FixedStringConverter child = new FixedStringConverter("child-output");
        converter.setChildConverter(child);

        String converted = converter.convert(new Object());

        // The conversion should wrap the child's output.
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG;
        assertThat(converted, startsWith(expectedPrefix));
        assertThat(converted, containsString("child-output"));
    }

    @Test
    public void testConvertReturnsNullWhenChildReturnsNull() throws Exception {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();

        // Child that deliberately returns null.
        FixedStringConverter child = new FixedStringConverter(null) {
            @Override
            public String convert(Object event) {
                return null;
            }
        };
        converter.setChildConverter(child);

        String result = converter.convert(new Object());
        assertNull("When the child converter returns null, convert should also return null", result);
    }

    @Test
    public void testTransformReturnsNullWhenInputIsNull() throws Exception {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();
        String result = invokeTransform(converter, null, null);
        assertNull("Transform should return null when supplied input is null", result);
    }

    @Test
    public void testConverterHandlesOptionListGracefully() {
        BoldMagentaCompositeConverter<Object> converter = new BoldMagentaCompositeConverter<>();
        // The class does not use options, but we ensure that setting them does not explode.
        converter.setOptionList(Collections.singletonList("unusedOption"));
        assertEquals("First option should be the one we set", "unusedOption", converter.getFirstOption());
    }
}
