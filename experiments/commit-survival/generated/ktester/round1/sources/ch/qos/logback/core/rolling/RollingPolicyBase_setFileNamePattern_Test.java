package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.FileAppender;

@ExtendWith(MockitoExtension.class)
class RollingPolicyBase_setFileNamePattern_Test {

    private TestRollingPolicy policy;

    /**
     * Minimal concrete implementation of {@link RollingPolicyBase}.
     * Only the methods required for the tests are implemented.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        // -----------------------------------------------------------------
        // RollingPolicy contract (no‑op implementations)
        // -----------------------------------------------------------------
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        @Override
        public String getFileNamePattern() {
            return fileNamePatternStr;
        }

        @Override
        public String getParentsRawFileProperty() {
            return null;
        }

        @Override
        public boolean isParentPrudent() {
            return false;
        }

        @Override
        public void setParent(FileAppender<?> appender) {
            // no‑op
        }

        @Override
        protected void determineCompressionMode() {
            // no‑op – compression handling is not needed for these tests
        }

        @Override
        public CompressionMode getCompressionMode() {
            return compressionMode;
        }

        /**
         * The {@code RollingPolicy} interface also requires an implementation of
         * {@code getActiveFileName()}. For the purpose of these unit tests the
         * actual value is irrelevant, therefore we simply return {@code null}.
         */
        @Override
        public String getActiveFileName() {
            return null;
        }

        /**
         * {@link RollingPolicy} also declares {@code rollover()}.
         * For the unit‑test scenario we provide a no‑op implementation.
         */
        @Override
        public void rollover() throws RolloverFailure {
            // no‑op – the tests do not need actual rollover behaviour
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        policy = new TestRollingPolicy();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the instance – helps the GC in long test suites.
        policy = null;
    }

    /**
     * Supplies the arguments for {@link #setFileNamePattern_assignsGivenString}.
     * Covers:
     *  – a typical non‑empty pattern,
     *  – an empty string,
     *  – a {@code null} value.
     */
    private static Stream<Arguments> provideFileNamePatternValues() {
        return Stream.of(Arguments.of("logs/app-%d{yyyy-MM-dd}.log", "logs/app-%d{yyyy-MM-dd}.log"), Arguments.of("", ""), Arguments.of(null, null));
    }

    @Test
    void setFileNamePattern_assignsGivenString() {
        // GIVEN
        String expectedPattern = "logs/app-%d{yyyy-MM-dd}.log";
        // WHEN
        policy.setFileNamePattern(expectedPattern);
        // THEN
        assertEquals(expectedPattern, policy.getFileNamePattern(), "The fileNamePatternStr field should be set to the provided value");
    }

    @Test
    void setFileNamePattern_allowsNullValue() {
        // GIVEN
        String expectedPattern = null;
        // WHEN
        policy.setFileNamePattern(expectedPattern);
        // THEN
        assertNull(policy.getFileNamePattern(), "The fileNamePatternStr field should be null when a null argument is supplied");
    }

    /**
     * Ensures that a second call overwrites the value set by a previous call.
     */
    @Test
    void setFileNamePattern_overwritesPreviousValue() {
        // GIVEN
        policy.setFileNamePattern("first-pattern");
        // WHEN
        policy.setFileNamePattern("second-pattern");
        // THEN
        assertEquals("second-pattern", policy.getFileNamePattern(), "The second invocation should replace the earlier pattern");
    }

    /**
     * Checks that a string consisting solely of whitespace characters is
     * stored unchanged.
     */
    @Test
    void setFileNamePattern_whitespaceOnly_isStoredUnchanged() {
        // GIVEN
        String whitespace = "   ";
        // WHEN
        policy.setFileNamePattern(whitespace);
        // THEN
        assertEquals(whitespace, policy.getFileNamePattern(), "Whitespace‑only patterns must be preserved exactly");
    }

    @Test
    void setFileNamePattern_assignsGivenString_legacy() {
        // GIVEN
        String expectedPattern = "logs/app-%d{yyyy-MM-dd}.log";
        // WHEN
        policy.setFileNamePattern(expectedPattern);
        // THEN
        assertEquals(expectedPattern, policy.getFileNamePattern(), "The fileNamePatternStr field should be set to the provided value");
    }

    @Test
    void setFileNamePattern_allowsNullValue_legacy() {
        // GIVEN
        String expectedPattern = null;
        // WHEN
        policy.setFileNamePattern(expectedPattern);
        // THEN
        assertNull(policy.getFileNamePattern(), "The fileNamePatternStr field should be null when a null argument is supplied");
    }
}
