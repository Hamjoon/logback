package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.CompositeConverter;
import java.util.Collections;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldWhiteCompositeConverterTest {

    /**
     * Simple {@link Converter} implementation that just returns the event string.
     * Used as a child converter for the composite under test.
     */
    private static class EchoConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /**
     * Verifies that {@code getForegroundColorCode} returns the expected ANSI sequence
     * (bold + white foreground) defined in {@link ANSIConstants}.
     */
    @Test
    public void testGetForegroundColorCode() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();
        // The method is protected; we access it via a subclass that exposes it.
        class Exposer extends BoldWhiteCompositeConverter<String> {
            String expose(String ev) {
                return super.getForegroundColorCode(ev);
            }
        }
        Exposer exposer = new Exposer();
        String code = exposer.expose("any");
        assertEquals(ANSIConstants.BOLD + ANSIConstants.WHITE_FG, code);
    }

    /**
     * Ensures that the {@code convert} method wraps the child converter output
     * with the ANSI colour code returned by {@code getForegroundColorCode}.
     * The test does **not** assume any particular reset sequence – it only checks
     * that the prefix is present and that the original payload is still present.
     */
    @Test
    public void testConvertWrapsWithAnsiCodes() {
        // Arrange
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();
        converter.setChildConverter(new EchoConverter());
        converter.start(); // lifecycle start – required by the framework

        String payload = "log-message";

        // Act
        String result = converter.convert(payload);

        // Assert
        assertNotNull(result);
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.WHITE_FG));
        assertThat(result, containsString(payload));
    }

    /**
     * When no child converter is attached, {@code convert} should return {@code null}
     * (the behaviour of the base {@link CompositeConverter} implementation).
     */
    @Test
    public void testConvertWithNullChildReturnsNull() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();
        converter.setChildConverter(null);
        converter.start();

        String result = converter.convert("anything");
        assertNull(result);
    }

    /**
     * Verifies that option handling does not interfere with colour generation.
     * The converter should ignore any options and still produce the same ANSI prefix.
     */
    @Test
    public void testOptionsDoNotAffectColourCode() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();
        converter.setOptionList(Collections.singletonList("unused-option"));
        converter.setChildConverter(new EchoConverter());
        converter.start();

        String result = converter.convert("msg");

        assertNotNull(result);
        assertThat(result, startsWith(ANSIConstants.BOLD + ANSIConstants.WHITE_FG));
    }
}
