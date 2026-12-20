package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class BoldCyanCompositeConverterTest {

    /** Simple concrete Converter that returns a fixed string. */
    private static class FixedStringConverter extends Converter<Object> {
        private final String payload;

        FixedStringConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(Object event) {
            return payload;
        }
    }

    private BoldCyanCompositeConverter<Object> converter;
    private FixedStringConverter child;

    @Before
    public void setUp() {
        converter = new BoldCyanCompositeConverter<>();
        child = new FixedStringConverter("hello");
        converter.setChildConverter(child);
        // start the converter so that lifecycle methods are exercised
        converter.start();
    }

    /**
     * Verify that the protected method {@code getForegroundColorCode}
     * returns the expected ANSI escape sequence (BOLD + CYAN).
     */
    @Test
    public void testGetForegroundColorCode() throws Exception {
        Method method = BoldCyanCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String result = (String) method.invoke(converter, new Object());
        assertEquals(ANSIConstants.BOLD + ANSIConstants.CYAN_FG, result);
    }

    /**
     * The {@code convert} method must prepend the colour code returned by
     * {@code getForegroundColorCode} to the output of the child converter.
     * This test checks that the colour code is present and that the child
     * payload appears unchanged.
     */
    @Test
    public void testConvertWrapsChildOutput() {
        String result = converter.convert(new Object());
        assertNotNull(result);
        // colour code should be at the very beginning
        assertTrue("Result should start with the colour code",
                result.startsWith(ANSIConstants.BOLD + ANSIConstants.CYAN_FG));
        // payload should be present
        assertTrue("Result should contain the child payload",
                result.contains("hello"));
    }

    /** Ensure that {@code setChildConverter} and {@code getChildConverter} work as a pair. */
    @Test
    public void testSetAndGetChildConverter() {
        FixedStringConverter another = new FixedStringConverter("world");
        converter.setChildConverter(another);
        assertSame("Getter should return the converter that was set", another, converter.getChildConverter());
    }

    /** Verify lifecycle behaviour: {@code isStarted} reflects {@code start}/{@code stop}. */
    @Test
    public void testLifecycleStartStop() {
        assertTrue("Converter should be started after start()", converter.isStarted());
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    /** Test handling of an empty option list – {@code getFirstOption} should return {@code null}. */
    @Test
    public void testOptionListEmpty() {
        converter.setOptionList(Collections.emptyList());
        assertNull("First option should be null when option list is empty", converter.getFirstOption());
    }

    /** Test handling of a non‑empty option list – {@code getFirstOption} returns the first element. */
    @Test
    public void testOptionListNonEmpty() {
        List<String> opts = Collections.singletonList("firstOption");
        converter.setOptionList(opts);
        assertEquals("firstOption", converter.getFirstOption());
    }

    /** Verify that calling {@code convert} without a child converter does not throw
     *  and returns {@code null} (the contract of {@code CompositeConverter}). */
    @Test
    public void testConvertWithoutChild() {
        BoldCyanCompositeConverter<Object> noChild = new BoldCyanCompositeConverter<>();
        noChild.start();
        assertNull("convert should return null when no child is set", noChild.convert(new Object()));
    }

    /** Ensure that {@code setContext} and {@code getContext} behave as a simple getter/setter pair. */
    @Test
    public void testContextAware() {
        Context dummyContext = new Context() {
            // Minimal stub; all methods are no‑ops
            @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public String getName() { return "dummy"; }
            @Override public void setName(String name) {}
            @Override public ch.qos.logback.core.spi.LifeCycle getLifeCycle() { return null; }
        };
        converter.setContext(dummyContext);
        assertSame(dummyContext, converter.getContext());
    }

    /** The {@code toString} implementation should never return {@code null}. */
    @Test
    public void testToStringNotNull() {
        assertNotNull("toString must not return null", converter.toString());
    }

    /** Verify that {@code setFormattingInfo} and {@code getFormattingInfo} work
     *  as a pair (the default {@code FormatInfo} is non‑null). */
    @Test
    public void testFormattingInfo() {
        FormatInfo fmt = new FormatInfo(0, 10, true);
        converter.setFormattingInfo(fmt);
        assertSame(fmt, converter.getFormattingInfo());
    }
}
