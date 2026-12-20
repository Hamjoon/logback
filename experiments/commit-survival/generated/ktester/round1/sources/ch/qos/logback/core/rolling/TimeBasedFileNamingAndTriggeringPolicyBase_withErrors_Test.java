package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
// allows non‑static @MethodSource methods
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TimeBasedFileNamingAndTriggeringPolicyBase_withErrors_Test {

    private static Context context;

    private TimeBasedRollingPolicy<Object> tbrp;

    private TestPolicy policy;

    /**
     * Minimal concrete implementation that exposes {@code withErrors()}.
     */
    static class TestPolicy extends DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> {

        /**
         * Public wrapper so the protected method can be exercised from the test.
         */
        void triggerWithErrors() {
            super.withErrors();
        }
        // No further overrides are required for this test.
    }

    /**
     * Helper data holder for parameterised tests.
     */
    private static class FlagScenario {

        final String description;

        // actions performed before the assertion
        final Runnable setup;

        // expected value of isErrorFree()
        final boolean expected;

        FlagScenario(String description, Runnable setup, boolean expected) {
            this.description = description;
            this.setup = setup;
            this.expected = expected;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Logback context for each test.
        context = new ContextBase();
        // Real TimeBasedRollingPolicy – we need it because the start() logic
        // inspects the file‑name pattern stored in it.
        tbrp = new TimeBasedRollingPolicy<>();
        tbrp.setContext(context);
        // Our concrete policy under test.
        policy = new TestPolicy();
        policy.setContext(context);
        policy.setTimeBasedRollingPolicy(tbrp);
        // Wire the two together as Logback does.
        tbrp.setTimeBasedFileNamingAndTriggeringPolicy(policy);
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the policy to release any resources (e.g., archive remover).
        if (policy != null && policy.isStarted()) {
            policy.stop();
        }
        if (tbrp != null && tbrp.isStarted()) {
            tbrp.stop();
        }
    }

    /**
     * Supplies the scenarios for the "Error flag behavior" group.
     */
//     private static Stream<FlagScenario> errorFlagBehaviorScenarios() {
//         return Stream.of(// 1. freshly created policy – should be error‑free
//         new FlagScenario("New instance reports errorFree = true", () -> {
//         }, true), // 2. after a single withErrors() call – should be false
//         new FlagScenario("Single withErrors() call flips flag to false", () -> policy.triggerWithErrors(), false), // 3. after multiple withErrors() calls – flag stays false (idempotent)
//         new FlagScenario("Multiple withErrors() calls keep flag false", () -> {
//             policy.triggerWithErrors();
//             policy.triggerWithErrors();
//             policy.triggerWithErrors();
//         }, false), // 4. calling an unrelated public method does NOT reset the flag
//         new FlagScenario("Calling getCurrentTime() does not change flag (remains true)", () -> {
//             // just invoke; ignore result
//             policy.getCurrentTime();
//         }, true));
//     }

    /**
     * Supplies scenarios for the lifecycle‑persistence group.
     */
//     private static Stream<FlagScenario> lifecyclePersistenceScenarios() {
//         return Stream.of(// 1. invoke withErrors() before start(), then start()
//         new FlagScenario("withErrors() before start() – flag stays false after start", () -> {
//             // set error flag
//             policy.triggerWithErrors();
//             // Use a *valid* pattern so that start() itself does not call withErrors().
//             tbrp.setFileNamePattern("log-%d{yyyy-MM-dd}.%i.log");
//             // start the rolling policy (and indirectly the naming policy)
//             tbrp.start();
//         }, false), // 2. start() first, then invoke withErrors()
//         new FlagScenario("withErrors() after start() – flag becomes false", () -> {
//             // Valid pattern – start should succeed without errors.
//             tbrp.setFileNamePattern("log-%d{yyyy-MM-dd}.%i.log");
//             tbrp.start();
//             // Now introduce an error.
//             policy.triggerWithErrors();
//         }, false));
//     }

    /**
     * Direct invocation of the protected method should set {@code errorFree} to false.
     */
    @Test
    void withErrors_directInvocation_setsErrorFreeFalse() {
        assertTrue(policy.isErrorFree(), "Policy should start in an error‑free state");
        policy.triggerWithErrors();
        assertFalse(policy.isErrorFree(), "Policy must report not error‑free after withErrors()");
    }

    /**
     * Starting the policy with an invalid file‑name pattern (no date token) causes
     * {@code withErrors()} to be called internally, which should also flip the flag.
     */
    @Test
    void withErrors_invokedDuringStart_whenPatternLacksDateToken() {
        // A pattern without a %d token – the start() implementation will detect this,
        // call withErrors() and then throw an IllegalStateException.
        tbrp.setFileNamePattern("invalid-pattern-no-date-token.log");
        assertThrows(IllegalStateException.class, () -> tbrp.start(), "Expected start() to fail due to missing DateToken");
        // The policy should now be marked as not error‑free.
        assertFalse(policy.isErrorFree(), "Policy must be marked as having errors when the file name pattern lacks a date token");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("errorFlagBehaviorScenarios")
    void errorFlagBehavior_tests(FlagScenario scenario) {
        // Act – perform the scenario‑specific setup.
        scenario.setup.run();
        // Assert – verify the error‑free flag matches the expectation.
        assertEquals(scenario.expected, policy.isErrorFree(), "Unexpected errorFree state for scenario: " + scenario.description);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("lifecyclePersistenceScenarios")
    void lifecyclePersistence_tests(FlagScenario scenario) {
        // Act – run the scenario‑specific actions.
        scenario.setup.run();
        // Assert – the flag must match the expected value.
        assertEquals(scenario.expected, policy.isErrorFree(), "Lifecycle persistence test failed for scenario: " + scenario.description);
    }
}