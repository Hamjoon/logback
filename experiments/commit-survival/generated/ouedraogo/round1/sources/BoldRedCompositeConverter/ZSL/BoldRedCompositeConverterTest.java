/*
 * BoldRedCompositeConverterTest.java
 *
 * Comprehensive JUnit 4 test suite for {@link BoldRedCompositeConverter}.
 *
 * The tests verify:
 * 1. The colour code returned by {@code getForegroundColorCode}.
 * 2. Life‑cycle handling (start/stop/isStarted) inherited from {@link DynamicConverter}.
 * 3. Option list handling (setOptionList / getFirstOption).
 * 4. Proper delegation to a child {@link Converter} and wrapping of its output with the ANSI codes.
 * 5. Context handling (setContext / getContext) – exercised with a null context (real object not required).
 *
 * All tests are written in the same package as the class under test so that protected
 * members can be accessed directly without reflection.
 */
package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.spi.Context;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class BoldRedCompositeConverterTest {

    /**
     * Simple {@link Converter} implementation that always returns a predefined string.
     */
    private static class FixedStringConverter extends Converter<String> {
        private final String fixedValue;

        FixedStringConverter(String fixedValue) {
            this.fixedValue = fixedValue;
        }

        @Override
        public String convert(String event) {
            return fixedValue;
        }
    }

    @Test
    public void testGetForegroundColorCode_returnsBoldRed() {
        BoldRedCompositeConverter<String> converter = new BoldRedCompositeConverter<>();
        // The method is protected, but we are in the same package, so we can call it directly.
        String colourCode = converter.getForegroundColorCode("anyEvent");
        assertEquals("Foreground colour code must be BOLD + RED_FG",
                ANSIConstants.BOLD + ANSIConstants.RED_FG,
                colourCode);
    }

    @Test
    public void testLifeCycle_startAndStop() {
        BoldRedCompositeConverter<String> converter = new BoldRedCompositeConverter<>();
        // Initially not started
        assertFalse("Converter should not be started before start()", converter.isStarted());

        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    @Test
    public void testOptionList_handling() {
        BoldRedCompositeConverter<String> converter = new BoldRedCompositeConverter<>();

        // Empty option list – getFirstOption should return null
        converter.setOptionList(Collections.emptyList());
        assertNull("First option should be null for empty list", converter.getFirstOption());

        // Non‑empty list
        List<String> options = Arrays.asList("opt1", "opt2", "opt3");
        converter.setOptionList(options);
        assertEquals("First option must be the first element of the list",
                "opt1", converter.getFirstOption());

        // Verify the internal list is the same instance (not required but useful)
        assertSame("Internal option list should be the one we set",
                options, converter.getOptionList());
    }

    @Test
    public void testConvert_delegatesToChildAndWrapsWithAnsiCodes() {
        BoldRedCompositeConverter<String> converter = new BoldRedCompositeConverter<>();

        // Child that returns a known payload
        String childPayload = "payload";
        FixedStringConverter child = new FixedStringConverter(childPayload);
        converter.setChildConverter(child);

        // Convert with a null event (event value is irrelevant for this converter)
        String result = converter.convert(null);

        // The result must contain the child's payload
        assertNotNull("Result of convert() must not be null", result);
        assertTrue("Result must contain the child converter's output",
                result.contains(childPayload));

        // It must also contain the ANSI colour codes defined for bold red
        assertTrue("Result must contain the BOLD ANSI code",
                result.contains(ANSIConstants.BOLD));
        assertTrue("Result must contain the RED foreground ANSI code",
                result.contains(ANSIConstants.RED_FG));
    }

    @Test
    public void testSetAndGetContext_withNullContext() {
        BoldRedCompositeConverter<String> converter = new BoldRedCompositeConverter<>();

        // Setting a null context is legal – we just ensure the getter returns the same reference
        converter.setContext(null);
        Context ctx = converter.getContext();
        assertNull("Context should be null after setting null", ctx);
    }

    @Test
    public void testChildConverterAccessors() {
        BoldRedCompositeConverter<String> converter = new BoldRedCompositeConverter<>();

        FixedStringConverter child = new FixedStringConverter("x");
        converter.setChildConverter(child);

        Converter<String> retrieved = converter.getChildConverter();
        assertSame("getChildConverter must return the previously set child", child, retrieved);
    }
}
