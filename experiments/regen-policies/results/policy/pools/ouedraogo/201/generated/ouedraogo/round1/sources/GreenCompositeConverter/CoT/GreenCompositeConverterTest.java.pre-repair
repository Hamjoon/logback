package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import java.util.Collections;
import java.util.List;
import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class GreenCompositeConverterTest {

    /**
     * Helper converter that simply returns the supplied event string.
     */
    private static class EchoConverter extends ch.qos.logback.core.pattern.Converter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /**
     * ----------------------------------------------------------------------
     * 1. List of public methods inherited (and therefore visible) on
     *    GreenCompositeConverter.
     * ----------------------------------------------------------------------
     *
     * public String convert(E event)
     * public Converter<E> getChildConverter()
     * public void setChildConverter(Converter<E> child)
     * public String toString()
     *
     * // LifeCycle methods
     * public void start()
     * public void stop()
     * public boolean isStarted()
     *
     * // ContextAware methods
     * public void setContext(Context context)
     * public Context getContext()
     * public void addStatus(Status status)
     * public void addInfo(String msg)
     * public void addInfo(String msg, Throwable ex)
     * public void addWarn(String msg)
     * public void addWarn(String msg, Throwable ex)
     * public void addError(String msg)
     * public void addError(String msg, Throwable ex)
     *
     * // DynamicConverter option handling
     * public void setOptionList(List<String> optionList)
     * public String getFirstOption()
     *
     * ----------------------------------------------------------------------
     */

    /**
     * ----------------------------------------------------------------------
     * 2. Basic test for the protected method getForegroundColorCode().
     *    We use reflection because the method is protected.
     * ----------------------------------------------------------------------
     */
    @Test
    public void testGetForegroundColorCode_returnsGreenConstant() throws Exception {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();
        Method m = GreenCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        String result = (String) m.invoke(converter, "anyEvent");
        assertEquals("ANSI constant for green foreground should be returned",
                ANSIConstants.GREEN_FG, result);
    }

    /**
     * ----------------------------------------------------------------------
     * 3. Basic sanity test for the LifeCycle contract (start / stop / isStarted)
     * ----------------------------------------------------------------------
     */
    @Test
    public void testLifeCycle_startStop() {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();
        assertFalse("Initially not started", converter.isStarted());

        converter.start();
        assertTrue("After start() it should be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() it should not be started", converter.isStarted());
    }

    /**
     * ----------------------------------------------------------------------
     * 4. Test that convert(null) returns null (no child converter present)
     * ----------------------------------------------------------------------
     */
    @Test
    public void testConvert_withoutChild_returnsNull() {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();
        assertNull("convert(null) should return null when no child is set", converter.convert(null));
    }

    /**
     * ----------------------------------------------------------------------
     * 5. Test that convert(event) delegates to the child converter and wraps
     *    the result with the green ANSI code.  Because the exact reset code
     *    is not part of the public API, we only assert that the result
     *    contains the green code prefix and the original child output.
     * ----------------------------------------------------------------------
     */
    @Test
    public void testConvert_withChild_wrapsOutputInGreen() {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();

        // set a simple child that returns the event unchanged
        EchoConverter child = new EchoConverter();
        converter.setChildConverter(child);

        String event = "payload";
        String result = converter.convert(event);

        assertNotNull("Result must not be null when child is present", result);
        // The result should contain the green foreground code at the beginning
        assertThat("Result should start with green ANSI code",
                result, startsWith(ANSIConstants.GREEN_FG));
        // The original payload should be present somewhere in the result
        assertThat("Result should contain the original child output",
                result, containsString(event));
    }

    /**
     * ----------------------------------------------------------------------
     * 6. Edge case – child converter returns null.  The composite should still
     *    prepend the colour code and then concatenate the reset code (if any).
     *    We verify that the result is not null and starts with the colour code.
     * ----------------------------------------------------------------------
     */
    private static class NullReturningConverter extends ch.qos.logback.core.pattern.Converter<String> {
        @Override
        public String convert(String event) {
            return null;
        }
    }

    @Test
    public void testConvert_childReturnsNull() {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();
        converter.setChildConverter(new NullReturningConverter());

        String result = converter.convert("any");
        assertNotNull("Result should not be null even if child returns null", result);
        assertThat("Result must start with the green ANSI code", result, startsWith(ANSIConstants.GREEN_FG));
    }

    /**
     * ----------------------------------------------------------------------
     * 7. Test option handling – setOptionList with null and empty list.
     *    The implementation of ForegroundCompositeConverterBase does not
     *    use the options, but we verify that no exception is thrown and
     *    getFirstOption returns null.
     * ----------------------------------------------------------------------
     */
    @Test
    public void testOptionHandling_nullAndEmpty() {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();

        // null option list – should be tolerated
        converter.setOptionList(null);
        assertNull("First option should be null when option list is null", converter.getFirstOption());

        // empty option list – also should be tolerated
        converter.setOptionList(Collections.emptyList());
        assertNull("First option should be null when option list is empty", converter.getFirstOption());
    }

    /**
     * ----------------------------------------------------------------------
     * 8. Test ContextAware methods – setting and retrieving a mock Context.
     *    We use a real (empty) Context implementation because no mock
     *    framework is allowed for library classes.
     * ----------------------------------------------------------------------
     */
    @Test
    public void testContextAware_setAndGetContext() {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();
        ch.qos.logback.core.Context context = new ch.qos.logback.core.ContextBase();

        converter.setContext(context);
        assertSame("The retrieved context must be the same instance that was set",
                context, converter.getContext());
    }

    /**
     * ----------------------------------------------------------------------
     * 9. Test that toString() does not throw and returns a non‑empty string.
     * ----------------------------------------------------------------------
     */
    @Test
    public void testToString_isNonEmpty() {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();
        String s = converter.toString();
        assertNotNull("toString() must not return null", s);
        assertFalse("toString() should return a non‑empty description", s.trim().isEmpty());
    }

    /**
     * ----------------------------------------------------------------------
     * 10. Verify that addInfo / addWarn / addError methods accept null messages
     *     without throwing NullPointerException.  The underlying implementation
     *     logs the message; we only need to ensure no exception propagates.
     * ----------------------------------------------------------------------
     */
    @Test
    public void testLoggingMethods_acceptNullMessage() {
        GreenCompositeConverter<String> converter = new GreenCompositeConverter<>();

        // The methods are void; we simply call them to ensure they do not explode.
        converter.addInfo(null);
        converter.addInfo(null, new RuntimeException("test"));
        converter.addWarn(null);
        converter.addWarn(null, new IllegalStateException("test"));
        converter.addError(null);
        converter.addError(null, new IllegalArgumentException("test"));
    }
}
