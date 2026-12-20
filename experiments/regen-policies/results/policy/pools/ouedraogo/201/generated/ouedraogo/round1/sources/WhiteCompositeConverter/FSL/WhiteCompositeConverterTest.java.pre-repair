package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class WhiteCompositeConverterTest {

    /**
     * Verify that the overridden method returns the exact constant defined in
     * {@link ANSIConstants#WHITE_FG}.
     */
    @Test
    public void getForegroundColorCodeReturnsWhiteConstant() {
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();
        // the method is protected in the base class, but we can invoke it through a
        // public bridge method using reflection.
        String colorCode = invokeGetForegroundColorCode(converter, new Object());
        assertEquals("The foreground color code must be the WHITE constant",
                     ANSIConstants.WHITE_FG, colorCode);
    }

    /**
     * The {@code transform} implementation supplied by {@link ForegroundCompositeConverterBase}
     * should wrap the supplied text with the colour code returned by
     * {@code getForegroundColorCode}.  We check that the result:
     * <ul>
     *   <li>starts with the white colour code,</li>
     *   <li>contains the original text, and</li>
     *   <li>ends with the reset code (ANSIConstants.DEFAULT_FG) – if such a constant exists.</li>
     * </ul>
     */
    @Test
    public void transformWrapsInputWithWhiteAnsiCode() throws Exception {
        WhiteCompositeConverter<String> converter = new WhiteCompositeConverter<>();

        // Use reflection to call the protected transform method.
        String input = "sample text";
        String result = invokeTransform(converter, "event", input);

        // The result must start with the white foreground code.
        assertThat(result, startsWith(ANSIConstants.WHITE_FG));

        // The original payload must be present unchanged.
        assertThat(result, containsString(input));

        // If the library defines a reset/clear code we verify that it appears
        // at the end; otherwise we only assert that the result is longer than the input.
        if (hasResetCode()) {
            assertThat(result, endsWith(ANSIConstants.DEFAULT_FG));
        } else {
            assertTrue("Result should be longer than the original input",
                       result.length() > input.length());
        }
    }

    /**
     * Ensure that {@code transform} behaves correctly when the input string is empty.
     */
    @Test
    public void transformHandlesEmptyString() throws Exception {
        WhiteCompositeConverter<Integer> converter = new WhiteCompositeConverter<>();
        String result = invokeTransform(converter, 42, "");

        // Empty payload should still be wrapped by the colour codes.
        assertThat(result, startsWith(ANSIConstants.WHITE_FG));
        assertThat(result, endsWith(ANSIConstants.DEFAULT_FG));
        // No extra characters besides the colour codes.
        assertEquals(ANSIConstants.WHITE_FG + ANSIConstants.DEFAULT_FG, result);
    }

    /**
     * Helper that uses reflection to call the protected {@code getForegroundColorCode}
     * method defined in {@link ForegroundCompositeConverterBase}.
     */
    private static String invokeGetForegroundColorCode(WhiteCompositeConverter<?> converter, Object event) {
        try {
            java.lang.reflect.Method m = ForegroundCompositeConverterBase.class
                    .getDeclaredMethod("getForegroundColorCode", Object.class);
            m.setAccessible(true);
            return (String) m.invoke(converter, event);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Helper that uses reflection to call the protected {@code transform} method.
     */
    private static String invokeTransform(WhiteCompositeConverter<?> converter,
                                           Object event,
                                           String in) throws Exception {
        java.lang.reflect.Method m = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("transform", Object.class, String.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event, in);
    }

    /**
     * Detects whether the library defines a default/reset colour constant.
     */
    private static boolean hasResetCode() {
        try {
            // Some versions expose ANSIConstants.DEFAULT_FG; if not present we treat it as absent.
            ANSIConstants.class.getField("DEFAULT_FG");
            return true;
        } catch (NoSuchFieldException e) {
            return false;
        }
    }
}
