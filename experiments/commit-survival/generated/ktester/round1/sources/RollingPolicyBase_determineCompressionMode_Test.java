package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.FileAppender;

@ExtendWith(MockitoExtension.class)
class RollingPolicyBase_determineCompressionMode_Test {

    @Mock
    Context // mock used only to satisfy ContextAwareBase
    mockContext;

    // concrete instance of the abstract class
    TestRollingPolicy policy;

    /**
     * Simple concrete subclass that only implements the abstract members
     * required for the test.
     */
    static class TestRollingPolicy extends RollingPolicyBase {

        @Override
        public CompressionMode getCompressionMode() {
            return compressionMode;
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
        public boolean isStarted() {
            return false;
        }

        @Override
        public void setFileNamePattern(String fnp) {
            this.fileNamePatternStr = fnp;
        }

        @Override
        public void setParent(FileAppender<?> appender) {
            // No‑op for this test
        }

        @Override
        public void start() {
            // No‑op for this test
        }

        @Override
        public void stop() {
            // No‑op for this test
        }

        /**
         * The {@code RollingPolicy} interface requires an implementation of
         * {@code getActiveFileName()}. For the purposes of these tests the
         * return value is irrelevant, so we simply return {@code null}.
         */
        @Override
        public String getActiveFileName() {
            return null;
        }

        /**
         * The {@code RollingPolicy} interface also requires a {@code rollover()}
         * method. For the test we provide a no‑op implementation.
         */
        @Override
        public void rollover() throws RolloverFailure {
            // No‑op for this test
        }

        /**
         * Expose the protected method so the test can invoke it directly.
         */
        void invokeDetermineCompressionMode() {
            determineCompressionMode();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        policy = new TestRollingPolicy();
        // ContextAwareBase requires a non‑null context; the mock satisfies that.
        policy.setContext(mockContext);
    }

    /**
     * Provides the normal (non‑exception) test cases.
     *
     * Each argument consists of:
     * <ul>
     *   <li>the fileNamePatternStr to set</li>
     *   <li>the expected {@link CompressionMode}</li>
     *   <li>a description (used only for readability in the test report)</li>
     * </ul>
     */
    private static Stream<Arguments> provideCompressionModeCases() {
        return Stream.of(Arguments.of("logs/app.log.gz", CompressionMode.GZ, "Ends with .gz → GZ"), Arguments.of("logs/app.log.zip", CompressionMode.ZIP, "Ends with .zip → ZIP"), Arguments.of("logs/app.log", CompressionMode.NONE, "No recognised suffix → NONE"), Arguments.of("", CompressionMode.NONE, "Empty string → NONE"), Arguments.of("logs/app.GZ", CompressionMode.NONE, "Upper‑case .GZ not recognised → NONE"), Arguments.of("logs/app.log.GZ", CompressionMode.NONE, "Upper‑case .GZ in middle → NONE"), Arguments.of("logs/app.log.zip ", CompressionMode.NONE, "Trailing whitespace prevents match → NONE"), Arguments.of("logs/app.log.gz?param=1", CompressionMode.NONE, "Query string after .gz prevents match → NONE"), Arguments.of("logs/app.log.tgz", CompressionMode.NONE, ".tgz not handled → NONE"), Arguments.of("logs/app.log.zip.gz", CompressionMode.GZ, "Ends with .gz despite earlier .zip → GZ"), Arguments.of("logs/.zip", CompressionMode.ZIP, "Pattern consisting only of extension .zip → ZIP"), Arguments.of("logs/.gz", CompressionMode.GZ, "Pattern consisting only of extension .gz → GZ"), Arguments.of("logs/app.log.zip\n", CompressionMode.NONE, "Newline after .zip prevents match → NONE"), Arguments.of(longStringEndingWith(".zip"), CompressionMode.ZIP, "Very long filename ending with .zip → ZIP"));
    }

    /**
     * Helper that builds a very long string (over 1000 characters) ending
     * with the supplied suffix. Used for the “very long filename” test case.
     */
    private static String longStringEndingWith(String suffix) {
        // 1200 characters of 'a' plus the suffix
        StringBuilder sb = new StringBuilder(1200 + suffix.length());
        for (int i = 0; i < 1200; i++) {
            sb.append('a');
        }
        sb.append(suffix);
        return sb.toString();
    }

    @Test
    void determineCompressionMode_setsGz_whenPatternEndsWithGz() {
        // given
        policy.fileNamePatternStr = "logs/app-%d{yyyy-MM-dd}.log.gz";
        // when
        policy.invokeDetermineCompressionMode();
        // then
        assertEquals(CompressionMode.GZ, policy.getCompressionMode(), "Compression mode should be GZ for patterns ending with .gz");
    }

    @Test
    void determineCompressionMode_setsZip_whenPatternEndsWithZip() {
        // given
        policy.fileNamePatternStr = "logs/app-%d{yyyy-MM-dd}.log.zip";
        // when
        policy.invokeDetermineCompressionMode();
        // then
        assertEquals(CompressionMode.ZIP, policy.getCompressionMode(), "Compression mode should be ZIP for patterns ending with .zip");
    }

    @Test
    void determineCompressionMode_setsNone_whenPatternHasNoCompressionExtension() {
        // given
        policy.fileNamePatternStr = "logs/app-%d{yyyy-MM-dd}.log";
        // when
        policy.invokeDetermineCompressionMode();
        // then
        assertEquals(CompressionMode.NONE, policy.getCompressionMode(), "Compression mode should be NONE when no recognised extension is present");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideCompressionModeCases")
    void determineCompressionMode_variousInputs(String pattern, CompressionMode expectedMode, String description) {
        // given
        policy.fileNamePatternStr = pattern;
        // when
        policy.invokeDetermineCompressionMode();
        // then
        assertEquals(expectedMode, policy.getCompressionMode(), () -> "Pattern: \"" + pattern + "\" – expected " + expectedMode);
    }

    /**
     * Verifies that a {@code null} pattern leads to a {@link NullPointerException},
     * because the implementation does not guard against null values.
     */
    @Test
    void determineCompressionMode_throwsNPE_whenPatternIsNull() {
        // given
        policy.fileNamePatternStr = null;
        // when / then
        assertThrows(NullPointerException.class, policy::invokeDetermineCompressionMode, "Calling determineCompressionMode() with a null pattern should throw NullPointerException");
    }
}
