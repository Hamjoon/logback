package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.PatternSyntaxException;

/**
 * Comprehensive JUnit‑4 test suite for {@link ReplacingCompositeConverter}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>normal start‑up with correct options</li>
 *   <li>error handling when option list is {@code null} or too short</li>
 *   <li>behaviour of {@code transform(..)} before the converter is started</li>
 *   <li>regular‑expression replacement logic (including empty replacement)</li>
 *   <li>edge cases such as empty input and invalid regular expressions</li>
 *   <li>the {@code NullPointerException} that occurs when {@code transform} receives {@code null}</li>
 * </ul>
 */
public class ReplacingCompositeConverterTest {

    /**
     * Helper subclass that:
     * <ul>
     *   <li>exposes the protected {@code transform} method as {@code public String invokeTransform(...)}.</li>
     *   <li>captures calls to {@code addError(...)} so that test code can assert on error messages.</li>
     * </ul>
     */
    private static class TestReplacingCompositeConverter extends ReplacingCompositeConverter<String> {

        private String lastErrorMessage = null;

        @Override
        public void addError(String msg) {
            // store the message for later verification instead of delegating to the real ContextAware
            lastErrorMessage = msg;
        }

        public String getLastErrorMessage() {
            return lastErrorMessage;
        }

        /** expose the protected {@code transform} for direct testing */
        public String invokeTransform(String input) {
            return super.transform(null, input);
        }
    }

    /** --------------------------------------------------------------------- *
     *  1. start() – null option list
     *  --------------------------------------------------------------------- */
    @Test
    public void startShouldReportErrorWhenOptionListIsNull() {
        TestReplacingCompositeConverter converter = new TestReplacingCompositeConverter();
        converter.setOptionList(null);           // simulate missing configuration
        converter.start();

        assertThat("converter must not be started", converter.isStarted(), is(false));
        assertThat(converter.getLastErrorMessage(),
                containsString("at least two options are expected whereas you have declared none"));
    }

    /** --------------------------------------------------------------------- *
     *  2. start() – fewer than two options
     *  --------------------------------------------------------------------- */
    @Test
    public void startShouldReportErrorWhenOptionListTooShort() {
        TestReplacingCompositeConverter converter = new TestReplacingCompositeConverter();
        converter.setOptionList(Collections.singletonList("onlyOne"));
        converter.start();

        assertThat("converter must not be started", converter.isStarted(), is(false));
        assertThat(converter.getLastErrorMessage(),
                allOf(containsString("at least two options are expected"),
                      containsString("only 1")));
    }

    /** --------------------------------------------------------------------- *
     *  3. start() – normal operation with valid options
     *  --------------------------------------------------------------------- */
    @Test
    public void startWithValidOptionsInitialisesPatternAndReplacement() {
        TestReplacingCompositeConverter converter = new TestReplacingCompositeConverter();
        List<String> opts = Arrays.asList("a+", "X");
        converter.setOptionList(opts);
        converter.start();

        assertThat("converter must be started", converter.isStarted(), is(true));
        // verify transformation works
        String result = converter.invokeTransform("aaa b a");
        assertThat(result, is("X b X"));
    }

    /** --------------------------------------------------------------------- *
     *  4. transform() – when not started it must return the input unchanged
     *  --------------------------------------------------------------------- */
    @Test
    public void transformReturnsInputUnchangedIfConverterNotStarted() {
        TestReplacingCompositeConverter converter = new TestReplacingCompositeConverter();
        // do NOT call start()
        String original = "some text";
        String result = converter.invokeTransform(original);
        assertSame("when not started, transform should return the exact same reference",
                original, result);
    }

    /** --------------------------------------------------------------------- *
     *  5. start() – invalid regular expression should propagate PatternSyntaxException
     *  --------------------------------------------------------------------- */
    @Test(expected = PatternSyntaxException.class)
    public void startShouldThrowPatternSyntaxExceptionForInvalidRegex() {
        TestReplacingCompositeConverter converter = new TestReplacingCompositeConverter();
        // "[" is an invalid regex because the character class is not closed
        converter.setOptionList(Arrays.asList("[", "replacement"));
        converter.start(); // should throw
    }

    /** --------------------------------------------------------------------- *
     *  6. transform() – empty replacement string removes matched text
     *  --------------------------------------------------------------------- */
    @Test
    public void transformRemovesMatchesWhenReplacementIsEmpty() {
        TestReplacingCompositeConverter converter = new TestReplacingCompositeConverter();
        converter.setOptionList(Arrays.asList("x+", "")); // remove all consecutive x's
        converter.start();

        String result = converter.invokeTransform("abxxcxdx");
        assertThat(result, is("abcd"));
    }

    /** --------------------------------------------------------------------- *
     *  7. transform() – empty input string should return empty string
     *  --------------------------------------------------------------------- */
    @Test
    public void transformHandlesEmptyInputGracefully() {
        TestReplacingCompositeConverter converter = new TestReplacingCompositeConverter();
        converter.setOptionList(Arrays.asList(".", "o"));
        converter.start();

        String result = converter.invokeTransform("");
        assertThat(result, is(""));
    }

    /** --------------------------------------------------------------------- *
     *  8. transform() – null input should throw NullPointerException
     *  --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void transformShouldThrowNPEWhenInputIsNull() {
        TestReplacingCompositeConverter converter = new TestReplacingCompositeConverter();
        converter.setOptionList(Arrays.asList("a", "b"));
        converter.start();

        // This call is expected to NPE because Pattern.matcher(null) is illegal
        converter.invokeTransform(null);
    }

    /** --------------------------------------------------------------------- *
     *  9. start() – verify that the stored regex and replacement are exactly the
     *               ones supplied (indirectly via a transformation check)
     *  --------------------------------------------------------------------- */
    @Test
    public void startStoresCorrectRegexAndReplacement() {
        TestReplacingCompositeConverter converter = new TestReplacingCompositeConverter();
        List<String> opts = Arrays.asList("\\d+", "#");
        converter.setOptionList(opts);
        converter.start();

        // Use a string containing numbers to ensure the compiled regex is the one we gave
        String result = converter.invokeTransform("ID1234-XYZ");
        assertThat(result, is("ID#-XYZ"));
    }
}
