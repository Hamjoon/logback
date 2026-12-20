package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Unit tests for {@link MagentaCompositeConverter}.
 *
 * The tests focus on the behaviour inherited from {@link ForegroundCompositeConverterBase}:
 * <ul>
 *   <li>the correct ANSI colour code is returned by {@code getForegroundColorCode}</li>
 *   <li>the {@code convert} method delegates to the child {@link Converter}</li>
 *   <li>the colour codes are applied only after the converter has been started</li>
 * </ul>
 *
 * No external mocking frameworks are used – a tiny concrete {@link Converter}
 * implementation is created locally.
 */
public class MagentaCompositeConverterTest {

    /**
     * Simple {@link Converter} implementation that returns a constant string.
     */
    private static class ConstantConverter implements Converter<Object> {
        private final String value;

        ConstantConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(Object event) {
            return value;
        }

        // The default implementations of {@code write}, {@code setNext} and {@code getNext}
        // from the abstract base class are sufficient for these tests.
    }

    /**
     * Sub‑class exposing the protected {@code getForegroundColorCode} method
     * so that it can be exercised directly.
     */
    private static class ExposedMagentaCompositeConverter extends MagentaCompositeConverter<Object> {
        String exposeGetForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void testGetForegroundColorCode_returnsMagentaConstant() {
        ExposedMagentaCompositeConverter converter = new ExposedMagentaCompositeConverter();
        String code = converter.exposeGetForegroundColorCode(new Object());
        assertEquals("The foreground colour code must match ANSIConstants.MAGENTA_FG",
                ANSIConstants.MAGENTA_FG, code);
    }

    @Test
    public void testConvert_withoutStart_returnsChildOutputUnchanged() {
        // Arrange
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();
        ConstantConverter child = new ConstantConverter("plain-text");
        converter.setChildConverter(child);

        // Act – note: we do NOT call converter.start()
        String result = converter.convert(new Object());

        // Assert
        assertEquals("When the converter is not started the output must be the raw child result",
                "plain-text", result);
    }

    @Test
    public void testConvert_afterStart_wrapsOutputInMagentaAnsiCodes() {
        // Arrange
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();
        ConstantConverter child = new ConstantConverter("colored-text");
        converter.setChildConverter(child);
        converter.start(); // activate colourisation

        // Act
        String result = converter.convert(new Object());

        // Assert – the result must contain the magenta colour code and the reset code
        // The exact surrounding escape sequence is defined in ANSIConstants.
        String expectedPrefix = ANSIConstants.ANSI_START + ANSIConstants.MAGENTA_FG + "m";
        String expectedSuffix = ANSIConstants.ANSI_RESET; // usually “\u001b[0m”

        assertTrue("Result should start with the ANSI magenta prefix",
                result.startsWith(expectedPrefix));
        assertTrue("Result should end with the ANSI reset suffix",
                result.endsWith(expectedSuffix));
        assertTrue("Result must contain the original child output between the codes",
                result.contains("colored-text"));
    }

    @Test
    public void testTransform_isIdempotentWhenChildIsNull() {
        // Arrange
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();
        // No child converter is set – this mimics a mis‑configured pattern.
        converter.start();

        // Act
        String result = converter.convert(new Object());

        // Assert
        // With no child, the base implementation should return null (the same behaviour
        // as CompositeConverter when child is absent).
        assertNull("When no child converter is present, convert should return null", result);
    }

    @Test
    public void testLifecycleMethodsRespectLifeCycleContract() {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();
        assertFalse("Newly created converter must not be started", converter.isStarted());

        converter.start();
        assertTrue("After start() the converter must report isStarted() == true", converter.isStarted());

        converter.stop();
        assertFalse("After stop() the converter must report isStarted() == false", converter.isStarted());
    }

    @Test
    public void testOptionListPropagationDoesNotAffectColourisation() {
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();
        converter.setOptionList(java.util.Collections.singletonList("unused-option"));
        converter.start();

        ConstantConverter child = new ConstantConverter("opt-test");
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        // The option list is irrelevant for colourisation – we only verify that the output
        // is still correctly coloured.
        String expectedPrefix = ANSIConstants.ANSI_START + ANSIConstants.MAGENTA_FG + "m";
        assertTrue(result.startsWith(expectedPrefix));
        assertTrue(result.contains("opt-test"));
    }
}
