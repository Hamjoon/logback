package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Collections;

/**
 * Comprehensive JUnit‑4 test suite for {@link RedCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API inherited from {@link CompositeConverter} and {@link DynamicConverter}</li>
 *   <li>The protected {@code getForegroundColorCode} implementation</li>
 *   <li>Correct colour‑wrapping behaviour of {@code convert(..)}</li>
 *   <li>Edge‑cases such as a missing child converter or a {@code null} event</li>
 *   <li>Lifecycle handling (start / stop)</li>
 * </ul>
 */
public class RedCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that returns a pre‑defined string.
     */
    private static class StubConverter extends Converter<String> {
        private final String result;

        StubConverter(String result) {
            this.result = result;
        }

        @Override
        public String convert(String event) {
            return result;
        }
    }

    /**
     * Helper to invoke the protected {@code getForegroundColorCode} method via reflection.
     */
    private String invokeGetForegroundColorCode(RedCompositeConverter<String> converter, String event) throws Exception {
        Method m = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event);
    }

    /** --------------------------------------------------------------------
     *  1.  Verify that the overridden colour‑code method returns the expected
     *      ANSI constant.
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetForegroundColorCode_returnsRedConstant() throws Exception {
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();
        String code = invokeGetForegroundColorCode(converter, "anyEvent");
        assertEquals("The colour code should be the RED constant from ANSIConstants",
                ANSIConstants.RED_FG, code);
    }

    /** --------------------------------------------------------------------
     *  2.  Normal usage – a child converter returns a non‑empty string.
     *      The result of {@code convert(..)} must be wrapped with the red
     *      foreground code and (as per Logback's implementation) terminated
     *      with the reset code.
     *  ----------------------------------------------------------------- */
    @Test
    public void testConvert_wrapsChildOutputWithRed() {
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();

        // child that simply echoes the event string
        converter.setChildConverter(new StubConverter("payload"));

        String out = converter.convert("ignoredEvent");

        // Expected format: RED_FG + "payload" + DEFAULT_FG (reset)
        assertNotNull("convert must not return null when child is present", out);
        assertTrue("Result must start with the red ANSI code",
                out.startsWith(ANSIConstants.RED_FG));
        assertTrue("Result must contain the original payload",
                out.contains("payload"));
        // Most Logback colour converters append the default colour code at the end.
        assertTrue("Result must end with the default foreground code",
                out.endsWith(ANSIConstants.DEFAULT_FG));
    }

    /** --------------------------------------------------------------------
     *  3.  Edge case – child converter is not set.
     *      According to the base implementation, {@code convert} should
     *      return {@code null} when there is no child.
     *  ----------------------------------------------------------------- */
    @Test
    public void testConvert_withoutChild_returnsNull() {
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();
        // deliberately do NOT set a child converter
        String out = converter.convert("anyEvent");
        assertNull("When no child converter is configured, convert should return null", out);
    }

    /** --------------------------------------------------------------------
     *  4.  Edge case – child converter returns {@code null}.
     *      The colour wrapper should gracefully handle a {@code null}
     *      payload and still return {@code null} (no colour codes added).
     *  ----------------------------------------------------------------- */
    @Test
    public void testConvert_childReturnsNull_returnsNull() {
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();
        converter.setChildConverter(new StubConverter(null));

        String out = converter.convert("event");
        assertNull("If the child converter returns null, the resulting conversion must be null", out);
    }

    /** --------------------------------------------------------------------
     *  5.  Edge case – the event object itself is {@code null}.
     *      The child converter may ignore the event; we only assert that the
     *      colour handling does not throw an exception.
     *  ----------------------------------------------------------------- */
    @Test
    public void testConvert_nullEvent_doesNotThrow() {
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();
        converter.setChildConverter(new StubConverter("fixed"));

        // No exception should be thrown even if the event is null
        String out = converter.convert(null);
        assertNotNull("Result should still be colour‑wrapped even when event is null", out);
        assertTrue(out.startsWith(ANSIConstants.RED_FG));
        assertTrue(out.endsWith(ANSIConstants.DEFAULT_FG));
    }

    /** --------------------------------------------------------------------
     *  6.  Lifecycle – start / stop behaviour inherited from {@link DynamicConverter}.
     *      The default implementation toggles an internal flag; we verify it.
     *  ----------------------------------------------------------------- */
    @Test
    public void testLifecycle_startStop() {
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();

        assertFalse("Initially the converter must not be started", converter.isStarted());

        converter.start();
        assertTrue("After start() the converter must be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() the converter must not be started", converter.isStarted());
    }

    /** --------------------------------------------------------------------
     *  7.  Option handling – ensure that the option list can be set and retrieved
     *      without affecting colour logic (the red converter does not use options).
     *  ----------------------------------------------------------------- */
    @Test
    public void testOptionHandling() {
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();
        converter.setOptionList(Collections.singletonList("unusedOption"));
        assertEquals("The first option should be the one we set",
                "unusedOption", converter.getFirstOption());
        assertEquals("Option list size should be 1", 1, converter.getOptionList().size());
    }

    /** --------------------------------------------------------------------
     *  8.  Context handling – verify that a {@link Context} can be attached
     *      without throwing.
     *  ----------------------------------------------------------------- */
    @Test
    public void testContextAware() {
        RedCompositeConverter<String> converter = new RedCompositeConverter<>();
        Context mockContext = new Context() {
            // Minimal stub implementation – all methods are no‑ops
            public String getName() { return "testContext"; }
            public void setName(String name) {}
            public void start() {}
            public void stop() {}
            public boolean isStarted() { return true; }
            public void addStatus(Status status) {}
            public void addInfo(String msg) {}
            public void addInfo(String msg, Throwable ex) {}
            public void addWarn(String msg) {}
            public void addWarn(String msg, Throwable ex) {}
            public void addError(String msg) {}
            public void addError(String msg, Throwable ex) {}
        };
        converter.setContext(mockContext);
        assertSame("The context we set should be returned by getContext()", mockContext, converter.getContext());
    }
}
