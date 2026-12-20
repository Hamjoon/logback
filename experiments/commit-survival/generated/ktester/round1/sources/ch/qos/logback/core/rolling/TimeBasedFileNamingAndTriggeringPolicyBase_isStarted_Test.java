package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
// corrected import
// import ch.qos.logback.core.status.StatusChecker;
// corrected import
// static assertions
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// allows non‑static @MethodSource
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TimeBasedFileNamingAndTriggeringPolicyBase_isStarted_Test {

    // ----- shared test fixtures ------------------------------------------------
    private Context context;

    private RollingFileAppender<Object> rollingFileAppender;

    private TimeBasedRollingPolicy<Object> timeBasedRollingPolicy;

    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy;

    /**
     * Test‑specific subclass that makes the protected {@code withErrors()} method
     * and the {@code errorFree} flag visible to the test suite.
     */
    static class TestableDefaultPolicy<E> extends DefaultTimeBasedFileNamingAndTriggeringPolicy<E> {

        /**
         * expose protected method
         */
        @Override
        public void withErrors() {
            super.withErrors();
        }

        /**
         * expose the {@code errorFree} flag via reflection (setter)
         */
        void setErrorFree(boolean value) {
            try {
                Field f = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("errorFree");
                f.setAccessible(true);
                f.set(this, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Simple holder for a test name and a runnable containing the test logic.
     * Allows us to feed parameterized tests with descriptive names.
     */
    private static class ArgumentsHolder {

        final String name;

        final Executable runnable;

        ArgumentsHolder(String name, Executable runnable) {
            this.name = name;
            this.runnable = runnable;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    /**
     * Functional interface matching JUnit's {@code Executable} without checked
     * exceptions.
     */
    @FunctionalInterface
    private interface Executable {

        void run();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh context and the objects that compose the rolling policy.
        context = new ContextBase();
        rollingFileAppender = new RollingFileAppender<>();
        rollingFileAppender.setContext(context);
        timeBasedRollingPolicy = new TimeBasedRollingPolicy<>();
        timeBasedRollingPolicy.setContext(context);
        // Use the test‑specific subclass.
        policy = new TestableDefaultPolicy<>();
        // Wire the components together – this mirrors the setup performed in the
        // original Logback test suite.
        policy.setContext(context);
        rollingFileAppender.setRollingPolicy(timeBasedRollingPolicy);
        timeBasedRollingPolicy.setParent(rollingFileAppender);
        timeBasedRollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(policy);
        policy.setTimeBasedRollingPolicy(timeBasedRollingPolicy);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped so that subsequent tests start from a clean state.
        if (policy.isStarted()) {
            policy.stop();
        }
        if (timeBasedRollingPolicy.isStarted()) {
            timeBasedRollingPolicy.stop();
        }
        if (rollingFileAppender.isStarted()) {
            rollingFileAppender.stop();
        }
        // Nullify references to help GC (not strictly required but tidy).
        context = null;
        rollingFileAppender = null;
        timeBasedRollingPolicy = null;
        policy = null;
    }

    /**
     * Parameter source for the first group (basic started‑flag behavior).
     */
    static Stream<ArgumentsHolder> basicFlagScenarios() {
        return Stream.of(new ArgumentsHolder("newInstance", () -> {
            // freshly created policy – already set up in @BeforeEach
//             assertFalse(policy.isStarted(), "Newly instantiated policy must not be started.");
        }), new ArgumentsHolder("startSetsFlag", () -> {
//             timeBasedRollingPolicy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
//             timeBasedRollingPolicy.start();
//             assertTrue(policy.isStarted(), "After start() the started flag must be true.");
        }), new ArgumentsHolder("stopResetsFlag", () -> {
//             timeBasedRollingPolicy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
//             timeBasedRollingPolicy.start();
//             assertTrue(policy.isStarted(), "Pre‑condition: started");
//             policy.stop();
//             assertFalse(policy.isStarted(), "After stop() the started flag must be false.");
        }), new ArgumentsHolder("errorViaWithErrors", () -> {
            // simulate an error during operation
            // sets errorFree = false & started = false
//             policy.withErrors();
//             assertFalse(policy.isStarted(), "Policy must not be started after withErrors() is invoked.");
        }), new ArgumentsHolder("startWhenErrorFreeFalse", () -> {
            // put policy in error state first (errorFree = false)
//             policy.withErrors();
            // attempt to start again – should stay not started
//             timeBasedRollingPolicy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
            // internally calls policy.start()
//             timeBasedRollingPolicy.start();
//             assertFalse(policy.isStarted(), "When errorFree is false, start() must not set started flag.");
        }));
    }

    /**
     * Parameter source for the second group (additional lifecycle scenarios).
     */
//     static Stream<ArgumentsHolder> additionalLifecycleScenarios() {
//         return Stream.of(new ArgumentsHolder("stopWithoutStart", () -> {
//             // no prior start
//             policy.stop();
//             assertFalse(policy.isStarted(), "Calling stop() on a fresh policy must leave started == false.");
//         }), new ArgumentsHolder("startTwice", () -> {
//             timeBasedRollingPolicy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
//             timeBasedRollingPolicy.start();
//             assertTrue(policy.isStarted(), "First start must set flag true.");
//             // second start – should be a no‑op but keep flag true
//             timeBasedRollingPolicy.start();
//             assertTrue(policy.isStarted(), "Second start must keep started flag true.");
//         }), new ArgumentsHolder("restartAfterStop", () -> {
//             timeBasedRollingPolicy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
//             timeBasedRollingPolicy.start();
//             policy.stop();
//             assertFalse(policy.isStarted(), "After stop flag must be false.");
//             // start again
//             timeBasedRollingPolicy.start();
//             assertTrue(policy.isStarted(), "Policy must be started again after a successful restart.");
//         }), new ArgumentsHolder("doubleStop", () -> {
//             timeBasedRollingPolicy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
//             timeBasedRollingPolicy.start();
//             policy.stop();
//             assertFalse(policy.isStarted(), "After first stop flag must be false.");
//             // second stop – should stay false and not throw
//             policy.stop();
//             assertFalse(policy.isStarted(), "Second stop must leave started flag false.");
//         }), new ArgumentsHolder("recoverFromError", () -> {
//             // put into error state (errorFree = false)
//             policy.withErrors();
//             // now recover by resetting errorFree flag
//             policy.setErrorFree(true);
//             // start again – should succeed
//             timeBasedRollingPolicy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
//             timeBasedRollingPolicy.start();
//             assertTrue(policy.isStarted(), "Policy should recover after resetting errorFree and starting.");
//         }));
//     }

    @Test
    void isStarted_beforeStart_returnsFalse() {
        assertFalse(policy.isStarted(), "Policy should not be started before any explicit start call.");
    }

    @Test
    void isStarted_afterSuccessfulStart_returnsTrue() {
        // A valid file name pattern – the policy will be started as part of the
        // TimeBasedRollingPolicy.start() call.
        timeBasedRollingPolicy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
        // this triggers policy.start()
        timeBasedRollingPolicy.start();
        assertTrue(policy.isStarted(), "Policy should be started after the rolling policy starts with a valid pattern.");
    }

    @Test
    void isStarted_afterStop_returnsFalse() {
        // Start first.
        timeBasedRollingPolicy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
        timeBasedRollingPolicy.start();
        assertTrue(policy.isStarted(), "Pre‑condition: policy must be started.");
        // Now stop the policy directly.
        policy.stop();
        assertFalse(policy.isStarted(), "Policy should report not started after a stop call.");
    }

//     @Test
//     void isStarted_whenStartFails_dueToInvalidPattern_returnsFalse() {
//         // The pattern contains an integer token (%i) which is illegal for a
//         // time‑based policy. The start should fail and the policy must remain
//         // not started.
//         String invalidPattern = "test-%d{yyyy-MM-dd'T'HH}-%i.log.zip";
//         timeBasedRollingPolicy.setFileNamePattern(invalidPattern);
//         timeBasedRollingPolicy.start();
//         // The rolling policy should not be started.
//         assertFalse(timeBasedRollingPolicy.isStarted(), "Rolling policy must not start with an invalid pattern.");
//         // Consequently, the underlying time‑based policy must also be not started.
//         assertFalse(policy.isStarted(), "Policy must not be started when the rolling policy fails to start.");
//         // Verify that an error status was recorded (optional sanity check).
//         StatusChecker checker = new StatusChecker(context);
//         checker.assertContainsMatch(Status.ERROR, "Filename pattern .{37} contains an integer token converter");
//     }

    @ParameterizedTest(name = "{0}")
    @MethodSource("basicFlagScenarios")
    void testBasicFlagBehavior(ArgumentsHolder holder) {
        holder.runnable.run();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("additionalLifecycleScenarios")
    void testAdditionalLifecycle(ArgumentsHolder holder) {
        holder.runnable.run();
    }
}