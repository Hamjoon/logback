package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class ReplacingCompositeConverterTest {

    /**
     * Simple {@link Converter} that returns the {@code toString()} of the event.
     */
    private static class IdentityConverter<E> extends Converter<E> {
        @Override
        public String convert(E event) {
            return event == null ? null : event.toString();
        }
    }

    /**
     * Helper that creates a fresh converter, wires an {@link IdentityConverter}
     * as its child and (optionally) configures the option list.
     */
    private ReplacingCompositeConverter<String> createConverter(List<String> options) {
        ReplacingCompositeConverter<String> conv = new ReplacingCompositeConverter<>();
        conv.setChildConverter(new IdentityConverter<>());
        if (options != null) {
            conv.setOptionList(options);
        }
        return conv;
    }

    @Test
    public void transformReturnsInputWhenNotStarted() {
        ReplacingCompositeConverter<String> conv = createConverter(null);
        // do NOT call start()
        String input = "no-start";
        assertEquals("When not started, output must be identical to input",
                input, conv.convert(input));
    }

    @Test
    public void startFailsWhenOptionListIsNull() {
        ReplacingCompositeConverter<String> conv = createConverter(null);
        conv.start();
        assertFalse("Converter should not be marked as started when option list is null",
                conv.isStarted());

        // even after a failed start, transform must return the original string
        String input = "unchanged";
        assertEquals(input, conv.convert(input));
    }

    @Test
    public void startFailsWhenFewerThanTwoOptionsProvided() {
        ReplacingCompositeConverter<String> conv = createConverter(
                Arrays.asList("onlyOneOption"));
        conv.start();
        assertFalse("Converter should not be started with only one option", conv.isStarted());

        String input = "still unchanged";
        assertEquals(input, conv.convert(input));
    }

    @Test
    public void simpleReplacementWorksAfterSuccessfulStart() {
        // replace every 'a' with 'b'
        ReplacingCompositeConverter<String> conv = createConverter(
                Arrays.asList("a", "b"));
        conv.start();
        assertTrue("Converter should be started with valid options", conv.isStarted());

        String input = "caaad";
        String expected = "cbbbd";
        assertEquals(expected, conv.convert(input));
    }

    @Test
    public void regexSpecialCharactersAreHandledCorrectly() {
        // replace any digit with '#'
        ReplacingCompositeConverter<String> conv = createConverter(
                Arrays.asList("\\d", "#"));
        conv.start();
        assertTrue(conv.isStarted());

        String input = "a1b2c3";
        String expected = "a#b#c#";
        assertEquals(expected, conv.convert(input));
    }

    @Test
    public void replacementCanContainLiteralBackslashesAndDollarSigns() {
        // replace '.' with literal '\$' (backslash + dollar)
        ReplacingCompositeConverter<String> conv = createConverter(
                Arrays.asList("\\.", "\\$"));
        conv.start();
        assertTrue(conv.isStarted());

        String input = "a.b.c";
        String expected = "a\\$b\\$c";
        assertEquals(expected, conv.convert(input));
    }

    @Test
    public void multipleHyphenOptionsDoNotAffectReplacementLogic() {
        // ensure that options unrelated to regex are ignored – we only pass two options
        ReplacingCompositeConverter<String> conv = createConverter(
                Arrays.asList("x", "y"));
        conv.start();
        assertTrue(conv.isStarted());

        String input = "xxxx";
        String expected = "yyyy";
        assertEquals(expected, conv.convert(input));
    }
}
