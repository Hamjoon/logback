package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.Status;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class MagentaCompositeConverterTest {

    /**
     * Helper method to invoke the protected {@code getForegroundColorCode}
     * on a {@link MagentaCompositeConverter} instance via reflection.
     */
    private String invokeGetForegroundColorCode(MagentaCompositeConverter<Object> converter, Object event) throws Exception {
        Method m = ForegroundCompositeConverterBase.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event);
    }

    /**
     * Verify that the concrete implementation returns the magenta ANSI constant.
     */
    @Test
    public void testGetForegroundColorCodeReturnsMagentaConstant() throws Exception {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();
        // The event object is irrelevant for the current implementation.
        String code = invokeGetForegroundColorCode(converter, new Object());
        assertEquals("Foreground colour code must be the magenta constant",
                ANSIConstants.MAGENTA_FG, code);
    }

    /**
     * The {@link ForegroundCompositeConverterBase#transform(Object,String)} method
     * should wrap the supplied text with the colour code returned by
     * {@code getForegroundColorCode} and the reset code.  We verify this
     * behaviour indirectly by calling the protected {@code transform} method
     * via reflection.
     */
    @Test
    public void testTransformWrapsWithColourAndReset() throws Exception {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();
        // Use reflection to make the protected method accessible.
        Method transformMethod = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String original = "sample text";
        String result = (String) transformMethod.invoke(converter, new Object(), original);

        // Expected pattern: <MAGENTA_CODE><original><DEFAULT_FG>
        String expectedPrefix = ANSIConstants.MAGENTA_FG;
        String expectedSuffix = ANSIConstants.DEFAULT_FG;

        assertTrue("Result should start with the magenta colour code", result.startsWith(expectedPrefix));
        assertTrue("Result should end with the default colour reset code", result.endsWith(expectedSuffix));
        assertTrue("Result should contain the original text in the middle", result.contains(original));
    }

    /**
     * Verify that the lifecycle methods work as declared in {@link DynamicConverter}.
     */
    @Test
    public void testLifecycleStartStop() {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();

        // Initially not started
        assertFalse("Converter should not be started before start()", converter.isStarted());

        // Start and verify
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Stop and verify
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    /**
     * Test that option handling (inherited from {@link DynamicConverter}) works.
     */
    @Test
    public void testOptionListHandling() {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();
        List<String> options = Arrays.asList("opt1", "opt2");
        converter.setOptionList(options);

        // The first option should be returned correctly.
        assertEquals("First option should be 'opt1'", "opt1", converter.getFirstOption());

        // The internal list should be the same as what we set.
        assertSame("Option list reference should be the same", options, converter.getOptionList());
    }

    /**
     * The {@code toString} implementation (inherited from {@link CompositeConverter})
     * should contain the simple class name, which helps debugging.
     */
    @Test
    public void testToStringContainsClassName() {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();
        String s = converter.toString();
        assertNotNull("toString should never return null", s);
        assertTrue("toString should contain the class name",
                s.contains(MagentaCompositeConverter.class.getSimpleName()));
    }

    /**
     * Verify that the converter can hold and return a {@link Context} object.
     */
    @Test
    public void testContextAware() {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();
        Context mockContext = new Context() {
            // Minimal stub implementation for the purpose of the test.
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public String getName() { return "testContext"; }
            @Override public void setName(String name) {}
        };
        converter.setContext(mockContext);
        assertSame("Context set should be returned by getContext()", mockContext, converter.getContext());
    }

    /**
     * Verify that the formatting info can be set and retrieved without error.
     */
    @Test
    public void testFormattingInfoPropagation() {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();
        FormatInfo fmtInfo = new FormatInfo(0, 10, false);
        converter.setFormattingInfo(fmtInfo);
        assertSame("FormattingInfo should be the same instance that was set",
                fmtInfo, converter.getFormattingInfo());
    }
}
