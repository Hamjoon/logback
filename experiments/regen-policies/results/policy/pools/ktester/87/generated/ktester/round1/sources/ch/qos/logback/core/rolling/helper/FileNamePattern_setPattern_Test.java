package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

// kept from template; Mockito not used but harmless
@ExtendWith(MockitoExtension.class)
class FileNamePattern_setPattern_Test {

    private Context context;

    /**
     * Simple DTO used to pass test data into the parameterised test.
     */
    private static final class TestCase {

        final String initialPattern;

        final String inputPattern;

        final String expectedPattern;

        final String description;

        TestCase(String initialPattern, String inputPattern, String expectedPattern, String description) {
            this.initialPattern = initialPattern;
            this.inputPattern = inputPattern;
            this.expectedPattern = expectedPattern;
            this.description = description;
        }

        @Override
        public String toString() {
            // JUnit uses this for the test name when a custom name is not supplied.
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a real Context implementation – it does not require any special configuration
        context = new ContextBase();
    }

    /**
     * Supplies the stream of test cases derived from the JSON description.
     *
     * @return a {@link Stream} of {@link Arguments} wrapping {@link TestCase} objects.
     */
    private static Stream<Arguments> provideSetPatternCases() {
        return Stream.of(// 1. null pattern – should keep the original pattern
        Arguments.of(new TestCase(// initial pattern
        "initialPattern", // input to setPattern
        null, // expected after call
        "initialPattern", "When a null pattern is supplied, the existing pattern should remain unchanged.")), // 2. pattern with surrounding spaces – should be trimmed
        Arguments.of(new TestCase("placeholder", "   %d{yyyy-MM-dd}   ", "%d{yyyy-MM-dd}", "Pattern with leading/trailing spaces must be trimmed.")), // 3. pattern without surrounding spaces – unchanged
        Arguments.of(new TestCase("placeholder", "log-%i.txt", "log-%i.txt", "Pattern without surrounding whitespace should be stored unchanged.")), // 4. empty string – remains empty after trim
        Arguments.of(new TestCase("placeholder", "", "", "Empty string is a valid pattern; trimming yields an empty string.")), // 5. whitespace‑only string – becomes empty string
        Arguments.of(new TestCase("placeholder", "   ", "", "Pattern consisting only of whitespace should be trimmed to an empty string.")), // 6. mixed whitespace characters – should be trimmed to core pattern
        Arguments.of(new TestCase("placeholder", "\t\n %d{HH:mm:ss} \r\n", "%d{HH:mm:ss}", "Pattern with tabs, newlines and carriage returns should be trimmed.")), // 7. internal whitespace must be preserved
        Arguments.of(new TestCase("placeholder", "log-%i .txt", "log-%i .txt", "Internal whitespace must be preserved; only leading/trailing whitespace is removed.")), // 8. long pattern (100 characters) – stored unchanged
        Arguments.of(new TestCase("placeholder", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "A relatively long pattern (100 characters) should be stored unchanged after trimming.")), // 9. non‑breaking space (U+00A0) – not removed by String.trim()
        Arguments.of(new TestCase("placeholder", "\u00A0test\u00A0", "\u00A0test\u00A0", "Non‑breaking space (U+00A0) is not removed by String.trim(); pattern should be stored unchanged.")));
    }

    @Test
    void setPattern_trimsTrailingAndLeadingSpaces() {
        // Arrange – start with a simple pattern
        FileNamePattern fnp = new FileNamePattern("dummy", context);
        // Act – supply a pattern with spaces around it
        fnp.setPattern("   fooBar   ");
        // Assert – the stored pattern must be trimmed
        assertEquals("fooBar", fnp.getPattern(), "setPattern should remove leading and trailing whitespace");
    }

    @Test
    void setPattern_keepsPatternWhenArgumentIsNull() {
        // Arrange – initialise with a known pattern
        FileNamePattern fnp = new FileNamePattern("initialPattern", context);
        String before = fnp.getPattern();
        // Act – call setPattern with null
        fnp.setPattern(null);
        // Assert – pattern must stay unchanged
        assertEquals(before, fnp.getPattern(), "Calling setPattern(null) must not modify the existing pattern");
    }

    @Test
    void setPattern_acceptsPatternWithoutSpacesUnchanged() {
        // Arrange
        FileNamePattern fnp = new FileNamePattern("start", context);
        // Act
        fnp.setPattern("noSpacesHere");
        // Assert
        assertEquals("noSpacesHere", fnp.getPattern(), "When the argument has no surrounding whitespace the pattern should be stored as‑is");
    }

    @Test
    void setPattern_allWhitespaceBecomesEmptyString() {
        // Arrange
        FileNamePattern fnp = new FileNamePattern("placeholder", context);
        // Act
        fnp.setPattern("   \t  ");
        // Assert
        assertEquals("", fnp.getPattern(), "A pattern consisting only of whitespace should be trimmed to an empty string");
    }

    /**
     * Parameterised test that iterates over all JSON‑defined cases.
     *
     * @param tc a container with the initial pattern, the input to setPattern,
     *           the expected stored pattern and a human‑readable description.
     */
    @ParameterizedTest(name = "{index}: {0.description}")
    @MethodSource("provideSetPatternCases")
    void setPattern_various(TestCase tc) {
        // Arrange: start with the initial pattern defined in the test case.
        FileNamePattern fnp = new FileNamePattern(tc.initialPattern, context);
        // Act: invoke the method under test.
        fnp.setPattern(tc.inputPattern);
        // Assert: the stored pattern must match the expected value.
        assertEquals(tc.expectedPattern, fnp.getPattern(), () -> "Failed case: " + tc.description);
    }
}