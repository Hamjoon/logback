package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link MagentaCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct foreground colour code (MAGENTA_FG) is returned.</li>
 *   <li>Proper transformation of child converter output (colour code prefix
 *       and reset suffix).</li>
 *   <li>Behaviour when no child converter is supplied.</li>
 *   <li>Lifecycle handling (start / stop / isStarted).</li>
 *   <li>Option handling inherited from {@link DynamicConverter}.</li>
 *   <li>Basic {@link #toString()} contract.</li>
 * </ul>
 *
 * No mocking frameworks are used – all objects are real instances built from
 * the public API supplied in the prompt.
 */
public class MagentaCompositeConverterTest {

    /**
     * Minimal concrete {@link Converter} used as a child for the composite
     * converter. It simply returns the string representation of the incoming
     * event.
     */
    private static final class EchoConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return event == null ? "null-event" : event.toString();
        }
    }

    /**
     * Helper that creates a {@link MagentaCompositeConverter} with a
     * pre‑configured child converter.
     */
    private MagentaCompositeConverter<Object> createConverterWithChild() {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();
        EchoConverter child = new EchoConverter();
        converter.setChildConverter(child);
        return converter;
    }

    /**
     * Verify that {@code getForegroundColorCode} returns the exact constant
     * defined by {@link ANSIConstants#MAGENTA_FG}.
     */
    @Test
    public void testGetForegroundColorCode_ReturnsMagentaConstant() {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();
        // The method is protected; we reach it via the concrete subclass implementation.
        String code = converter.getForegroundColorCode(new Object());
        assertEquals("Foreground colour code must be MAGENTA_FG",
                ANSIConstants.MAGENTA_FG, code);
    }

    /**
     * The core behaviour: the output of the child converter must be wrapped
     * with the magenta foreground code and the default colour reset code.
     */
    @Test
    public void testConvert_WrapsChildOutputWithAnsiCodes() {
        MagentaCompositeConverter<Object> converter = createConverterWithChild();

        // The event that the child will echo back.
        String event = "test-message";

        // Expected composite result.
        String expected = ANSIConstants.MAGENTA_FG + event + ANSIConstants.DEFAULT_FG;

        String actual = converter.convert(event);
        assertEquals("Composite conversion should wrap child output with magenta and reset codes",
                expected, actual);
    }

    /**
     * When no child converter is set the base class is expected to return
     * {@code null} (the default behaviour of {@link CompositeConverter#convert}).
     * The test asserts that no exception is thrown and the result is null.
     */
    @Test
    public void testConvert_NoChildConverter_ReturnsNull() {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();
        // No child set deliberately.
        String result = converter.convert("any-event");
        assertNull("When child converter is absent, convert should return null", result);
    }

    /**
     * Verify lifecycle handling – the converter should correctly report its
     * started state after {@code start()} and {@code stop()}.
     */
    @Test
    public void testLifecycle_StartStop() {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();
        assertFalse("Initially the converter must not be started", converter.isStarted());

        converter.start();
        assertTrue("After start() the converter must be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() the converter must not be started", converter.isStarted());
    }

    /**
     * Ensure that option handling works without throwing exceptions.
     * The converter does not use the options, but the API must be functional.
     */
    @Test
    public void testOptionHandling_EmptyOptionList() {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();

        List<String> empty = Collections.emptyList();
        converter.setOptionList(empty);

        assertEquals("First option should be null when list is empty",
                null, converter.getFirstOption());
        assertSame("Option list reference should be the same as set",
                empty, converter.getOptionList());
    }

    /**
     * The {@code toString()} implementation of the base class should contain
     * the class name; this test guards against accidental changes that return
     * an empty string.
     */
    @Test
    public void testToString_NotEmpty() {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();
        String s = converter.toString();
        assertNotNull("toString() must not return null", s);
        assertFalse("toString() must contain class name", s.trim().isEmpty());
        assertThat("toString() should contain the simple class name",
                s, org.hamcrest.Matchers.containsString("MagentaCompositeConverter"));
    }

    /**
     * Verify that the converter can be attached to a {@link Context} without
     * side effects. This is a smoke test for the {@code ContextAware} contract.
     */
    @Test
    public void testContextAware_SetAndGetContext() {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();
        Context dummyContext = new Context() {
            // Minimal anonymous implementation – only the methods required by the interface.
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void setContext(Context context) {}
            @Override public Context getContext() { return this; }
        };

        converter.setContext(dummyContext);
        assertSame("getContext() must return the context that was set", dummyContext, converter.getContext());
    }
}
