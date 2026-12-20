package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class AbstractServerSocketAppender_getBacklog_Test {

    private TestAppender appender;

    /**
     * Simple concrete implementation of the abstract class for testing purposes.
     */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // No transformation needed for the test – just return the event unchanged.
            return new PreSerializationTransformer<String>() {

                @Override
                public String transform(String event) {
                    return event;
                }
            };
        }

        @Override
        protected void postProcessEvent(String event) {
            // No post‑processing required for the test.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender instance for each test to avoid state leakage.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test in case start() was invoked elsewhere.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Provides a stream of arguments: the backlog value to set and the expected
     * value returned by {@code getBacklog()}.
     */
    private static Stream<Arguments> backlogValuesProvider() {
        return Stream.of(// Positive values
        Arguments.of(10, 10, "Positive value 10"), Arguments.of(200, 200, "Positive value 200"), // Zero
        Arguments.of(0, 0, "Zero value"), // Negative values
        Arguments.of(-1, -1, "Negative value -1"), Arguments.of(-100, -100, "Negative value -100"), // Extreme value
        Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, "Integer.MAX_VALUE"));
    }

    @Test
    void defaultBacklogShouldBeDefinedConstant() {
        // The default backlog is defined by the class constant DEFAULT_BACKLOG.
        int expected = AbstractServerSocketAppender.DEFAULT_BACKLOG;
        assertEquals(expected, appender.getBacklog(), "The default backlog should match the DEFAULT_BACKLOG constant.");
    }

    @Test
    void setBacklogShouldUpdateValueReturnedByGetter() {
        int newBacklog = 123;
        appender.setBacklog(newBacklog);
        assertEquals(newBacklog, appender.getBacklog(), "After calling setBacklog, getBacklog should return the newly set value.");
    }

    @Test
    void setBacklogAcceptsNegativeValues() {
        // Although a negative backlog does not make sense for a real ServerSocket,
        // the setter does not perform validation, so the value should be stored as‑is.
        int negativeBacklog = -10;
        appender.setBacklog(negativeBacklog);
        assertEquals(negativeBacklog, appender.getBacklog(), "The setter should store negative values unchanged.");
    }

    @ParameterizedTest(name = "[{index}] setBacklog({0}) → getBacklog() = {1} ({2})")
    @MethodSource("backlogValuesProvider")
    void setBacklogShouldStoreProvidedValue(int inputBacklog, int expectedBacklog, String description) {
        // Act
        appender.setBacklog(inputBacklog);
        // Assert
        assertEquals(expectedBacklog, appender.getBacklog(), () -> "After setBacklog(" + inputBacklog + "), getBacklog() should return " + expectedBacklog + ". " + description);
    }

    @Test
    void multipleSuccessiveSetBacklogCallsShouldKeepLastValue() {
        // Arrange: a sequence of backlog values to apply.
        int[] sequence = { 5, 15, 0, -3, 1000 };
        // Act: apply each value in order.
        for (int value : sequence) {
            appender.setBacklog(value);
        }
        // The last value in the sequence is the expected final state.
        int expected = 1000;
        assertEquals(expected, appender.getBacklog(), "After applying the sequence " + java.util.Arrays.toString(sequence) + ", getBacklog() must return the last value " + expected + ".");
    }
}
