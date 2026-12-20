package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
class RollingPolicyBase_setFileNamePattern_Test {

    private DummyRollingPolicy policy;

    /**
     * Simple concrete implementation of the abstract class under test.
     */
    private static class DummyRollingPolicy extends RollingPolicyBase {

        @Override
        protected void determineCompressionMode() {
            // No‑op – compression mode handling is not needed for these tests.
        }

        /**
         * Required abstract method from {@link RollingPolicy}.  The tests do not depend
         * on its value, so a stub implementation returning {@code null} is sufficient.
         */
        @Override
        public String getActiveFileName() {
            return null;
        }

        /**
         * {@link RollingPolicy} also declares {@code rollover()} as an abstract method.
         * For the purpose of these unit tests the method does nothing.
         */
        @Override
        public void rollover() throws RolloverFailure {
            // No‑op – we are not testing rollover behaviour here.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        policy = new DummyRollingPolicy();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference (helps GC in larger test suites).
        policy = null;
    }

    private static Stream<Arguments> providePatternValues() {
        return Stream.of(// Typical usage – non‑empty pattern
        Arguments.of("Typical usage – non‑empty pattern", "logs/app-%d{yyyy-MM-dd}.log", (Consumer<DummyRollingPolicy>) p -> {
            assertEquals("logs/app-%d{yyyy-MM-dd}.log", p.fileNamePatternStr);
        }), // Edge case – empty string
        Arguments.of("Edge case – empty string", "", (Consumer<DummyRollingPolicy>) p -> {
            assertEquals("", p.fileNamePatternStr);
        }), // Whitespace only string
        Arguments.of("Whitespace only string", "   ", (Consumer<DummyRollingPolicy>) p -> {
            assertEquals("   ", p.fileNamePatternStr);
        }), // Unicode / special characters
        Arguments.of("Unicode and compression suffix", "logs/äöü-ß-文件-%d{yyyyMMdd}.log.gz", (Consumer<DummyRollingPolicy>) p -> {
            assertEquals("logs/äöü-ß-文件-%d{yyyyMMdd}.log.gz", p.fileNamePatternStr);
        }), // Very long pattern (1000 characters)
        Arguments.of("Very long pattern (1000 chars)", "a".repeat(1000), (Consumer<DummyRollingPolicy>) p -> {
            assertNotNull(p.fileNamePatternStr);
            assertEquals(1000, p.fileNamePatternStr.length(), "The stored pattern length should be 1000 characters.");
        }));
    }

    @Test
    void setFileNamePattern_assignsValueCorrectly() {
        // GIVEN
        String expectedPattern = "test-%d{yyyy-MM-dd}.log";
        // WHEN
        policy.setFileNamePattern(expectedPattern);
        // THEN
        assertEquals(expectedPattern, policy.getFileNamePattern(), "The file name pattern should be stored and returned unchanged.");
    }

    @Test
    void setFileNamePattern_overwritesPreviousValue() {
        // GIVEN
        policy.setFileNamePattern("first-pattern");
        String newPattern = "second-pattern";
        // WHEN
        policy.setFileNamePattern(newPattern);
        // THEN
        assertEquals(newPattern, policy.getFileNamePattern(), "A subsequent call to setFileNamePattern should replace the previous value.");
    }

    @Test
    void setFileNamePattern_acceptsNull() {
        // GIVEN
        String nullPattern = null;
        // WHEN
        policy.setFileNamePattern(nullPattern);
        // THEN
        assertNull(policy.getFileNamePattern(), "Setting a null pattern should result in a null value being returned.");
    }

    /**
     * Typical usage, empty string, whitespace, special characters and long pattern.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("providePatternValues")
    void setFileNamePattern_variousInputs(String description, String inputPattern, java.util.function.Consumer<DummyRollingPolicy> assertions) {
        // WHEN
        policy.setFileNamePattern(inputPattern);
        // THEN
        assertions.accept(policy);
    }

    /**
     * Verify that setting the pattern does not unintentionally modify other internal state.
     */
    @Test
    void setFileNamePattern_noSideEffects() {
        // GIVEN
        String pattern = "logs/app-%i.log";
        // WHEN
        policy.setFileNamePattern(pattern);
        // THEN
        assertEquals(pattern, policy.fileNamePatternStr, "fileNamePatternStr must contain the exact value that was set.");
        assertEquals(CompressionMode.NONE, policy.compressionMode, "Compression mode should remain NONE after setting the pattern.");
        assertNull(policy.fileNamePattern, "fileNamePattern should stay null until a subclass parses the pattern.");
    }

    /**
     * Two consecutive calls with the same value must leave the stored pattern unchanged.
     */
    @Test
    void setFileNamePattern_multipleCallsSameValue() {
        // GIVEN
        String samePattern = "same-pattern";
        // WHEN
        policy.setFileNamePattern(samePattern);
        // second call with identical value
        policy.setFileNamePattern(samePattern);
        // THEN
        assertEquals(samePattern, policy.fileNamePatternStr, "After two identical calls, the stored pattern must be exactly the same.");
    }

    /**
     * Verify that a second call overwrites the previous value (already covered by a simple test,
     * but we keep a dedicated test for clarity with the JSON description).
     */
    @Test
    void setFileNamePattern_overwritesAfterSecondCall() {
        // GIVEN
        policy.setFileNamePattern("initial-pattern");
        String secondPattern = "second-pattern";
        // WHEN
        policy.setFileNamePattern(secondPattern);
        // THEN
        assertEquals(secondPattern, policy.fileNamePatternStr, "The second call should replace the first pattern.");
    }
}
