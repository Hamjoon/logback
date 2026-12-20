package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
// added for handling openFile
import java.io.IOException;

@ExtendWith(MockitoExtension.class)
class FileAppender_isAppend_Test {

    /**
     * Instance under test.
     */
    private FileAppender<Object> appender;

    /**
     * Simple concrete subclass that disables real I/O.
     */
    private static class TestableFileAppender extends FileAppender<Object> {

        @Override
        public void start() {
            // No‑op: we only need the side‑effect of setting the started flag,
            // which does not influence the append flag.
        }

        @Override
        public void stop() {
            // No‑op.
        }

        @Override
        public void openFile(String file_name) {
            // No‑op: avoid filesystem interaction.
        }
    }

    /**
     * Represents a single input action for a test case.
     */
    private static class InputAction {

        final String parameter;

        final Object value;

        InputAction(String parameter, Object value) {
            this.parameter = parameter;
            this.value = value;
        }
    }

    /**
     * Encapsulates one test scenario.
     */
    private static class TestScenario {

        final String description;

        final List<InputAction> actions;

        final boolean expected;

        TestScenario(String description, List<InputAction> actions, boolean expected) {
            this.description = description;
            this.actions = actions;
            this.expected = expected;
        }

        @Override
        public String toString() {
            // JUnit displays this in the test name.
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test. No need to start it because
        // {@code isAppend()} does not depend on the appender lifecycle.
        // directly instantiate the testable subclass
        appender = new TestableFileAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the reference to help GC and avoid accidental reuse.
        appender = null;
    }

    /**
     * Scenarios belonging to the first JSON group.
     */
    private static Stream<TestScenario> behaviorGroupProvider() {
        return Stream.of(new TestScenario("Default append flag should be true", Collections.emptyList(), true), new TestScenario("After setAppend(false) → isAppend() must be false", List.of(new InputAction("append", false)), false), new TestScenario("After setAppend(true) on a flag previously false → true", List.of(new InputAction("append", false), new InputAction("appendAgain", true)), true), new TestScenario("Calling start() after setAppend(false) must keep flag false", List.of(new InputAction("append", false), new InputAction("startCalled", true)), false));
    }

    /**
     * Scenarios belonging to the second JSON group.
     */
    private static Stream<TestScenario> additionalBehaviorProvider() {
        return Stream.of(new TestScenario("Explicitly set append true on a new appender → true", List.of(new InputAction("append", true)), true), new TestScenario("Call setAppend(false) twice → still false", List.of(new InputAction("append", false), new InputAction("appendAgain", false)), false), new TestScenario("Call setAppend(true) twice → still true", List.of(new InputAction("append", true), new InputAction("appendAgain", true)), true), new TestScenario("setAppend(false) → start() → stop() → flag stays false", List.of(new InputAction("append", false), new InputAction("startCalled", true), new InputAction("stopCalled", true)), false), new TestScenario("setFile(...) then setAppend(false) → flag false (file name irrelevant)", List.of(new InputAction("fileName", "target/test.log"), new InputAction("append", false)), false), new TestScenario("setAppend(false) → start() → setAppend(true) → flag true", List.of(new InputAction("append", false), new InputAction("startCalled", true), new InputAction("appendAfterStart", true)), true), new TestScenario("setAppend(true) → openFile(...) → flag remains true", List.of(new InputAction("append", true), new InputAction("openFileCalled", true)), true));
    }

    /**
     * Executes a {@link TestScenario} by applying each {@link InputAction}
     * in order and then asserting the result of {@link FileAppender#isAppend()}.
     *
     * @param scenario the scenario to run
     */
    private void executeScenario(TestScenario scenario) {
        // Apply actions in the order they appear in the JSON description.
        for (InputAction action : scenario.actions) {
            switch(action.parameter) {
                case "append":
                case "appendAgain":
                case "appendAfterStart":
                    // All three parameters map to setAppend(boolean)
                    appender.setAppend((Boolean) action.value);
                    break;
                case "startCalled":
                    appender.start();
                    break;
                case "stopCalled":
                    appender.stop();
                    break;
                case "fileName":
                    appender.setFile((String) action.value);
                    break;
                case "openFileCalled":
                    // The real method expects a filename; any dummy name works.
                    try {
                        appender.openFile("dummy.log");
                    } catch (IOException e) {
                        fail("Unexpected IOException while calling openFile: " + e.getMessage());
                    }
                    break;
                default:
                    fail("Unsupported parameter in test data: " + action.parameter);
            }
        }
        // Verify the flag state.
        boolean actual = appender.isAppend();
        assertEquals(scenario.expected, actual, () -> "Unexpected append flag after actions: " + scenario.actions);
    }

    @Test
    @DisplayName("Default append flag should be true")
    void defaultAppendIsTrue() {
        // given – a newly created appender (handled in @BeforeEach)
        // when
        boolean result = appender.isAppend();
        // then
        assertTrue(result, "FileAppender should append by default");
    }

    @Test
    @DisplayName("Setting append to false should be reflected by isAppend()")
    void setAppendToFalse() {
        // given
        appender.setAppend(false);
        // when
        boolean result = appender.isAppend();
        // then
        assertFalse(result, "FileAppender should report false after setAppend(false)");
    }

    @Test
    @DisplayName("Setting append to true should be reflected by isAppend()")
    void setAppendToTrue() {
        // given
        appender.setAppend(true);
        // when
        boolean result = appender.isAppend();
        // then
        assertTrue(result, "FileAppender should report true after setAppend(true)");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("behaviorGroupProvider")
    void testBehaviorGroup(TestScenario scenario) {
        executeScenario(scenario);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("additionalBehaviorProvider")
    void testAdditionalBehaviorGroup(TestScenario scenario) {
        executeScenario(scenario);
    }
}
