package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link MagentaCompositeConverter}.
 *
 * The tests focus on the only overridden method {@code getForegroundColorCode},
 * the protected {@code transform} implementation inherited from
 * {@link ForegroundCompositeConverterBase}, and the public {@code convert}
 * method inherited from {@link CompositeConverter}.
 *
 * Because the concrete implementation of {@code transform} and {@code convert}
 * is defined in the abstract super‑classes, the tests use a minimal concrete
 * {@link Converter} implementation as a child converter to observe the
 * interaction between the classes.
 *
 * All tests are written with JUnit 4 and avoid any external mocking frameworks.
 */
public class MagentaCompositeConverterTest {

    /**
     * A very small {@link Converter} implementation that simply returns the
     * supplied event (as a {@link String}) unchanged.
     */
    private static class EchoConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /**
     * Helper to invoke the protected {@code transform} method via reflection.
     *
     * @param converter the {@link MagentaCompositeConverter} instance
     * @param event the event to pass
     * @param in the input string that would normally be produced by the child converter
     * @return the result of the protected {@code transform} call
     */
    private static String invokeTransform(MagentaCompositeConverter<String> converter,
                                          String event,
                                          String in) throws Exception {
        Method m = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("transform", Object.class, String.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event, in);
    }

    /**
     * Verifies that the overridden method returns the exact constant defined in
     * {@link ANSIConstants#MAGENTA_FG}.
     */
    @Test
    public void testGetForegroundColorCode_ReturnsMagentaConstant() {
        MagentaCompositeConverter<String> converter = new MagentaCompositeConverter<>();
        String colorCode = converter.getForegroundColorCode("anyEvent");
        assertEquals("The foreground color code must match ANSIConstants.MAGENTA_FG",
                ANSIConstants.MAGENTA_FG, colorCode);
    }

    /**
     * Checks that {@code transform} decorates the supplied text with the magenta
     * ANSI code and the reset code (ANSIConstants.DEFAULT_FG).  The exact format
     * used by {@code ForegroundCompositeConverterBase} is:
     *
     * <pre>
     *   getForegroundColorCode(event) + in + ANSIConstants.DEFAULT_FG
     * </pre>
     *
     * The test uses reflection to call the protected method.
     */
    @Test
    public void testTransform_AddsColorCodes() throws Exception {
        MagentaCompositeConverter<String> converter = new MagentaCompositeConverter<>();

        String event = "dummyEvent";
        String input = "payload";

        String result = invokeTransform(converter, event, input);

        String expected = ANSIConstants.MAGENTA_FG + input + ANSIConstants.DEFAULT_FG;
        assertEquals("transform should wrap the input with magenta and reset codes", expected, result);
    }

    /**
     * Ensures that {@code transform} behaves correctly when the input string is
     * {@code null}.  According to the contract of {@code ForegroundCompositeConverterBase},
     * a {@code null} input should be treated as the literal string {@code "null"}.
     */
    @Test
    public void testTransform_NullInputHandledGracefully() throws Exception {
        MagentaCompositeConverter<String> converter = new MagentaCompositeConverter<>();

        String result = invokeTransform(converter, "event", null);

        String expected = ANSIConstants.MAGENTA_FG + "null" + ANSIConstants.DEFAULT_FG;
        assertEquals("null input should be converted to the literal \"null\" wrapped in color codes",
                expected, result);
    }

    /**
     * Verifies that {@code convert} delegates to the child converter, then applies
     * the colour wrapping.  The child converter used here simply echoes the event
     * string.
     */
    @Test
    public void testConvert_WithChildConverter_ReturnsColoredString() {
        MagentaCompositeConverter<String> converter = new MagentaCompositeConverter<>();
        EchoConverter child = new EchoConverter();

        converter.setChildConverter(child);

        String event = "testMessage";
        String result = converter.convert(event);

        String expected = ANSIConstants.MAGENTA_FG + event + ANSIConstants.DEFAULT_FG;
        assertEquals("convert should return the child output wrapped in magenta codes", expected, result);
    }

    /**
     * Checks the behaviour when the child converter returns {@code null}.  The
     * expected result is the colour codes surrounding the literal string
     * {@code "null"}.
     */
    @Test
    public void testConvert_ChildReturnsNull() {
        MagentaCompositeConverter<String> converter = new MagentaCompositeConverter<>();

        // Child converter that deliberately returns null
        Converter<String> nullReturningChild = new Converter<String>() {
            @Override
            public String convert(String event) {
                return null;
            }
        };

        converter.setChildConverter(nullReturningChild);

        String result = converter.convert("anyEvent");

        String expected = ANSIConstants.MAGENTA_FG + "null" + ANSIConstants.DEFAULT_FG;
        assertEquals("When child returns null, convert should wrap the literal \"null\"",
                expected, result);
    }

    /**
     * Validates that calling {@code convert} without having set a child converter
     * results in an {@link IllegalStateException}.  This mirrors the defensive
     * programming style used in the Logback source code for composite converters.
     */
    @Test(expected = IllegalStateException.class)
    public void testConvert_NoChildConverter_ThrowsException() {
        MagentaCompositeConverter<String> converter = new MagentaCompositeConverter<>();
        // Intentionally do NOT set a child converter
        converter.convert("event");
    }

    /**
     * Ensures that the converter can be started and stopped according to the
     * {@link LifeCycle} contract without throwing exceptions.
     */
    @Test
    public void testLifeCycle_StartStop() {
        MagentaCompositeConverter<String> converter = new MagentaCompositeConverter<>();
        // start should set the internal flag; stop should clear it.
        converter.start();
        assertTrue("Converter should report started after start()", converter.isStarted());

        converter.stop();
        assertFalse("Converter should report not started after stop()", converter.isStarted());
    }

    /**
     * Verifies that setting and retrieving a {@link Context} works via the
     * {@link ContextAware} interface.
     */
    @Test
    public void testContextAware_SetAndGetContext() {
        MagentaCompositeConverter<String> converter = new MagentaCompositeConverter<>();
        Context dummyContext = new Context() {
            // Minimal stub implementation – the concrete methods are not required for this test
        };
        converter.setContext(dummyContext);
        assertSame("The context returned must be the same instance that was set", dummyContext,
                converter.getContext());
    }

    /**
     * Checks that the {@code toString} implementation (inherited from
     * {@link CompositeConverter}) does not return {@code null} and contains the
     * class name, which is useful for debugging.
     */
    @Test
    public void testToString_NotNullAndContainsClassName() {
        MagentaCompositeConverter<String> converter = new MagentaCompositeConverter<>();
        String s = converter.toString();
        assertNotNull("toString should never return null", s);
        assertTrue("toString should contain the simple class name",
                s.contains(MagentaCompositeConverter.class.getSimpleName()));
    }
}
