package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class BoldGreenCompositeConverterTest {

    /**
     * Simple {@link Converter} implementation that just returns the received event.
     */
    private static class EchoConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /**
     * Verify that the protected {@code getForegroundColorCode} method returns the
     * expected ANSI escape sequence (bold + green foreground).
     */
    @Test
    public void testGetForegroundColorCode_returnsBoldGreen() throws Exception {
        BoldGreenCompositeConverter<String> converter = new BoldGreenCompositeConverter<>();

        // The method is protected – use reflection to invoke it.
        Method method = BoldGreenCompositeConverter.class.getDeclaredMethod(
                "getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String code = (String) method.invoke(converter, (Object) null);

        assertEquals(ANSIConstants.BOLD + ANSIConstants.GREEN_FG, code);
    }

    /**
     * The main contract of {@code BoldGreenCompositeConverter} is to wrap the
     * child converter output with the bold‑green ANSI codes and a reset code.
     */
    @Test
    public void testConvert_wrapsChildOutputWithColorCodes() {
        BoldGreenCompositeConverter<String> converter = new BoldGreenCompositeConverter<>();
        converter.setChildConverter(new EchoConverter());

        String result = converter.convert("hello");
        String expected = ANSIConstants.BOLD + ANSIConstants.GREEN_FG + "hello" + ANSIConstants.DEFAULT;
        assertEquals(expected, result);
    }

    /**
     * Empty strings must still be wrapped correctly.
     */
    @Test
    public void testConvert_withEmptyString() {
        BoldGreenCompositeConverter<String> converter = new BoldGreenCompositeConverter<>();
        converter.setChildConverter(new EchoConverter());

        String result = converter.convert("");
        String expected = ANSIConstants.BOLD + ANSIConstants.GREEN_FG + "" + ANSIConstants.DEFAULT;
        assertEquals(expected, result);
    }

    /**
     * If the child converter returns {@code null}, the implementation should
     * treat it as an empty string (the colour codes are still applied).
     */
    @Test
    public void testConvert_childReturnsNull() {
        BoldGreenCompositeConverter<String> converter = new BoldGreenCompositeConverter<>();
        Converter<String> nullReturning = new Converter<String>() {
            @Override
            public String convert(String event) {
                return null;
            }
        };
        converter.setChildConverter(nullReturning);

        String result = converter.convert("any");
        String expected = ANSIConstants.BOLD + ANSIConstants.GREEN_FG + ANSIConstants.DEFAULT;
        assertEquals(expected, result);
    }

    /**
     * Calling {@code convert} without a child converter should result in a
     * {@link NullPointerException} (the base class dereferences the child).
     */
    @Test(expected = NullPointerException.class)
    public void testConvert_withoutChildConverter_throwsNPE() {
        BoldGreenCompositeConverter<String> converter = new BoldGreenCompositeConverter<>();
        // No child converter is set – the call must fail.
        converter.convert("test");
    }

    /**
     * Verify the LifeCycle contract (start/stop/isStarted) inherited from
     * {@link ch.qos.logback.core.spi.LifeCycle}.
     */
    @Test
    public void testLifecycle_startStop_isStarted() {
        BoldGreenCompositeConverter<String> converter = new BoldGreenCompositeConverter<>();

        assertFalse(converter.isStarted());
        converter.start();
        assertTrue(converter.isStarted());
        converter.stop();
        assertFalse(converter.isStarted());
    }

    /**
     * Directly test the protected {@code transform} method with both arguments
     * being {@code null}. The expected result is the colour codes followed by
     * the reset code (null input is treated as an empty string).
     */
    @Test
    public void testTransformWithNullEventAndNullInput() throws Exception {
        BoldGreenCompositeConverter<String> converter = new BoldGreenCompositeConverter<>();

        // {@code transform} is defined in the abstract base class.
        Method method = BoldGreenCompositeConverter.class.getSuperclass()
                .getDeclaredMethod("transform", Object.class, String.class);
        method.setAccessible(true);
        String result = (String) method.invoke(converter, null, null);

        String expected = ANSIConstants.BOLD + ANSIConstants.GREEN_FG + ANSIConstants.DEFAULT;
        assertEquals(expected, result);
    }
}
