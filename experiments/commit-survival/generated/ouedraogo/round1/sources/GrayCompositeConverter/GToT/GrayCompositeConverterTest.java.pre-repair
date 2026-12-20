package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static ch.qos.logback.core.pattern.color.ANSIConstants.*;
import static org.junit.Assert.*;

public class GrayCompositeConverterTest {

    /**
     * A very small concrete {@link Converter} that simply returns the supplied
     * event (a {@link String}) unchanged.  This lets us focus on the behaviour
     * of {@link GrayCompositeConverter} without having to rely on any other
     * Logback infrastructure.
     */
    private static class EchoConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /**
     * Sub‑class of {@link GrayCompositeConverter} that exposes the protected
     * {@code getForegroundColorCode} method for direct testing.
     */
    private static class TestableGrayCompositeConverter extends GrayCompositeConverter<String> {
        public String exposeGetForegroundColorCode(String event) {
            return getForegroundColorCode(event);
        }
    }

    private TestableGrayCompositeConverter<String> grayConverter;
    private EchoConverter child;

    @Before
    public void setUp() {
        grayConverter = new TestableGrayCompositeConverter<>();
        child = new EchoConverter();
        grayConverter.setChildConverter(child);
    }

    /**
     * Verify that the colour code returned by the overridden method is exactly
     * the bold‑black sequence defined by {@link ANSIConstants}.
     */
    @Test
    public void testGetForegroundColorCode_returnsBoldBlack() {
        String code = grayConverter.exposeGetForegroundColorCode("anyEvent");
        assertEquals(BOLD + BLACK_FG, code);
    }

    /**
     * The main contract of a {@link GrayCompositeConverter} is to wrap the
     * child converter's output with the gray ANSI escape sequence and a reset
     * at the end.
     */
    @Test
    public void testConvert_wrapsChildOutputWithGrayAnsiCodes() {
        String msg = "hello world";
        String result = grayConverter.convert(msg);
        String expected = BOLD + BLACK_FG + msg + RESET;
        assertEquals(expected, result);
    }

    /**
     * Edge case – no child converter has been set.  The base {@code CompositeConverter}
     * implementation returns {@code null} for the child output; the foreground
     * converter should still emit a reset so that the result is not {@code null}
     * and does not contain the original message.
     */
    @Test
    public void testConvert_withNullChild_returnsOnlyColorCodesAndReset() {
        grayConverter.setChildConverter(null);
        String result = grayConverter.convert("ignored");
        String expected = BOLD + BLACK_FG + RESET;
        assertEquals(expected, result);
    }

    /**
     * Edge case – the event supplied to {@code convert} is {@code null}.
     * The child converter receives the {@code null} and returns {@code null},
     * therefore the composite should still return just the colour codes and
     * a reset.
     */
    @Test
    public void testConvert_withNullEvent() {
        String result = grayConverter.convert(null);
        String expected = BOLD + BLACK_FG + RESET;
        assertEquals(expected, result);
    }

    /**
     * Verify the LifeCycle contract: {@code start()} puts the component into
     * the started state and {@code stop()} clears it.
     */
    @Test
    public void testLifecycle_isStartedAfterStart_andStops() {
        assertFalse(grayConverter.isStarted());
        grayConverter.start();
        assertTrue(grayConverter.isStarted());
        grayConverter.stop();
        assertFalse(grayConverter.isStarted());
    }

    /**
     * The option list handling is defined in {@link DynamicConverter}.  The
     * first option should be returned by {@code getFirstOption()}.
     */
    @Test
    public void testOptionList_handling() {
        List<String> options = Collections.singletonList("firstOption");
        grayConverter.setOptionList(options);
        assertEquals("firstOption", grayConverter.getFirstOption());
    }

    /**
     * The {@code toString()} implementation of the super‑class should contain
     * the simple class name; this is a lightweight sanity check.
     */
    @Test
    public void testToString_containsClassName() {
        String s = grayConverter.toString();
        assertNotNull(s);
        assertTrue(s.contains(GrayCompositeConverter.class.getSimpleName()));
    }
}
