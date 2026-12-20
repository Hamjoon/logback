package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RollingPolicyBase_determineCompressionMode_Test {

    private TestRollingPolicy policy;

    /**
     * Minimal concrete implementation of {@link RollingPolicyBase} that
     * exposes the protected {@code determineCompressionMode()} method for testing.
     * All abstract methods from {@link RollingPolicy} are stubbed because they are
     * irrelevant for the compression‑mode logic.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        /**
         * Allows the test to set the pattern string directly.
         */
        void setPatternStr(String pattern) {
            this.fileNamePatternStr = pattern;
        }

        /**
         * Exposes the protected method under test.
         */
        void invokeDetermineCompressionMode() {
            determineCompressionMode();
        }

        // -----------------------------------------------------------------
        // Stub implementations required by the RollingPolicy interface.
        // They are not used by the tests and therefore contain minimal logic.
        // -----------------------------------------------------------------
        @Override
        public void start() {
            // No‑op for test purposes
        }

        @Override
        public void stop() {
            // No‑op for test purposes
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
        public CompressionMode getCompressionMode() {
            return compressionMode;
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
        public void setFileNamePattern(String fnp) {
            this.fileNamePatternStr = fnp;
        }

        @Override
        public void setParent(FileAppender<?> appender) {
            // No‑op for test purposes
        }

        @Override
        public String getActiveFileName() {
            // Not needed for compression‑mode tests
            return null;
        }

        @Override
        public void rollover() {
            // No‑op stub – the rolling operation is irrelevant for these tests
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        policy = new TestRollingPolicy();
    }

    private static Stream<Arguments> providePatternAndExpectedMode() {
        return Stream.of(// Empty pattern – should default to NONE
        Arguments.of("", CompressionMode.NONE, "An empty fileNamePatternStr does not end with any known suffix, so compressionMode should remain NONE."), // Upper‑case suffix – matching is case‑sensitive
        Arguments.of("logfile.GZ", CompressionMode.NONE, "Suffix matching is case‑sensitive; a capitalized \".GZ\" is not recognised, therefore compressionMode stays NONE."), // Ends with unrelated suffix
        Arguments.of("archive.log.gz.backup", CompressionMode.NONE, "The string ends with \".backup\", not with the compression suffix; the method should select NONE."), // Suffix not at the very end
        Arguments.of("mylog.gz123", CompressionMode.NONE, "Even though \".gz\" appears, it is not the terminal suffix, so compressionMode should be NONE."), // Very long path ending with .zip
        Arguments.of("verylongpath/segment1/segment2/segment3/segment4/segment5/logfile.zip", CompressionMode.ZIP, "A very long file name that correctly ends with the \".zip\" suffix must still result in ZIP compression."), // Whitespace before suffix – not a match
        Arguments.of("log file .gz", CompressionMode.NONE, "Whitespace before the suffix prevents a proper match; compressionMode should be NONE."), // Normal .xz case (reinforces existing test)
        Arguments.of("logfile.xz", CompressionMode.XZ, "A normal case where the pattern ends with the XZ suffix; compressionMode should be set to XZ."));
    }

    @Test
    void whenPatternEndsWithGz_thenCompressionModeIsGz() {
        // given
        policy.setPatternStr("logs/app-%d{yyyy-MM-dd}.log.gz");
        // when
        policy.invokeDetermineCompressionMode();
        // then
        assertEquals(CompressionMode.GZ, policy.getCompressionMode(), "Compression mode should be GZ for .gz suffix");
    }

    @Test
    void whenPatternEndsWithZip_thenCompressionModeIsZip() {
        // given
        policy.setPatternStr("logs/app-%d{yyyy-MM-dd}.log.zip");
        // when
        policy.invokeDetermineCompressionMode();
        // then
        assertEquals(CompressionMode.ZIP, policy.getCompressionMode(), "Compression mode should be ZIP for .zip suffix");
    }

    @Test
    void whenPatternEndsWithXz_thenCompressionModeIsXz() {
        // given
        policy.setPatternStr("logs/app-%d{yyyy-MM-dd}.log.xz");
        // when
        policy.invokeDetermineCompressionMode();
        // then
        assertEquals(CompressionMode.XZ, policy.getCompressionMode(), "Compression mode should be XZ for .xz suffix");
    }

    @Test
    void whenPatternHasNoCompressionSuffix_thenCompressionModeIsNone() {
        // given
        policy.setPatternStr("logs/app-%d{yyyy-MM-dd}.log");
        // when
        policy.invokeDetermineCompressionMode();
        // then
        assertEquals(CompressionMode.NONE, policy.getCompressionMode(), "Compression mode should be NONE when no suffix is present");
    }

    @ParameterizedTest(name = "[{index}] pattern=''{0}'' → expected={1}")
    @MethodSource("providePatternAndExpectedMode")
    void whenPatternVarious_thenCompressionModeMatchesExpectation(String pattern, CompressionMode expectedMode, String description) {
        // given
        policy.setPatternStr(pattern);
        // when
        policy.invokeDetermineCompressionMode();
        // then
        assertEquals(expectedMode, policy.getCompressionMode(), () -> "Failed case: " + description);
    }

    @Test
    void whenPatternIsNull_thenDetermineCompressionModeThrowsNPE() {
        // given
        policy.setPatternStr(null);
        // when / then
        assertThrows(NullPointerException.class, policy::invokeDetermineCompressionMode, "Calling determineCompressionMode() with a null pattern should throw NullPointerException");
    }
}
