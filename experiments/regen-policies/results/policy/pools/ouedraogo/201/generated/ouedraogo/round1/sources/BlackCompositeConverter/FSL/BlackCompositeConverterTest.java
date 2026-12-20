package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BlackCompositeConverter;
import ch.qos.logback.core.pattern.color.ForegroundCompositeConverterBase;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for {@link BlackCompositeConverter}.
 *
 * <p>
 * The class under test is a very small concrete subclass that only supplies
 * the ANSI colour code for black foreground.  The heavy lifting (wrapping the
 * text with the colour code) lives in {@link ForegroundCompositeConverterBase},
 * which in turn inherits from {@link CompositeConverter}.  Because the library
 * does not expose a public concrete {@link Converter} implementation that we can
 * instantiate, the tests focus on the behaviour that is directly observable via
 * the protected API of the super‑classes using reflection.
 * </p>
 *
 * <p>
 * The tests verify:
 * <ul>
 *   <li>that {@code getForegroundColorCode} returns the expected constant</li>
 *   <li>that {@code transform} (inherited from
 *       {@link ForegroundCompositeConverterBase}) correctly decorates the input
 *       string with the black foreground ANSI escape code and the reset code</li>
 *   <li>that {@code convert} delegates to the child converter and then applies
 *       the colour wrapping.  For this we use a simple {@link Converter}
 *       implementation that is provided by the library itself – the
 *       {@code ch.qos.logback.core.pattern.IdentityConverter} class – which
 *       simply returns the supplied string unchanged.</li>
 * </ul>
 * </p>
 *
 * <p>
 * The {@code IdentityConverter} class is part of the public API of logback‑core,
 * therefore it is safe to use it in the test without violating the “no mocking”
 * rule.
 * </p>
 */
public class BlackCompositeConverterTest {

    /**
     * Helper method to invoke a protected method via reflection.
     */
    private static Object invokeProtected(Object target, String methodName, Class<?>[] paramTypes, Object... args)
            throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    @Test
    public void getForegroundColorCode_returnsBlackConstant() throws Exception {
        BlackCompositeConverter<String> converter = new BlackCompositeConverter<>();
        // The method is protected; use reflection to call it.
        String code = (String) invokeProtected(converter, "getForegroundColorCode",
                new Class<?>[]{Object.class}, (Object) null);
        assertEquals("The foreground colour code must be the black constant",
                ANSIConstants.BLACK_FG, code);
    }

    @Test
    public void transform_wrapsInputWithBlackAndResetCodes() throws Exception {
        BlackCompositeConverter<String> converter = new BlackCompositeConverter<>();
        String input = "sample text";

        // Call the protected transform method.
        String transformed = (String) invokeProtected(converter, "transform",
                new Class<?>[]{Object.class, String.class}, (Object) null, input);

        // The transformed string must start with the black foreground code.
        assertTrue("Transformed output should start with BLACK_FG",
                transformed.startsWith(ANSIConstants.BLACK_FG));

        // The transformed string must end with the reset code (DEFAULT_FG).
        // If the library defines a specific reset constant we use it; otherwise we
        // fall back to the generic reset sequence.
        String expectedReset = ANSIConstants.DEFAULT_FG != null ? ANSIConstants.DEFAULT_FG : "\u001b[0m";
        assertTrue("Transformed output should end with the reset code",
                transformed.endsWith(expectedReset));

        // The original payload must appear unchanged between the two codes.
        String middle = transformed.substring(ANSIConstants.BLACK_FG.length(),
                transformed.length() - expectedReset.length());
        assertEquals("Payload should be unchanged inside the colour codes", input, middle);
    }

    @Test
    public void convert_delegatesToChildAndAddsColour() throws Exception {
        // Use the library's IdentityConverter as a concrete child.
        // IdentityConverter simply returns the string representation of the event.
        ch.qos.logback.core.pattern.IdentityConverter<String> child = new ch.qos.logback.core.pattern.IdentityConverter<>();

        BlackCompositeConverter<String> converter = new BlackCompositeConverter<>();
        converter.setChildConverter(child);

        // The event we pass is a simple string.
        String event = "event‑payload";

        // The expected output is the payload wrapped in black colour codes.
        String result = converter.convert(event);

        // Verify colour wrapping (same checks as in the transform test).
        assertTrue("Result should start with BLACK_FG", result.startsWith(ANSIConstants.BLACK_FG));
        String expectedReset = ANSIConstants.DEFAULT_FG != null ? ANSIConstants.DEFAULT_FG : "\u001b[0m";
        assertTrue("Result should end with reset code", result.endsWith(expectedReset));

        // Extract the inner payload.
        String inner = result.substring(ANSIConstants.BLACK_FG.length(),
                result.length() - expectedReset.length());

        assertEquals("Inner payload must equal the child's conversion result", event, inner);
    }

    @Test
    public void convert_returnsNullWhenChildIsNull() {
        BlackCompositeConverter<String> converter = new BlackCompositeConverter<>();
        // No child converter is set.
        assertNull("When no child converter is configured, convert should return null",
                converter.convert("any"));
    }
}
