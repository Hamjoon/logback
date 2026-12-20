package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldCyanCompositeConverterTest {

    /**
     * Simple {@link Converter} implementation that echoes the received event.
     */
    private static class EchoConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /**
     * Concrete subclass that exposes the protected {@code transform} method
     * of {@link BoldCyanCompositeConverter} for testing.
     */
    private static class TestableBoldCyanCompositeConverter extends BoldCyanCompositeConverter<String> {
        /** expose protected method */
        public String callTransform(String event, String in) {
            return super.transform(event, in);
        }

        /** expose protected method */
        public String getColorCode(String event) {
            return super.getForegroundColorCode(event);
        }
    }

    @Test
    public void getForegroundColorCode_returnsBoldCyanSequence() {
        TestableBoldCyanCompositeConverter converter = new TestableBoldCyanCompositeConverter();
        String code = converter.getColorCode("any-event");
        // The expected value is the concatenation of the two ANSI constants
        String expected = ANSIConstants.BOLD + ANSIConstants.CYAN_FG;
        assertEquals("Foreground color code must be BOLD + CYAN_FG", expected, code);
    }

    @Test
    public void transform_wrapsChildOutputWithBoldCyanPrefix() {
        // Arrange
        TestableBoldCyanCompositeConverter converter = new TestableBoldCyanCompositeConverter();
        EchoConverter child = new EchoConverter();
        converter.setChildConverter(child);

        String event = "sample-text";
        String childResult = child.convert(event); // should be "sample-text"

        // Act
        String transformed = converter.callTransform(event, childResult);

        // Assert
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.CYAN_FG;
        assertThat("Transformed result should start with the bold‑cyan ANSI prefix",
                transformed, startsWith(expectedPrefix));
        assertThat("Transformed result should contain the original child output",
                transformed, containsString(childResult));
    }

    @Test
    public void transform_handlesNullChildOutputGracefully() {
        // Arrange
        TestableBoldCyanCompositeConverter converter = new TestableBoldCyanCompositeConverter();
        // A child converter that deliberately returns null
        Converter<String> nullReturningChild = new Converter<String>() {
            @Override
            public String convert(String event) {
                return null;
            }
        };
        converter.setChildConverter(nullReturningChild);

        String event = "event-with-null-child-output";

        // Act
        String transformed = converter.callTransform(event, null);

        // Assert
        // The contract of the base class is to return null when the incoming text is null
        assertNull("When the incoming text is null, transform should return null", transformed);
    }

    @Test
    public void converter_isInstanceOfForegroundCompositeConverterBase() {
        BoldCyanCompositeConverter<String> converter = new BoldCyanCompositeConverter<>();
        assertTrue("BoldCyanCompositeConverter must extend ForegroundCompositeConverterBase",
                converter instanceof ForegroundCompositeConverterBase);
    }
}
