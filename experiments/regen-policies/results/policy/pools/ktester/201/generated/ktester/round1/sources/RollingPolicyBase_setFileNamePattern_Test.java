package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.FileAppender;

@ExtendWith(MockitoExtension.class)
class RollingPolicyBase_setFileNamePattern_Test {

    private TestRollingPolicy policy;

    /**
     * Simple concrete implementation of the abstract class under test.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        // RollingPolicy methods that are not relevant for this test are stubbed.
        @Override
        public void start() {
            /* no‑op */
        }

        @Override
        public void stop() {
            /* no‑op */
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        @Override
        public void setParent(FileAppender<?> appender) {
            /* no‑op */
        }

        @Override
        public String getParentsRawFileProperty() {
            return null;
        }

        @Override
        public boolean isParentPrudent() {
            return false;
        }

        // The abstract method required by RollingPolicy.
        @Override
        public String getActiveFileName() {
            // Not needed for the current tests; returning null is sufficient.
            return null;
        }

        // The abstract method required by RollingPolicy.
        @Override
        public void rollover() {
            // No‑op for testing purposes.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        policy = new TestRollingPolicy();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC (not strictly required).
        policy = null;
    }

    /**
     * Supplies all the patterns required by the specification.
     *
     * @return a stream of arguments, each containing a single {@code String}
     *         (or {@code null}) pattern.
     */
    private static Stream<Arguments> provideFileNamePatterns() {
        // A very long string (several thousand characters) to test handling of large inputs.
        StringBuilder longBuilder = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            longBuilder.append('a');
        }
        String veryLongPattern = longBuilder.toString();
        return Stream.of(// Typical usage with a valid rolling file name pattern.
        Arguments.of("logs/app-%d{yyyy-MM-dd}.log"), // Edge case: empty pattern.
        Arguments.of(""), // Null pattern – the method does not perform null‑checking.
        Arguments.of((Object) null), // Whitespace‑only pattern.
        Arguments.of("   "), // Pattern includes a compression suffix (.gz).
        Arguments.of("logs/app-%d{yyyy-MM-dd}.log.gz"), // Pattern contains multiple date/integer conversion tokens.
        Arguments.of("logs/app-%d{yyyy-MM-dd}-%i.log"), // Pattern includes a system‑property placeholder.
        Arguments.of("${HOME}/app-%d{yyyy-MM-dd}.log"), // Pattern has leading and trailing whitespace.
        Arguments.of(" logs/app.log "), // Pattern contains a newline character.
        Arguments.of("logs/app-%d{yyyy-MM-dd}.log\n"), // Very long pattern to ensure no hidden length limits.
        Arguments.of(veryLongPattern));
    }

    @Test
    void setFileNamePattern_assignsValueToInternalField() {
        // GIVEN
        String expectedPattern = "logs/app-%d{yyyy-MM-dd}.%i.log";
        // WHEN
        policy.setFileNamePattern(expectedPattern);
        // THEN
        // The public getter should reflect the value set via the setter.
        assertEquals(expectedPattern, policy.getFileNamePattern(), "getFileNamePattern() should return the pattern supplied to setFileNamePattern()");
    }

    @Test
    void setFileNamePattern_allowsNullValue() {
        // GIVEN
        String nullPattern = null;
        // WHEN
        policy.setFileNamePattern(nullPattern);
        // THEN
        assertNull(policy.getFileNamePattern(), "getFileNamePattern() should return null when setFileNamePattern(null) is invoked");
    }
}
