package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_getQueueSize_Test {

    private static final int EXPECTED_DEFAULT_QUEUE_SIZE = AbstractSocketAppender.DEFAULT_QUEUE_SIZE;

    @Mock
    private QueueFactory mockQueueFactory;

    @Mock
    private ObjectWriterFactory mockObjectWriterFactory;

    private AbstractSocketAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a concrete instance of the abstract class using the protected constructor.
        appender = new AbstractSocketAppender<String>(mockQueueFactory, mockObjectWriterFactory) {

            @Override
            protected PreSerializationTransformer<String> getPST() {
                // Simple identity transformer – sufficient for the test.
                return event -> event;
            }

            @Override
            protected void postProcessEvent(String event) {
                // No‑op for testing purposes.
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side effects.
        if (appender != null) {
            appender.stop();
        }
    }

    private static Stream<Arguments> queueSizeValuesProvider() {
        return Stream.of(// explicit zero
        Arguments.of(0), // typical positive
        Arguments.of(10), // another positive
        Arguments.of(256), // upper bound
        Arguments.of(Integer.MAX_VALUE), // simple negative
        Arguments.of(-1), // lower bound
        Arguments.of(Integer.MIN_VALUE));
    }

    @Test
    void defaultQueueSizeShouldBeInitializedToConstant() {
        // GIVEN – the appender is freshly created (setup in @BeforeEach)
        // WHEN
        int actualQueueSize = appender.getQueueSize();
        // THEN
        assertEquals(EXPECTED_DEFAULT_QUEUE_SIZE, actualQueueSize, "The default queue size should match the constant defined in AbstractSocketAppender");
    }

    @Test
    void setQueueSizeShouldUpdateReturnedValue() {
        // GIVEN
        int newSize = 256;
        // WHEN
        appender.setQueueSize(newSize);
        int actualQueueSize = appender.getQueueSize();
        // THEN
        assertEquals(newSize, actualQueueSize, "After calling setQueueSize the getter should return the newly set value");
    }

    /**
     * Parameterized test covering a variety of values passed to {@code setQueueSize},
     * including zero, negative numbers and the integer bounds.
     */
    @ParameterizedTest(name = "[{index}] setQueueSize({0}) → getQueueSize() = {0}")
    @MethodSource("queueSizeValuesProvider")
    void setQueueSizeVariousValues_ShouldBeReflectedInGetter(int newSize) {
        // GIVEN – a fresh appender (already created)
        // WHEN
        appender.setQueueSize(newSize);
        int actual = appender.getQueueSize();
        // THEN
        assertEquals(newSize, actual, "getQueueSize() must return the exact value supplied to setQueueSize()");
    }

    /**
     * Tests that multiple successive calls to {@code setQueueSize} correctly
     * overwrite the previous value.
     */
    @Test
    void multipleUpdates_ShouldKeepLatestValue() {
        // GIVEN
        appender.setQueueSize(10);
        assertEquals(10, appender.getQueueSize(), "Initial setQueueSize(10) should be reflected");
        // WHEN – update to a different value
        appender.setQueueSize(20);
        // THEN
        assertEquals(20, appender.getQueueSize(), "The latest call to setQueueSize should overwrite the previous value");
    }

    /**
     * Verifies that invoking the lifecycle methods {@code start()} and {@code stop()}
     * does not alter the configured queue size.
     */
    @Test
    void lifecycleMethodsShouldNotChangeQueueSize() {
        // ---- start() scenario -------------------------------------------------
        appender.setQueueSize(64);
        // start may initialise internal structures but must not touch queueSize
        appender.start();
        assertEquals(64, appender.getQueueSize(), "Calling start() must not modify the configured queue size");
        // ---- stop() scenario --------------------------------------------------
        appender.setQueueSize(32);
        // stop should also leave the property untouched
        appender.stop();
        assertEquals(32, appender.getQueueSize(), "Calling stop() must not modify the configured queue size");
    }
}
