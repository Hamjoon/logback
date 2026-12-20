package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_isNeverBlock_Test {

    private static Context context;

    private AsyncAppenderBase<Integer> asyncAppender;

    /* --------------------------------------------------------------
     *  detachAndStopAllAppenders() must not affect neverBlock
     * -------------------------------------------------------------- */
    @Mock
    private Appender<Integer> // injected by MockitoExtension
    mockAppender;

    /**
     * Simple DTO used by the parameterized test {@link #repeatedAssignmentsAreIdempotent}.
     */
    private static class AssignmentScenario {

        final boolean[] values;

        final boolean expected;

        final String description;

        // Single‑value constructor (convenient for true→true or false→false cases)
        AssignmentScenario(boolean setValue, boolean expected, String description) {
            this.values = new boolean[] { setValue };
            this.expected = expected;
            this.description = description;
        }

        // Multi‑value constructor (e.g., true, false, true)
        AssignmentScenario(boolean[] values, boolean expected, String description) {
            this.values = values;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Context and AsyncAppenderBase for each test.
        context = new ContextBase();
        asyncAppender = new AsyncAppenderBase<>();
        asyncAppender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid thread leaks.
        if (asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for repeated assignments (idempotence)
     * -------------------------------------------------------------- */
    private static Stream<AssignmentScenario> assignmentScenarios() {
        return Stream.of(// true → true (multiple calls)
        new AssignmentScenario(true, true, "Calling setNeverBlock(true) multiple times should keep neverBlock true"), // false → false (multiple calls)
        new AssignmentScenario(false, false, "Calling setNeverBlock(false) multiple times should keep neverBlock false"), // true → false → true (flip back)
        new AssignmentScenario(new boolean[] { true, false, true }, true, "Flipping the flag true→false→true should result in true"), // false → true → false (flip back)
        new AssignmentScenario(new boolean[] { false, true, false }, false, "Flipping the flag false→true→false should result in false"));
    }

    @Test
    void defaultNeverBlockIsFalse() {
        // By default the flag should be false.
        assertFalse(asyncAppender.isNeverBlock(), "AsyncAppenderBase should have neverBlock == false by default");
    }

    @Test
    void setNeverBlockTrueIsReflected() {
        asyncAppender.setNeverBlock(true);
        assertTrue(asyncAppender.isNeverBlock(), "AsyncAppenderBase should report neverBlock == true after setting it to true");
    }

    @Test
    void setNeverBlockFalseIsReflected() {
        // First set to true, then back to false to ensure the setter works both ways.
        asyncAppender.setNeverBlock(true);
        assertTrue(asyncAppender.isNeverBlock(), "Pre‑condition failed: flag should be true");
        asyncAppender.setNeverBlock(false);
        assertFalse(asyncAppender.isNeverBlock(), "AsyncAppenderBase should report neverBlock == false after setting it to false");
    }

    @Test
    void neverBlockFlagRetainedAfterStartAndStop() {
        asyncAppender.setNeverBlock(true);
        asyncAppender.start();
        assertTrue(asyncAppender.isNeverBlock(), "Flag should remain true after start()");
        asyncAppender.stop();
        assertTrue(asyncAppender.isNeverBlock(), "Flag should remain true after stop()");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("assignmentScenarios")
    void repeatedAssignmentsAreIdempotent(AssignmentScenario scenario) {
        // Apply the series of setNeverBlock calls described by the scenario.
        for (boolean value : scenario.values) {
            asyncAppender.setNeverBlock(value);
        }
        assertEquals(scenario.expected, asyncAppender.isNeverBlock(), scenario.description);
    }

    /* --------------------------------------------------------------
     *  Lifecycle persistence tests (start/stop)
     * -------------------------------------------------------------- */
    @Test
    void flagPersistsThroughStartAndStopWhenInitiallyTrue() {
        asyncAppender.setNeverBlock(true);
        asyncAppender.start();
        asyncAppender.stop();
        assertTrue(asyncAppender.isNeverBlock(), "Flag should stay true after start() and stop()");
    }

    @Test
    void flagPersistsThroughStartAndStopWhenInitiallyFalse() {
        asyncAppender.setNeverBlock(false);
        asyncAppender.start();
        asyncAppender.stop();
        assertFalse(asyncAppender.isNeverBlock(), "Flag should stay false after start() and stop()");
    }

    @Test
    void neverBlockUnaffectedByDetachAndStopAllAppenders() {
        // Attach a mock appender so that detachAndStopAllAppenders() has work to do.
        asyncAppender.addAppender(mockAppender);
        // Verify the appender is indeed attached.
        assertTrue(asyncAppender.isAttached(mockAppender));
        // Set the flag to true, then invoke the detaching method.
        asyncAppender.setNeverBlock(true);
        asyncAppender.detachAndStopAllAppenders();
        // The flag must remain unchanged.
        assertTrue(asyncAppender.isNeverBlock(), "neverBlock flag must remain true after detachAndStopAllAppenders()");
        // Also verify that the mock appender's stop() method was called exactly once.
        verify(mockAppender, times(1)).stop();
    }
}