package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_setDiscardingThreshold_Test {

    // matches AsyncAppenderBase.UNDEFINED
    private static final int UNDEFINED = -1;

    private AsyncAppenderBase<Integer> asyncAppender;

    private ContextBase context;

    /**
     * Represents a single input parameter for a test case.
     */
    private static final class Input {

        // e.g. "discardingThreshold" or "queueSize"
        final String parameter;

        final int value;

        Input(String parameter, int value) {
            this.parameter = parameter;
            this.value = value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        asyncAppender = new AsyncAppenderBase<>();
        asyncAppender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the worker thread is terminated to avoid interference with other tests.
        if (asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
    }

    /**
     * Supplies all scenarios described in the JSON document.
     *
     * Each {@link Arguments} instance contains:
     * <ol>
     *   <li>a human‑readable description (used only for test reporting),</li>
     *   <li>a {@code List<Input>} describing the sequence of method calls,</li>
     *   <li>the expected value returned by {@code getDiscardingThreshold()} after the sequence.</li>
     * </ol>
     */
    private static Stream<Arguments> discardingThresholdScenarios() {
        return Stream.of(// ----------- setDiscardingThreshold functionality ----------
        Arguments.of("UNDEFINED (-1) stored correctly", List.of(new Input("discardingThreshold", -1)), -1), Arguments.of("Zero threshold stored correctly", List.of(new Input("discardingThreshold", 0)), 0), Arguments.of("Typical positive threshold (10) stored correctly", List.of(new Input("discardingThreshold", 10)), 10), Arguments.of("Maximum int value stored correctly", List.of(new Input("discardingThreshold", Integer.MAX_VALUE)), Integer.MAX_VALUE), Arguments.of("Negative value other than UNDEFINED stored correctly", List.of(new Input("discardingThreshold", -100)), -100), // ----------- setDiscardingThreshold edge cases ----------
        Arguments.of("Integer.MIN_VALUE stored correctly", List.of(new Input("discardingThreshold", Integer.MIN_VALUE)), Integer.MIN_VALUE), Arguments.of("Threshold equal to default queue size (256) stored correctly", List.of(new Input("discardingThreshold", 256)), 256), Arguments.of("Threshold greater than default queue size (300) stored correctly", List.of(new Input("discardingThreshold", 300)), 300), Arguments.of("Negative value -2 (not UNDEFINED) stored correctly", List.of(new Input("discardingThreshold", -2)), -2), Arguments.of("Second call overwrites first (15 after 5)", List.of(new Input("discardingThreshold", 5), new Input("discardingThreshold", 15)), 15), Arguments.of("Queue size change does not affect discarding threshold", List.of(new Input("queueSize", 512), new Input("discardingThreshold", 400)), 400));
    }

    /**
     * Helper to render the list of inputs as a readable string for assertion messages.
     */
    private static String inputsDescription(List<Input> inputs) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < inputs.size(); i++) {
            Input in = inputs.get(i);
            sb.append(in.parameter).append('=').append(in.value);
            if (i < inputs.size() - 1)
                sb.append(", ");
        }
        return sb.toString();
    }

    @Test
    void defaultDiscardingThreshold_isUndefined() {
        // By default the discardingThreshold field is set to AsyncAppenderBase.UNDEFINED (-1)
        assertEquals(UNDEFINED, asyncAppender.getDiscardingThreshold(), "Default discarding threshold should be UNDEFINED (-1)");
    }

    @Test
    void setDiscardingThreshold_beforeStart_isReflectedByGetter() {
        int newThreshold = 42;
        asyncAppender.setDiscardingThreshold(newThreshold);
        assertEquals(newThreshold, asyncAppender.getDiscardingThreshold(), "Getter should return the value set via setDiscardingThreshold()");
    }

    @Test
    void setDiscardingThreshold_afterStart_isReflectedByGetter() {
        // start the appender – this creates the worker thread
        asyncAppender.start();
        int newThreshold = 7;
        asyncAppender.setDiscardingThreshold(newThreshold);
        assertEquals(newThreshold, asyncAppender.getDiscardingThreshold(), "Getter should return the value set after the appender has been started");
        // cleanup
        asyncAppender.stop();
    }

    @Test
    void discardingThreshold_isPreservedAcrossStopStart() {
        int threshold = 15;
        asyncAppender.setDiscardingThreshold(threshold);
        asyncAppender.start();
        asyncAppender.stop();
        // Re‑start the appender and verify the threshold is still the same
        asyncAppender.start();
        assertEquals(threshold, asyncAppender.getDiscardingThreshold(), "Threshold should survive a stop/start cycle");
        asyncAppender.stop();
    }

    @Test
    void setDiscardingThreshold_canAcceptNegativeValues_otherThanUndefined() {
        // The implementation does not forbid negative numbers; we just verify the setter works.
        int negativeThreshold = -5;
        asyncAppender.setDiscardingThreshold(negativeThreshold);
        assertEquals(negativeThreshold, asyncAppender.getDiscardingThreshold(), "Getter should return the negative value that was set");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("discardingThresholdScenarios")
    void setDiscardingThreshold_parameterised(String description, List<Input> inputs, int expectedThreshold) {
        // Apply the sequence of inputs in the order they appear in the JSON case.
        for (Input in : inputs) {
            switch(in.parameter) {
                case "discardingThreshold":
                    asyncAppender.setDiscardingThreshold(in.value);
                    break;
                case "queueSize":
                    asyncAppender.setQueueSize(in.value);
                    break;
                default:
                    fail("Unsupported parameter name in test data: " + in.parameter);
            }
        }
        // Verify that the getter reflects the last discardingThreshold value that was set.
        assertEquals(expectedThreshold, asyncAppender.getDiscardingThreshold(), () -> "After executing steps [" + inputsDescription(inputs) + "], " + "expected discardingThreshold to be " + expectedThreshold);
    }
}
