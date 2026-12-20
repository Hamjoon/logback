package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class GreenCompositeConverterTest {

    /**
     * Helper converter that simply returns a fixed string.
     */
    private static class FixedStringConverter extends Converter<Object> {
        private final String text;

        FixedStringConverter(String text) {
            this.text = text;
        }

        @Override
        public String convert(Object event) {
            return text;
        }
    }

    /**
     * 1. Verify that the public API of GreenCompositeConverter contains the expected
     *    methods (inherited from the super‑classes).
     */
    @Test
    public void testPublicMethodsPresence() throws NoSuchMethodException {
        Class<?> clazz = GreenCompositeConverter.class;

        // methods declared in this class
        assertNotNull(clazz.getMethod("getForegroundColorCode", Object.class));

        // methods inherited from CompositeConverter
        assertNotNull(clazz.getMethod("convert", Object.class));
        assertNotNull(clazz.getMethod("getChildConverter"));
        assertNotNull(clazz.getMethod("setChildConverter", Converter.class));
        assertNotNull(clazz.getMethod("toString"));

        // methods inherited from DynamicConverter / LifeCycle
        assertNotNull(clazz.getMethod("start"));
        assertNotNull(clazz.getMethod("stop"));
        assertNotNull(clazz.getMethod("isStarted"));
        assertNotNull(clazz.getMethod("setOptionList", List.class));
        assertNotNull(clazz.getMethod("getFirstOption"));
    }

    /**
     * 2. Basic conversion test – the child converter returns a simple string and the
     *    result must be wrapped with the green ANSI colour code.
     */
    @Test
    public void testConvertSimple() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        FixedStringConverter child = new FixedStringConverter("hello");
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        // The result must contain the green foreground code defined in ANSIConstants
        assertNotNull(result);
        assertTrue("Result should start with GREEN code", result.startsWith(ANSIConstants.GREEN_FG));
        assertTrue("Result should contain the original text", result.contains("hello"));
        // Most implementations also append a reset code (DEFAULT_FG) after the text
        // We accept both possibilities – either the reset code is present or the string ends with the text.
        if (result.endsWith(ANSIConstants.DEFAULT_FG)) {
            // ok, reset code present
        } else {
            assertTrue("Result should end with the original text when no reset code is used",
                    result.endsWith("hello"));
        }
    }

    /**
     * 3. Edge case – child converter returns an empty string.
     */
    @Test
    public void testConvertEmptyChildOutput() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        FixedStringConverter child = new FixedStringConverter("");
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        assertNotNull(result);
        // Even if the child output is empty we still expect the colour code to be emitted
        assertTrue(result.startsWith(ANSIConstants.GREEN_FG));
        // The body after the colour code should be empty (or just the reset code)
        String afterPrefix = result.substring(ANSIConstants.GREEN_FG.length());
        if (afterPrefix.isEmpty()) {
            // ok – no reset code either
        } else {
            // if a reset code is added it should be exactly the default reset code
            assertEquals(ANSIConstants.DEFAULT_FG, afterPrefix);
        }
    }

    /**
     * 4. Edge case – child converter is null. According to the contract of
     *    CompositeConverter, a null child should result in a null conversion.
     */
    @Test
    public void testConvertNullChild() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        converter.setChildConverter(null);

        String result = converter.convert(new Object());
        assertNull("When child converter is null, convert() should return null", result);
    }

    /**
     * 5. Edge case – event argument is null. The colour code does not depend on the
     *    event, therefore the method should still work.
     */
    @Test
    public void testConvertNullEvent() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        FixedStringConverter child = new FixedStringConverter("nullEvent");
        converter.setChildConverter(child);

        String result = converter.convert(null);
        assertNotNull(result);
        assertTrue(result.contains("nullEvent"));
        assertTrue(result.startsWith(ANSIConstants.GREEN_FG));
    }

    /**
     * 6. Lifecycle handling – start() should mark the converter as started,
     *    stop() should reset the flag.
     */
    @Test
    public void testLifecycle() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        assertFalse("Initially not started", converter.isStarted());

        converter.start();
        assertTrue("After start() it should be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() it should no longer be started", converter.isStarted());
    }

    /**
     * 7. Option list handling – verify that an option list can be set and the first
     *    option can be retrieved. Also test the empty‑list edge case.
     */
    @Test
    public void testOptionList() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();

        List<String> options = new ArrayList<>();
        options.add("firstOption");
        options.add("secondOption");
        converter.setOptionList(options);

        assertEquals("firstOption", converter.getFirstOption());

        // Empty list should result in a null first option
        converter.setOptionList(Collections.emptyList());
        assertNull("Empty option list should yield null first option", converter.getFirstOption());
    }

    /**
     * 8. toString() should return a non‑null representation that includes the class name.
     */
    @Test
    public void testToString() {
        GreenCompositeConverter<Object> converter = new GreenCompositeConverter<>();
        String s = converter.toString();
        assertNotNull(s);
        assertTrue(s.contains("GreenCompositeConverter"));
    }
}
