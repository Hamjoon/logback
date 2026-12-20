package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.*;

public class BoldGreenCompositeConverterTest {

    /*** -----------------------------------------------------------------------
     *  Helper concrete Converter used in the tests.
     *  It simply returns a predefined string when {@code convert(..)} is called.
     * ----------------------------------------------------------------------- */
    private static class SimpleStringConverter extends Converter<String> {
        private final String toReturn;

        SimpleStringConverter(String toReturn) {
            this.toReturn = toReturn;
        }

        @Override
        public String convert(String event) {
            return toReturn;
        }
    }

    private BoldGreenCompositeConverter<String> converter;

    @Before
    public void setUp() {
        converter = new BoldGreenCompositeConverter<>();
        // The base classes implement LifeCycle – start the converter so that it is
        // considered “started” before we invoke {@code convert(...)}.
        converter.start();
    }

    /**
     * List of all public methods (inherited as well) of {@code BoldGreenCompositeConverter}
     * – this comment documents the contract we are testing.
     *
     * <pre>
     * public String convert(E event)
     * public Converter<E> getChildConverter()
     * public void setChildConverter(Converter<E> child)
     * public String toString()
     * public void start()
     * public void stop()
     * public boolean isStarted()
     * public void setOptionList(List<String> optionList)
     * public String getFirstOption()
     * public void setContext(Context context)
     * public Context getContext()
     * public void addStatus(Status status)
     * public void addInfo(String msg)
     * public void addInfo(String msg, Throwable ex)
     * public void addWarn(String msg)
     * public void addWarn(String msg, Throwable ex)
     * public void addError(String msg)
     * public void addError(String msg, Throwable ex)
     * public FormatInfo getFormattingInfo()
     * public void setFormattingInfo(FormatInfo formattingInfo)
     * public void write(StringBuilder buf, E event)
     * public void setNext(Converter<E> next)
     * public Converter<E> getNext()
     * </pre>
     *
     * The only method introduced (or overridden) by this class is:
     *
     * <pre>
     * protected String getForegroundColorCode(E event)
     * </pre>
     *
     * The tests below focus on the observable public behaviour that depends on
     * that overridden method.
     */

    /**
     * Basic functionality test – {@code getForegroundColorCode(..)} must always
     * return the ANSI codes for bold + green regardless of the supplied event
     * (including {@code null}).
     */
    @Test
    public void testGetForegroundColorCode_returnsBoldGreen() {
        // Using a non‑null event
        String result = converter.getForegroundColorCode("anyEvent");
        assertEquals(ANSIConstants.BOLD + ANSIConstants.GREEN_FG, result);

        // Using a null event – the implementation does not touch the argument
        result = converter.getForegroundColorCode(null);
        assertEquals(ANSIConstants.BOLD + ANSIConstants.GREEN_FG, result);
    }

    /**
     * Typical use case – a child converter that returns a simple string.
     * The {@code convert(..)} method of {@code BoldGreenCompositeConverter}
     * should prepend the colour code, delegate to the child, and return the
     * combined result.
     */
    @Test
    public void testConvert_wrapsChildOutput() {
        String childOutput = "hello world";
        converter.setChildConverter(new SimpleStringConverter(childOutput));

        String converted = converter.convert("event");
        assertNotNull("convert(..) must not return null when child is present", converted);
        assertTrue("Result must start with the colour code", converted.startsWith(ANSIConstants.BOLD + ANSIConstants.GREEN_FG));
        assertTrue("Result must contain the child output", converted.contains(childOutput));
    }

    /**
     * Edge case – the child converter returns {@code null}.
     * The contract of {@code CompositeConverter} is that a {@code null}
     * child result propagates as {@code null} from {@code convert(..)}.
     */
    @Test
    public void testConvert_childReturnsNull() {
        converter.setChildConverter(new SimpleStringConverter(null));

        String converted = converter.convert("event");
        assertNull("When child returns null, convert(..) should return null", converted);
    }

    /**
     * Edge case – no child converter has been set.
     * The implementation should handle this gracefully without throwing
     * a {@code NullPointerException}.  The most common behaviour in the
     * Logback code‑base is to return {@code null}.
     */
    @Test
    public void testConvert_nullChild() {
        converter.setChildConverter(null); // explicitly clear any child

        String converted = converter.convert("event");
        assertNull("When child is null, convert(..) should return null", converted);
    }

    /**
     * Edge case – {@code null} is supplied as the event object.
     * The colour code does not depend on the event, therefore the result
     * should be identical to the non‑null case (apart from the delegated
     * child output).
     */
    @Test
    public void testConvert_nullEvent() {
        String childOutput = "payload";
        converter.setChildConverter(new SimpleStringConverter(childOutput));

        String converted = converter.convert(null);
        assertNotNull(converted);
        assertTrue(converted.startsWith(ANSIConstants.BOLD + ANSIConstants.GREEN_FG));
        assertTrue(converted.contains(childOutput));
    }

    /**
     * Verify that the LifeCycle methods work without throwing.
     */
    @Test
    public void testLifecycleMethods() {
        // The converter was started in @Before; stop it and start again.
        converter.stop();
        assertFalse("After stop() the converter must report not started", converter.isStarted());

        converter.start();
        assertTrue("After start() the converter must report started", converter.isStarted());
    }

    /**
     * Verify that option handling does not interfere with colour code generation.
     */
    @Test
    public void testOptionListHandling() {
        // Setting an empty option list – the colour code is still the same.
        converter.setOptionList(Collections.emptyList());
        assertNull("getFirstOption() should be null when no options are present", converter.getFirstOption());

        // Still, getForegroundColorCode must be unaffected.
        assertEquals(ANSIConstants.BOLD + ANSIConstants.GREEN_FG, converter.getForegroundColorCode("event"));
    }

    /**
     * Verify that {@code toString()} returns a non‑null, informative value.
     */
    @Test
    public void testToStringNotNull() {
        String s = converter.toString();
        assertNotNull("toString() must never return null", s);
        // The default implementation includes the class name; we check for that.
        assertTrue("toString() should contain the class name", s.contains(BoldGreenCompositeConverter.class.getSimpleName()));
    }
}
