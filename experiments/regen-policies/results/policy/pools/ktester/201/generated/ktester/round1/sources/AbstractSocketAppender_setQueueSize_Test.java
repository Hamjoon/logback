package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_setQueueSize_Test {

    private TestSocketAppender appender;

    /**
     * Concrete implementation of the abstract class so we can instantiate it.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<String> {

        TestSocketAppender(QueueFactory qf, ObjectWriterFactory owf) {
            super(qf, owf);
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // Simple identity transformer – not used in these tests.
            return event -> event;
        }

        @Override
        protected void postProcessEvent(String event) {
            // No post‑processing needed for the test.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // QueueFactory and ObjectWriterFactory have public no‑arg constructors.
        QueueFactory queueFactory = new QueueFactory();
        ObjectWriterFactory writerFactory = new ObjectWriterFactory();
        // Instantiate the concrete subclass.
        appender = new TestSocketAppender(queueFactory, writerFactory);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to release any resources.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Supplies the values required by {@link #setQueueSize_variousValues(int)}.
     */
    private static Stream<Arguments> provideQueueSizeValues() {
        return Stream.of(// default positive value
        Arguments.of(128), // zero (synchronous mode)
        Arguments.of(0), // negative value – no validation
        Arguments.of(-1), // very large positive value
        Arguments.of(Integer.MAX_VALUE), // smallest positive non‑zero
        Arguments.of(1), // typical moderate value
        Arguments.of(64), // just above the default
        Arguments.of(129), // extreme negative value
        Arguments.of(Integer.MIN_VALUE));
    }

    @Test
    void setQueueSize_updatesQueueSizeField() {
        // Given – the default queue size defined in the abstract class.
        int defaultSize = AbstractSocketAppender.DEFAULT_QUEUE_SIZE;
        assertEquals(defaultSize, appender.getQueueSize(), "Default queue size should match the constant");
        // When – we set a new queue size.
        int newSize = 256;
        appender.setQueueSize(newSize);
        // Then – the getter should reflect the new value.
        assertEquals(newSize, appender.getQueueSize(), "Queue size should be updated to the value supplied to setQueueSize");
    }

    /**
     * Parameterized test that exercises a range of typical, boundary and extreme values.
     * The setter does not perform validation, so each value should be stored unchanged.
     */
    @ParameterizedTest(name = "setQueueSize({0}) should be reflected by getQueueSize()")
    @MethodSource("provideQueueSizeValues")
    void setQueueSize_variousValues(int queueSize) {
        // When
        appender.setQueueSize(queueSize);
        // Then
        assertEquals(queueSize, appender.getQueueSize(), "Queue size should be stored exactly as supplied");
    }

    /**
     * Verify that a later call to {@code setQueueSize} overwrites the earlier value.
     */
    @Test
    void setQueueSize_multipleCalls_overwritesPreviousValue() {
        // First call
        appender.setQueueSize(10);
        assertEquals(10, appender.getQueueSize(), "First setQueueSize(10) should be reflected");
        // Second call – should replace the previous value
        appender.setQueueSize(20);
        assertEquals(20, appender.getQueueSize(), "Second setQueueSize(20) should overwrite the previous value");
    }

    /**
     * Ensure that changing the queue size after the appender has been started
     * still updates the internal field.
     */
    @Test
    void setQueueSize_afterStart_isReflected() {
        // Start the appender – this may initialise internal structures.
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started before the test");
        // Change the queue size after start.
        appender.setQueueSize(50);
        assertEquals(50, appender.getQueueSize(), "Queue size set after start should be reflected by the getter");
    }
}