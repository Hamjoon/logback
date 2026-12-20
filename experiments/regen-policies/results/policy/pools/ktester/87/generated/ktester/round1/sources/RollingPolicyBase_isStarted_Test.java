package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
// <-- added
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
class RollingPolicyBase_isStarted_Test {

    /**
     * Minimal concrete subclass of {@link RollingPolicyBase} that provides
     * simple implementations for the abstract contract.  The {@code start()}
     * method respects the presence of {@code fileNamePatternStr} – this is
     * sufficient for the behaviour exercised by the test cases.
     */
    static class TestRollingPolicy extends RollingPolicyBase {

        @Override
        public void start() {
            // Real Logback policies start only when a file name pattern is set.
            if (fileNamePatternStr != null && !fileNamePatternStr.isEmpty()) {
                setStarted(true);
            }
        }

        @Override
        public void stop() {
            setStarted(false);
        }

        /* ----------------------------------------------------------------- */
        /* Boiler‑plate implementations required by the RollingPolicy API   */
        /* ----------------------------------------------------------------- */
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
        public void setFileNamePattern(String fnp) {
            this.fileNamePatternStr = fnp;
        }

        @Override
        public void setParent(FileAppender<?> appender) {
            // No‑op for testing
        }

        @Override
        protected void determineCompressionMode() {
            // No‑op for testing
        }

        // The RollingPolicy interface also requires getActiveFileName()
        @Override
        public String getActiveFileName() {
            // not needed for these tests
            return null;
        }

        // The RollingPolicy interface requires a rollover() method.
        @Override
        public void rollover() {
            // No‑op for testing
        }

        /* ----------------------------------------------------------------- */
        /* Reflection helper to manipulate the private 'started' field       */
        /* ----------------------------------------------------------------- */
        private void setStarted(boolean value) {
            try {
                Field f = RollingPolicyBase.class.getDeclaredField("started");
                f.setAccessible(true);
                f.set(this, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    /* --------------------------------------------------------------------- */
    static Stream<Arguments> behaviorCases() {
        return Stream.of(// 1. freshly instantiated – not started
        Arguments.of("default", (Runnable) () -> {
            // nothing to do
        }, false), // 2. start after proper configuration
        Arguments.of("startWithPattern", (Runnable) () -> {
            // pattern will be set by the test method
        }, true), // 3. stop after a successful start
        Arguments.of("stopAfterStart", (Runnable) () -> {
            // start + stop will be performed by the test method
        }, false), // 4. stop without ever having started
        Arguments.of("stopWithoutStart", (Runnable) () -> {
            // only stop will be called
        }, false));
    }

    /* --------------------------------------------------------------------- */
    static Stream<Arguments> edgeCases() {
        return Stream.of(// 1. start without configuring fileNamePattern -> false
        Arguments.of("startWithoutPattern", (Consumer<TestRollingPolicy>) p -> {
            p.start();
        }, false), // 2. idempotent start (already started) -> true
        Arguments.of("idempotentStart", (Consumer<TestRollingPolicy>) p -> {
            p.setFileNamePattern("log-%d{yyyy-MM-dd}.txt");
            p.start();
            p.start();
        }, true), // 3. start after stop -> true
        Arguments.of("restartAfterStop", (Consumer<TestRollingPolicy>) p -> {
            p.setFileNamePattern("log-%d{yyyy-MM-dd}.txt");
            p.start();
            p.stop();
            p.start();
        }, true), // 4. double stop after a start‑stop sequence -> false
        Arguments.of("doubleStop", (Consumer<TestRollingPolicy>) p -> {
            p.setFileNamePattern("log-%d{yyyy-MM-dd}.txt");
            p.start();
            p.stop();
            p.stop();
        }, false), // 5. stop never started (missing configuration) -> false
        Arguments.of("stopNeverStartedMissingConfig", (Consumer<TestRollingPolicy>) p -> {
            p.stop();
        }, false), // 6. fail first start, configure later, start again -> true
        Arguments.of("recoverAfterFailedStart", (Consumer<TestRollingPolicy>) p -> {
            p.start();
            p.setFileNamePattern("log-%d{yyyy-MM-dd}.txt");
            p.start();
        }, true));
    }

    /**
     * Verifies that a freshly created {@link RollingPolicyBase} (via a mock that
     * calls real methods) reports {@code false} for {@link RollingPolicyBase#isStarted()}
     * because the internal {@code started} flag is initialised to {@code false}.
     */
    @Test
    void isStartedReturnsFalseByDefault() {
        // GIVEN – a mock of the abstract class that delegates real calls to concrete methods
        RollingPolicyBase policy = mock(RollingPolicyBase.class, CALLS_REAL_METHODS);
        // WHEN – we query the started state
        boolean started = policy.isStarted();
        // THEN – the result must be false
        assertFalse(started, "A newly created RollingPolicyBase should not be started");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("behaviorCases")
    void testIsStartedBehavior(String caseName, Runnable setup, boolean expected) {
        TestRollingPolicy policy = new TestRollingPolicy();
        // Apply case‑specific preparation
        switch(caseName) {
            case "default":
                // nothing
                break;
            case "startWithPattern":
                policy.setFileNamePattern("log-%d{yyyy-MM-dd}.txt");
                policy.start();
                break;
            case "stopAfterStart":
                policy.setFileNamePattern("log-%d{yyyy-MM-dd}.txt");
                policy.start();
                policy.stop();
                break;
            case "stopWithoutStart":
                policy.stop();
                break;
            default:
                throw new IllegalArgumentException("Unexpected case: " + caseName);
        }
        // Verify the started flag matches expectation
        assertEquals(expected, policy.isStarted(), "isStarted() should be " + expected + " for case '" + caseName + "'");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("edgeCases")
    void testIsStartedEdgeCases(String caseName, Consumer<TestRollingPolicy> actions, boolean expected) {
        TestRollingPolicy policy = new TestRollingPolicy();
        // Execute the actions defined for the case
        actions.accept(policy);
        // Verify final state
        assertEquals(expected, policy.isStarted(), "Edge case '" + caseName + "' expected isStarted() == " + expected);
    }
}
