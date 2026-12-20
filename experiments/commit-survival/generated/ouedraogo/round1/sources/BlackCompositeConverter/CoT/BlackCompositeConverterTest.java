package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.spi.Status;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Collections;

import static org.junit.Assert.*;

public class BlackCompositeConverterTest {

    /** The concrete converter under test. */
    private BlackCompositeConverter<Object> converter;

    /** Simple child converter that just returns a fixed string. */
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

    @Before
    public void setUp() {
        converter = new BlackCompositeConverter<>();
        // the base class implements LifeCycle – start it to avoid “not started” checks
        converter.start();
    }

    /**
     * Helper to invoke the protected {@code getForegroundColorCode} method via reflection.
     */
    private String invokeGetForegroundColorCode(Object event) throws Exception {
        Method m = BlackCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event);
    }

    /**
     * 1. Verify that the protected method returns the expected ANSI black foreground constant.
     */
    @Test
    public void testGetForegroundColorCodeReturnsBlackConstant() throws Exception {
        String code = invokeGetForegroundColorCode(new Object());
        assertEquals("Foreground color code should be the black ANSI constant",
                ANSIConstants.BLACK_FG, code);
    }

    /**
     * 2. Basic conversion – child converter returns a non‑null string.
     *    The result must contain the child output and be prefixed with the black color code.
     */
    @Test
    public void testConvertWrapsChildOutputWithBlackColor() {
        String childOutput = "hello world";
        converter.setChildConverter(new FixedStringConverter(childOutput));

        String result = converter.convert(new Object());

        assertNotNull("Result must not be null when child converter returns a value", result);
        assertTrue("Result should start with the black ANSI code",
                result.startsWith(ANSIConstants.BLACK_FG));
        assertTrue("Result should contain the child converter output",
                result.contains(childOutput));
    }

    /**
     * 3. Edge case – child converter returns {@code null}.
     *    The base implementation should not throw a NPE; it should still produce a string
     *    that at least contains the color code (the payload may be empty).
     */
    @Test
    public void testConvertWhenChildReturnsNull() {
        converter.setChildConverter(new FixedStringConverter(null));

        String result = converter.convert(new Object());

        assertNotNull("Result must not be null even if child returns null", result);
        assertTrue("Result should still start with the black ANSI code", result.startsWith(ANSIConstants.BLACK_FG));
        // No payload – only the color code (and possibly the reset code) is expected
    }

    /**
     * 4. Edge case – no child converter is set.
     *    According to the contract of {@link CompositeConverter}, {@code convert} should return {@code null}
     *    when there is no child to process.
     */
    @Test
    public void testConvertWithNoChildConverter() {
        converter.setChildConverter(null);
        String result = converter.convert(new Object());
        assertNull("Result should be null when no child converter is configured", result);
    }

    /**
     * 5. Edge case – passing a {@code null} event object.
     *    The colour code does not depend on the event, therefore conversion should still succeed
     *    (provided a child converter is present).
     */
    @Test
    public void testConvertWithNullEvent() {
        converter.setChildConverter(new FixedStringConverter("payload"));
        String result = converter.convert(null);
        assertNotNull("Result must not be null when event is null but child is present", result);
        assertTrue("Result should start with the black ANSI code", result.startsWith(ANSIConstants.BLACK_FG));
        assertTrue("Result should contain the child payload", result.contains("payload"));
    }

    /**
     * 6. Verify that option handling (inherited from {@link DynamicConverter}) does not interfere
     *    with colour conversion. Setting an empty option list should be safe.
     */
    @Test
    public void testOptionListDoesNotAffectConversion() {
        converter.setOptionList(Collections.emptyList());
        converter.setChildConverter(new FixedStringConverter("opt"));
        String result = converter.convert(new Object());
        assertNotNull(result);
        assertTrue(result.startsWith(ANSIConstants.BLACK_FG));
        assertTrue(result.contains("opt"));
    }

    /**
     * 7. Verify that {@code toString()} returns a non‑null, informative string.
     *    This is a simple sanity check for the inherited implementation.
     */
    @Test
    public void testToStringIsNonNull() {
        String s = converter.toString();
        assertNotNull("toString() must not return null", s);
        // The concrete class name should appear in the string representation
        assertTrue("toString() should contain class name", s.contains(BlackCompositeConverter.class.getSimpleName()));
    }

    /**
     * 8. Life‑cycle behaviour – after {@code stop()} the converter reports {@code !isStarted()}.
     */
    @Test
    public void testLifecycleStop() {
        converter.stop();
        assertFalse("Converter should report not started after stop()", converter.isStarted());
    }

    /**
     * 9. Context handling – setting and getting a {@link Context} should work without exception.
     */
    @Test
    public void testContextAware() {
        Context mockContext = new Context() {
            // minimal stub implementation; all methods are no‑ops
            @Override public String getName() { return "testContext"; }
            @Override public void setName(String name) {}
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public Context getContext() { return this; }
            @Override public void setContext(Context context) {}
        };
        converter.setContext(mockContext);
        assertSame("Returned context must be the one that was set", mockContext, converter.getContext());
    }
}
