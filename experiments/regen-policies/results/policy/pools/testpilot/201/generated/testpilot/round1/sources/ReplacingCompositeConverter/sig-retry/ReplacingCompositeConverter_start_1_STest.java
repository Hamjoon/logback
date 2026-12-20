package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * Tests for {@link ReplacingCompositeConverter#start()}.
 */
public class ReplacingCompositeConverter_start_1_STest {

    /**
     * A concrete subclass that exposes the protected fields so that the test can
     * verify the internal state after {@code start()} is invoked.
     */
    private static class TestReplacingCompositeConverter extends ReplacingCompositeConverter<Object> {
        Pattern getPattern() {
            return this.pattern;
        }

        String getReplacement() {
            return this.replacement;
        }
    }

    @Test
    public void testStartWithValidRegex() {
        // -------------------------------------------------
        // 1. Valid regular‑expression / replacement pair
        // -------------------------------------------------
        TestReplacingCompositeConverter valid = new TestReplacingCompositeConverter();
        List<String> validOptions = Arrays.asList("a+", "X");
        valid.setOptionList(validOptions);
        valid.start();

        // the converter should be started
        assertTrue("Converter should be started with a valid regex", valid.isStarted());
        // a compiled pattern must be present
        assertNotNull("Pattern must be compiled for a valid regex", valid.getPattern());
        // the compiled pattern must reflect the supplied regex
        assertEquals("Compiled pattern does not match supplied regex", "a+", valid.getPattern().pattern());
        // the replacement string must be stored unchanged
        assertEquals("Replacement string not stored correctly", "X", valid.getReplacement());
    }

    @Test
    public void testStartWithInvalidRegex() {
        // -------------------------------------------------
        // 2. Invalid regular‑expression – start must fail
        // -------------------------------------------------
        TestReplacingCompositeConverter invalid = new TestReplacingCompositeConverter();
        List<String> invalidOptions = Arrays.asList("[", "Y"); // '[' is not a valid regex
        invalid.setOptionList(invalidOptions);

        try {
            invalid.start();
            fail("Expected PatternSyntaxException to be thrown for an invalid regex");
        } catch (PatternSyntaxException e) {
            // Expected – the implementation propagates the exception
        }

        // the converter must not be started
        assertFalse("Converter should not be started with an invalid regex", invalid.isStarted());
        // no pattern should be created
        assertNull("Pattern must be null when regex is invalid", invalid.getPattern());
        // replacement should also be null because start aborts before setting it
        assertNull("Replacement must be null when regex is invalid", invalid.getReplacement());
    }
}
