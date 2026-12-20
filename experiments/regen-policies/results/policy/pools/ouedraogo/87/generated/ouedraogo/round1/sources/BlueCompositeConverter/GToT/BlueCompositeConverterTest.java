package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link BlueCompositeConverter}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>All public methods inherited from the super‑classes.</li>
 *   <li>Normal behaviour of {@code convert(...)} – the blue ANSI escape code must
 *       wrap the child converter output and be terminated with the default colour code.</li>
 *   <li>Edge cases such as a missing child converter, empty child output and
 *       lifecycle handling.</li>
 *   <li>Option‑list handling inherited from {@link ch.qos.logback.core.pattern.DynamicConverter}.</li>
 * </ul>
 *
 * <p>The test suite uses only concrete classes that exist in the supplied
 * API – no mocking frameworks or external library classes are employed.
 */
public class BlueCompositeConverterTest {

    /** Simple concrete {@link Converter} used as a child in the tests. */
    private static class FixedStringConverter extends Converter<Object> {
        private final String value;

        FixedStringConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(Object event) {
            return value;
        }
    }

    /** Helper that creates a fresh, non‑started {@link BlueCompositeConverter}. */
    private BlueCompositeConverter<Object> newConverter() {
        return new BlueCompositeConverter<>();
    }

    /**
     * Verify that {@code convert(...)} wraps the child output with the blue
     * foreground ANSI code and terminates it with the default foreground code.
     */
    @Test
    public void testConvertWrapsWithBlue() {
        BlueCompositeConverter<Object> converter = newConverter();
        converter.setChildConverter(new FixedStringConverter("payload"));
        String result = converter.convert(new Object());

        String expected = ANSIConstants.BLUE_FG + "payload" + ANSIConstants.DEFAULT_FG;
        assertEquals("The converted string should be wrapped with blue ANSI codes", expected, result);
    }

    /**
     * When the child converter returns an empty string the result must still
     * contain the opening and closing colour codes.
     */
    @Test
    public void testConvertWithEmptyChildOutput() {
        BlueCompositeConverter<Object> converter = newConverter();
        converter.setChildConverter(new FixedStringConverter(""));
        String result = converter.convert(new Object());

        String expected = ANSIConstants.BLUE_FG + "" + ANSIConstants.DEFAULT_FG;
        assertEquals("Empty child output should still be surrounded by colour codes", expected, result);
    }

    /**
     * If no child converter is supplied the contract of {@link CompositeConverter}
     * is to return {@code null}. The test confirms that this behaviour is preserved
     * in the concrete subclass.
     */
    @Test
    public void testConvertWithoutChildReturnsNull() {
        BlueCompositeConverter<Object> converter = newConverter();
        // Do NOT set a child converter.
        assertNull("convert() should return null when no child converter is set", converter.convert(new Object()));
    }

    /**
     * The lifecycle methods inherited from {@link LifeCycle} must correctly
     * reflect the started state.
     */
    @Test
    public void testLifecycleStartStop() {
        BlueCompositeConverter<Object> converter = newConverter();

        assertFalse("Initially the converter must not be started", converter.isStarted());

        converter.start();
        assertTrue("After start() the converter must be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() the converter must not be started", converter.isStarted());
    }

    /**
     * Verify that option handling works – the first option should be returned
     * by {@link DynamicConverter#getFirstOption()} after the list has been set.
     */
    @Test
    public void testOptionListHandling() {
        BlueCompositeConverter<Object> converter = newConverter();

        List<String> options = new ArrayList<>();
        options.add("first");
        options.add("second");
        converter.setOptionList(options);

        assertEquals("getFirstOption() must return the first entry of the option list",
                "first", converter.getFirstOption());

        // The internal list must be the same instance (defensive copy is not required by contract)
        assertSame("The option list returned by getOptionList() should be the same object set via setOptionList",
                options, converter.getOptionList());
    }

    /**
     * Setting a {@code null} option list must not cause a {@code NullPointerException}
     * and {@code getFirstOption()} should return {@code null}.
     */
    @Test
    public void testOptionListNullHandling() {
        BlueCompositeConverter<Object> converter = newConverter();

        converter.setOptionList(null);
        assertNull("When option list is null, getFirstOption() must return null", converter.getFirstOption());
        assertNull("When option list is null, getOptionList() must return null", converter.getOptionList());
    }

    /**
     * The {@code setContext(...)} / {@code getContext()} pair must store and
     * retrieve the supplied {@link Context} instance.
     */
    @Test
    public void testContextAware() {
        BlueCompositeConverter<Object> converter = newConverter();
        Context dummyContext = new Context() {
            // Minimal anonymous implementation – all methods are no‑ops.
            @Override public String getName() { return "dummy"; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void setName(String name) {}
        };

        converter.setContext(dummyContext);
        assertSame("getContext() should return the same Context instance that was set", dummyContext, converter.getContext());
    }

    /**
     * The {@code toString()} implementation inherited from {@link CompositeConverter}
     * should never return {@code null}. The exact format is not part of the public API,
     * therefore we only assert non‑nullness.
     */
    @Test
    public void testToStringIsNonNull() {
        BlueCompositeConverter<Object> converter = newConverter();
        assertNotNull("toString() must never return null", converter.toString());
    }

    /**
     * Verify that {@code setChildConverter(...)} and {@code getChildConverter()}
     * correctly store and retrieve the child.
     */
    @Test
    public void testChildConverterGetterSetter() {
        BlueCompositeConverter<Object> converter = newConverter();
        FixedStringConverter child = new FixedStringConverter("x");
        converter.setChildConverter(child);
        assertSame("getChildConverter() must return the same instance set via setChildConverter()", child,
                converter.getChildConverter());
    }

    /**
     * Ensure that {@code setNext(...)} / {@code getNext()} chaining works
     * for the underlying {@link Converter} implementation.
     */
    @Test
    public void testNextConverterLinking() {
        BlueCompositeConverter<Object> converter = newConverter();
        FixedStringConverter next = new FixedStringConverter("next");
        converter.setNext(next);
        assertSame("getNext() must return the converter set via setNext()", next, converter.getNext());
    }

    /**
     * The {@code write(...)} method should delegate to {@code convert(...)} and
     * append the result to the supplied {@link StringBuilder}. This test checks
     * that the builder receives the correctly colour‑wrapped string.
     */
    @Test
    public void testWriteAppendsConvertedString() {
        BlueCompositeConverter<Object> converter = newConverter();
        converter.setChildConverter(new FixedStringConverter("write-test"));
        StringBuilder sb = new StringBuilder();

        converter.write(sb, new Object());

        String expected = ANSIConstants.BLUE_FG + "write-test" + ANSIConstants.DEFAULT_FG;
        assertEquals("write() must append the colour‑wrapped conversion result", expected, sb.toString());
    }

    /**
     * The {@code getFormattingInfo()} / {@code setFormattingInfo(...)} pair
     * must store the supplied {@link FormatInfo} instance.
     */
    @Test
    public void testFormattingInfoGetterSetter() {
        BlueCompositeConverter<Object> converter = newConverter();
        FormatInfo fmt = new FormatInfo(1, 2, true);
        converter.setFormattingInfo(fmt);
        assertSame("getFormattingInfo() must return the same FormatInfo set via setFormattingInfo()", fmt,
                converter.getFormattingInfo());
    }
}
