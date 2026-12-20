package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class RollingPolicyBase_start_Test {

    /**
     * The policy instance used in each test.
     */
    private RollingPolicyBase policy;

    /**
     * A minimal concrete subclass of {@link RollingPolicyBase}.  All abstract
     * methods required by {@link RollingPolicy} are implemented as no‑ops or
     * simple return values because the {@code start()} method under test does
     * not interact with them.
     *
     * <p>The {@code stop()} method is overridden to reset the private
     * {@code started} flag via reflection, enabling the {@code start() after
     * stop()} test case.</p>
     */
    private static class MinimalRollingPolicy extends RollingPolicyBase {

        @Override
        public CompressionMode getCompressionMode() {
            return CompressionMode.NONE;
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
        public void setFileNamePattern(String fnp) {
            // no‑op for the test
        }

        @Override
        public void setParent(FileAppender<?> appender) {
            // no‑op for the test
        }

        @Override
        public String getActiveFileName() {
            // not needed for the tests; return null
            return null;
        }

        @Override
        public void rollover() {
            // no‑op for the test – RollingPolicy requires this method
        }

        @Override
        public void stop() {
            // Reset the private 'started' flag so that start() can be called again.
            try {
                Field startedField = RollingPolicyBase.class.getDeclaredField("started");
                startedField.setAccessible(true);
                startedField.setBoolean(this, false);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException("Failed to reset started flag via reflection", e);
            }
        }
        // The protected method {@code determineCompressionMode()} is inherited
        // unchanged (empty implementation) – no action required for these tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh concrete instance before each test.
        policy = new MinimalRollingPolicy();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        policy = null;
    }

    /**
     * Utility to read a private or protected field from the {@code policy}
     * instance via reflection.
     *
     * @param name  field name
     * @param type  expected type of the field
     * @param <T>   generic type
     * @return the field value
     * @throws Exception if reflection fails
     */
    private <T> T getField(String name, Class<T> type) throws Exception {
        Field f = RollingPolicyBase.class.getDeclaredField(name);
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        T value = (T) f.get(policy);
        return value;
    }

    @Test
    void start_setsStartedFlagToTrue() {
        // GIVEN – a freshly created policy (started flag is false by default)
        assertFalse(policy.isStarted(), "Policy should not be started before calling start()");
        // WHEN – the start method is invoked
        policy.start();
        // THEN – the started flag becomes true
        assertTrue(policy.isStarted(), "Policy should be marked as started after calling start()");
    }

    @Test
    void start_isIdempotent() {
        // GIVEN – start has already been called once
        policy.start();
        assertTrue(policy.isStarted(), "Policy must be started after first call");
        // WHEN – start is called again
        policy.start();
        // THEN – the started flag remains true and no exception is thrown
        assertTrue(policy.isStarted(), "Policy should stay started after subsequent start() calls");
    }

    @Test
    void start_doesNotModifyOtherFields() throws Exception {
        // Capture the initial state of all fields that should stay untouched.
        CompressionMode initialCompressionMode = getField("compressionMode", CompressionMode.class);
        FileNamePattern initialFileNamePattern = getField("fileNamePattern", FileNamePattern.class);
        String initialFileNamePatternStr = getField("fileNamePatternStr", String.class);
        FileNamePattern initialZipEntryFileNamePattern = getField("zipEntryFileNamePattern", FileNamePattern.class);
        // WHEN – start is invoked
        policy.start();
        // THEN – none of the captured fields have changed.
        assertSame(initialCompressionMode, getField("compressionMode", CompressionMode.class), "compressionMode must remain unchanged after start()");
        assertSame(initialFileNamePattern, getField("fileNamePattern", FileNamePattern.class), "fileNamePattern must remain unchanged after start()");
        assertEquals(initialFileNamePatternStr, getField("fileNamePatternStr", String.class), "fileNamePatternStr must remain unchanged after start()");
        assertSame(initialZipEntryFileNamePattern, getField("zipEntryFileNamePattern", FileNamePattern.class), "zipEntryFileNamePattern must remain unchanged after start()");
    }

    @Test
    void start_afterStop_setsStartedFlagToTrueAgain() throws Exception {
        // GIVEN – the policy is started, then stopped (stop resets the flag)
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started before stop()");
        // our MinimalRollingPolicy's stop resets the flag via reflection
        policy.stop();
        assertFalse(policy.isStarted(), "Policy should not be started after stop()");
        // WHEN – start is called again
        policy.start();
        // THEN – the policy is started again
        assertTrue(policy.isStarted(), "Policy should be marked as started after start() following a stop()");
    }
}
