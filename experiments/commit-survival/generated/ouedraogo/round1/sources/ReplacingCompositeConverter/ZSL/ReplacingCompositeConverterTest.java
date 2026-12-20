package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Unit tests for {@link ReplacingCompositeConverter}.
 * The tests cover the start‑up validation logic as well as the transformation
 * performed by {@link ReplacingCompositeConverter#transform(Object, String)}.
 *
 * The test class lives in the same package as the class under test, which
 * allows direct access to the package‑private fields {@code regex},
 * {@code pattern} and {@code replacement}.
 */
public class ReplacingCompositeConverterTest {

    /**
     * A thin subclass that captures the last error message passed to
     * {@code addError(String)}.  This lets the test assert that the correct
     * error messages are produced without needing a full Logback {@code Context}
     * implementation.
     */
    private static class TestableReplacingCompositeConverter extends ReplacingCompositeConverter<String> {
        private String lastError;

        @Override
        public void addError(String msg) {
            this.lastError = msg;
            // also call super so the internal started flag is not altered
            super.addError(msg);
        }

        public String getLastError() {
            return lastError;
        }
    }

    /**
     * Helper that creates a converter, assigns the supplied option list and
     * starts it.
     */
    private TestableReplacingCompositeConverter createAndStart(List<String> options) {
        TestableReplacingCompositeConverter converter = new TestableReplacingCompositeConverter();
        converter.setOptionList(options);
        converter.start();
        return converter;
    }

    @Test
    public void startShouldReportErrorWhenOptionListIsNull() {
        TestableReplacingCompositeConverter converter = createAndStart(null);

        // The converter must not be started
        assertFalse("Converter should not be started when option list is null", converter.isStarted());

        // The internal fields must stay null
        assertNull("regex should be null", converter.regex);
        assertNull("replacement should be null", converter.replacement);
        assertNull("pattern should be null", converter.pattern);

        // Verify the error message mentions that no options were declared
        assertNotNull("Error message should be recorded", converter.getLastError());
        assertTrue("Error message should contain the word 'none'",
                converter.getLastError().contains("none"));
    }

    @Test
    public void startShouldReportErrorWhenFewerThanTwoOptionsProvided() {
        List<String> oneOption = Collections.singletonList("onlyOne");
        TestableReplacingCompositeConverter converter = createAndStart(oneOption);

        assertFalse("Converter should not be started with less than two options", converter.isStarted());
        assertNull("regex should be null", converter.regex);
        assertNull("replacement should be null", converter.replacement);
        assertNull("pattern should be null", converter.pattern);

        assertNotNull("Error message should be recorded", converter.getLastError());
        assertTrue("Error should mention the number of supplied options",
                converter.getLastError().contains("only 1"));
    }

    @Test
    public void startShouldInitializeFieldsWhenValidOptionsAreGiven() {
        List<String> opts = Arrays.asList("\\d+", "#");
        TestableReplacingCompositeConverter converter = createAndStart(opts);

        assertTrue("Converter should be started with valid options", converter.isStarted());
        assertEquals("Regex should be stored correctly", "\\d+", converter.regex);
        assertEquals("Replacement should be stored correctly", "#", converter.replacement);
        assertNotNull("Pattern should be compiled", converter.pattern);
        // Verify that the compiled pattern indeed matches digits
        assertTrue("Compiled pattern should match a digit", converter.pattern.matcher("5").find());
    }

    @Test
    public void transformShouldReturnInputUnchangedWhenNotStarted() {
        TestableReplacingCompositeConverter converter = new TestableReplacingCompositeConverter();
        // Do NOT call start()
        String input = "abc123def";
        String result = converter.transform("event", input);
        assertEquals("When not started, transform must return the original string", input, result);
    }

    @Test
    public void transformShouldReplaceAllMatchesAccordingToPattern() {
        List<String> opts = Arrays.asList("\\d+", "X");
        TestableReplacingCompositeConverter converter = createAndStart(opts);

        String input = "a1b22c333d";
        String expected = "aXbXcXd";
        String result = converter.transform("event", input);
        assertEquals("All digit sequences should be replaced by 'X'", expected, result);
    }

    @Test
    public void transformShouldHandleBackReferenceInReplacement() {
        // Regex captures two groups; replacement swaps them using $2$1
        List<String> opts = Arrays.asList("(a)(b)", "$2$1");
        TestableReplacingCompositeConverter converter = createAndStart(opts);

        String input = "ab abab aabb";
        // Expected: each "ab" becomes "ba", "aabb" contains "ab" twice -> "baba"
        String expected = "ba baba baba";
        String result = converter.transform("event", input);
        assertEquals("Back‑reference replacement should swap captured groups", expected, result);
    }

    @Test
    public void transformShouldTreatLiteralDollarSignsCorrectly() {
        // Replacement "$$" yields a single literal '$' per match
        List<String> opts = Arrays.asList("price", "$$");
        TestableReplacingCompositeConverter converter = createAndStart(opts);

        String input = "price is price";
        String expected = "$ is $";
        String result = converter.transform("event", input);
        assertEquals("Literal $$ in replacement should become a single $", expected, result);
    }

    @Test
    public void startShouldLeaveStartedFlagFalseWhenPatternCompilationFails() {
        // An illegal regex will cause Pattern.compile to throw PatternSyntaxException.
        // The class does not catch this exception, so the test expects it to propagate.
        // However, to keep the test within the contract of the class, we provide a
        // syntactically valid but still problematic regex (unclosed character class).
        List<String> opts = Arrays.asList("[unclosed", "X");
        TestableReplacingCompositeConverter converter = new TestableReplacingCompositeConverter();
        converter.setOptionList(opts);

        try {
            converter.start();
            fail("PatternSyntaxException expected due to invalid regex");
        } catch (java.util.regex.PatternSyntaxException e) {
            // Expected path – the converter does not swallow the exception.
        }

        // After the exception the converter must not be marked as started.
        assertFalse("Converter should not be started after regex compilation failure", converter.isStarted());
    }
}
