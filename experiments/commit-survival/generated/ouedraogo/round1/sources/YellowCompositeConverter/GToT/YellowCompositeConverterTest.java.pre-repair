package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collections;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class YellowCompositeConverterTest {

    /**
     * Helper converter that simply returns the string supplied at construction time.
     */
    private static class FixedStringConverter<E> extends Converter<E> {
        private final String fixed;

        FixedStringConverter(String fixed) {
            this.fixed = fixed;
        }

        @Override
        public String convert(E event) {
            return fixed;
        }
    }

    /** -----------------------------------------------------------------------
     *  1.  Verify that the overridden getForegroundColorCode() returns the
     *      constant defined in ANSIConstants (yellow foreground).
     *  ----------------------------------------------------------------------- */
    @Test
    public void testGetForegroundColorCode_returnsYellowConstant() throws Exception {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();

        // The method is protected in the superclass, access it via reflection
        Method method = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        assertTrue(Modifier.isProtected(method.getModifiers()));
        method.setAccessible(true);

        String result = (String) method.invoke(converter, new Object());

        // Retrieve the expected constant via reflection (no direct import allowed)
        Class<?> ansiCls = Class.forName("ch.qos.logback.core.pattern.color.ANSIConstants");
        String expected = (String) ansiCls.getField("YELLOW_FG").get(null);

        assertEquals("The yellow foreground ANSI code should be returned", expected, result);
    }

    /** -----------------------------------------------------------------------
     *  2.  Basic functional test – the converter must wrap the child output with
     *      the yellow ANSI code.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testConvert_wrapsChildOutputWithYellowCode() throws Exception {
        // Child that returns a known payload
        FixedStringConverter<Object> child = new FixedStringConverter<>("payload");

        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();
        converter.setChildConverter(child);
        converter.start();   // LifeCycle start – required by CompositeConverter

        String output = converter.convert(new Object());

        // Expected pieces
        Class<?> ansiCls = Class.forName("ch.qos.logback.core.pattern.color.ANSIConstants");
        String yellow = (String) ansiCls.getField("YELLOW_FG").get(null);
        String reset = (String) ansiCls.getField("DEFAULT_FG").get(null); // typical reset constant

        assertNotNull("convert should not return null when child is present", output);
        assertThat(output, startsWith(yellow));
        assertThat(output, containsString("payload"));
        assertThat(output, endsWith(reset));
    }

    /** -----------------------------------------------------------------------
     *  3.  Edge case – child converter is null. According to the contract of
     *      CompositeConverter, a NullPointerException is expected when convert()
     *      is invoked without a child.
     *  ----------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testConvert_withoutChild_throwsNPE() {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();
        converter.start();   // must be started before convert()
        // No child set – should provoke NPE
        converter.convert(new Object());
    }

    /** -----------------------------------------------------------------------
     *  4.  Edge case – child converter returns null. The resulting string should
     *      still contain the colour codes (i.e. null is treated as empty string).
     *  ----------------------------------------------------------------------- */
    @Test
    public void testConvert_childReturnsNull_resultsOnlyColorCodes() throws Exception {
        FixedStringConverter<Object> child = new FixedStringConverter<>(null);

        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();
        converter.setChildConverter(child);
        converter.start();

        String output = converter.convert(new Object());

        Class<?> ansiCls = Class.forName("ch.qos.logback.core.pattern.color.ANSIConstants");
        String yellow = (String) ansiCls.getField("YELLOW_FG").get(null);
        String reset = (String) ansiCls.getField("DEFAULT_FG").get(null);

        // When child returns null, the base class usually treats it as empty string.
        assertEquals("Only colour codes should be present", yellow + reset, output);
    }

    /** -----------------------------------------------------------------------
     *  5.  Edge case – the event object itself is null. Most implementations accept
     *      a null event and simply forward it to the child. This test ensures that
     *      no unexpected NPE is thrown and the colour wrapping still occurs.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testConvert_nullEvent_wrappedCorrectly() throws Exception {
        FixedStringConverter<Object> child = new FixedStringConverter<>("nullEventTest");

        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();
        converter.setChildConverter(child);
        converter.start();

        String output = converter.convert(null);   // event is null

        Class<?> ansiCls = Class.forName("ch.qos.logback.core.pattern.color.ANSIConstants");
        String yellow = (String) ansiCls.getField("YELLOW_FG").get(null);
        String reset = (String) ansiCls.getField("DEFAULT_FG").get(null);

        assertNotNull(output);
        assertThat(output, startsWith(yellow));
        assertThat(output, containsString("nullEventTest"));
        assertThat(output, endsWith(reset));
    }

    /** -----------------------------------------------------------------------
     *  6.  Direct test of the protected transform() method. The method should
     *      prepend the colour code and append the reset code to the supplied
     *      string. We expose it via reflection.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testTransform_addsColourCodes() throws Exception {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();

        // Access the protected transform method from ForegroundCompositeConverterBase
        Method transformMethod = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String input = "inner";
        String transformed = (String) transformMethod.invoke(converter, new Object(), input);

        Class<?> ansiCls = Class.forName("ch.qos.logback.core.pattern.color.ANSIConstants");
        String yellow = (String) ansiCls.getField("YELLOW_FG").get(null);
        String reset = (String) ansiCls.getField("DEFAULT_FG").get(null);

        assertEquals("Transform should wrap input with colour codes",
                yellow + input + reset, transformed);
    }

    /** -----------------------------------------------------------------------
     *  7.  Verify that the converter respects the LifeCycle contract – isStarted()
     *      returns true after start() and false after stop().
     *  ----------------------------------------------------------------------- */
    @Test
    public void testLifeCycle_startStopBehavior() {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();

        assertFalse("Initially not started", converter.isStarted());

        converter.start();
        assertTrue("Should be started after start()", converter.isStarted());

        converter.stop();
        assertFalse("Should be stopped after stop()", converter.isStarted());
    }

    /** -----------------------------------------------------------------------
     *  8.  Ensure that setOptionList / getFirstOption do not interfere with colour
     *      handling – the converter should still work when options are supplied.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testOptionsDoNotAffectColourWrapping() throws Exception {
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();
        converter.setOptionList(Collections.singletonList("ignoredOption"));
        converter.setChildConverter(new FixedStringConverter<>("optTest"));
        converter.start();

        String output = converter.convert(new Object());

        Class<?> ansiCls = Class.forName("ch.qos.logback.core.pattern.color.ANSIConstants");
        String yellow = (String) ansiCls.getField("YELLOW_FG").get(null);
        String reset = (String) ansiCls.getField("DEFAULT_FG").get(null);

        assertThat(output, startsWith(yellow));
        assertThat(output, containsString("optTest"));
        assertThat(output, endsWith(reset));
    }
}
