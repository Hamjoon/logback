package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class RollingPolicyBase_determineCompressionMode_Test {

    private TestRollingPolicy policy;

    /**
     * Simple concrete subclass used only for testing.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        /**
         * Captured info message from {@code addInfo}.
         */
        private String lastInfoMessage;

        /**
         * Exposes the protected {@code determineCompressionMode()} method.
         */
        void invokeDetermineCompressionMode() {
            super.determineCompressionMode();
        }

        /**
         * Allows the test to set the file‑name pattern string directly.
         */
        void setFileNamePatternStr(String pattern) {
            this.fileNamePatternStr = pattern;
        }

        /**
         * Returns the captured info message (for verification).
         */
        String getLastInfoMessage() {
            return lastInfoMessage;
        }

        /**
         * Overrides {@code addInfo} to store the message instead of delegating to a real Context.
         */
        @Override
        public void addInfo(String msg) {
            this.lastInfoMessage = msg;
        }

        /* The remaining abstract methods are not needed for these tests. */
        @Override
        public CompressionMode getCompressionMode() {
            return compressionMode;
        }

        @Override
        public String getFileNamePattern() {
            return null;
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
            /* no‑op */
        }

        @Override
        public void setParent(ch.qos.logback.core.FileAppender<?> appender) {
            /* no‑op */
        }

        @Override
        public void start() {
            /* no‑op */
        }

        @Override
        public void stop() {
            /* no‑op */
        }

        @Override
        public String getActiveFileName() {
            return null;
        }

        /**
         * The {@code RollingPolicy} interface requires a {@code rollover()} method.
         * For the purposes of these unit tests the method does nothing.
         */
        @Override
        public void rollover() throws RolloverFailure {
            // no‑op – not needed for compression‑mode tests
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        policy = new TestRollingPolicy();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        policy = null;
    }

    /**
     * Provides all test cases for {@code determineCompressionMode()}.
     *
     * <p>
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>the file‑name pattern string (may be {@code null})</li>
     *   <li>the expected {@link CompressionMode} (null when an exception is expected)</li>
     *   <li>the expected info message (null when an exception is expected)</li>
     *   <li>the expected exception type (or {@code null} if no exception)</li>
     * </ul>
     * </p>
     */
    private static Stream<Arguments> providePatterns() {
        return Stream.of(// .gz suffix (lower‑case)
        Arguments.of("logs/app-%d{yyyy-MM-dd}.log.gz", CompressionMode.GZ, "Will use gz compression", null), // .zip suffix (lower‑case)
        Arguments.of("logs/app-%d{yyyy-MM-dd}.log.zip", CompressionMode.ZIP, "Will use zip compression", null), // No known suffix
        Arguments.of("logs/app-%d{yyyy-MM-dd}.log", CompressionMode.NONE, "No compression will be used", null), // Null pattern – should propagate NPE
        Arguments.of(null, null, null, NullPointerException.class), // Upper‑case suffix – endsWith is case‑sensitive, so NONE
        Arguments.of("logs/app-%d{yyyy-MM-dd}.log.GZ", CompressionMode.NONE, "No compression will be used", null), // Empty string – also NONE
        Arguments.of("", CompressionMode.NONE, "No compression will be used", null), // Mixed suffixes – final ".zip" wins
        Arguments.of("logs/app-%d{yyyy-MM-dd}.log.gz.zip", CompressionMode.ZIP, "Will use zip compression", null), // Mixed suffixes – final ".gz" wins
        Arguments.of("logs/app-%d{yyyy-MM-dd}.log.zip.gz", CompressionMode.GZ, "Will use gz compression", null), // Pattern consisting only of the suffix ".gz"
        Arguments.of(".gz", CompressionMode.GZ, "Will use gz compression", null), // Pattern consisting only of the suffix ".zip"
        Arguments.of(".zip", CompressionMode.ZIP, "Will use zip compression", null));
    }

    @Test
    void whenPatternEndsWithGz_thenCompressionModeIsGz_andInfoMessageIsCorrect() {
        // given
        policy.setFileNamePatternStr("logs/app-%d{yyyy-MM-dd}.gz");
        // when
        policy.invokeDetermineCompressionMode();
        // then
        assertEquals(CompressionMode.GZ, policy.getCompressionMode(), "Compression mode should be GZ for patterns ending with .gz");
        assertEquals("Will use gz compression", policy.getLastInfoMessage(), "Info message should indicate gz compression");
    }

    @Test
    void whenPatternEndsWithZip_thenCompressionModeIsZip_andInfoMessageIsCorrect() {
        // given
        policy.setFileNamePatternStr("logs/app-%d{yyyy-MM-dd}.zip");
        // when
        policy.invokeDetermineCompressionMode();
        // then
        assertEquals(CompressionMode.ZIP, policy.getCompressionMode(), "Compression mode should be ZIP for patterns ending with .zip");
        assertEquals("Will use zip compression", policy.getLastInfoMessage(), "Info message should indicate zip compression");
    }

    @Test
    void whenPatternHasNoCompressionExtension_thenCompressionModeIsNone_andInfoMessageIsCorrect() {
        // given
        policy.setFileNamePatternStr("logs/app-%d{yyyy-MM-dd}.log");
        // when
        policy.invokeDetermineCompressionMode();
        // then
        assertEquals(CompressionMode.NONE, policy.getCompressionMode(), "Compression mode should be NONE when no compression extension is present");
        assertEquals("No compression will be used", policy.getLastInfoMessage(), "Info message should indicate no compression");
    }

    /**
     * Executes {@code determineCompressionMode()} for each supplied pattern and
     * verifies the resulting {@link CompressionMode}, the logged info message,
     * or the expected exception.
     */
    @ParameterizedTest(name = "[{index}] pattern=''{0}'' => expectedMode={1}")
    @MethodSource("providePatterns")
    void testDetermineCompressionMode(String pattern, CompressionMode expectedMode, String expectedMessage, Class<? extends Throwable> expectedException) {
        if (expectedException != null) {
            // When a null pattern is supplied we expect a NullPointerException.
            assertThrows(expectedException, () -> {
                policy.setFileNamePatternStr(pattern);
                policy.invokeDetermineCompressionMode();
            });
        } else {
            // Normal flow – set the pattern, invoke the method and verify outcomes.
            policy.setFileNamePatternStr(pattern);
            policy.invokeDetermineCompressionMode();
            assertEquals(expectedMode, policy.getCompressionMode(), "Compression mode mismatch for pattern: " + pattern);
            assertEquals(expectedMessage, policy.getLastInfoMessage(), "Info message mismatch for pattern: " + pattern);
        }
    }
}
