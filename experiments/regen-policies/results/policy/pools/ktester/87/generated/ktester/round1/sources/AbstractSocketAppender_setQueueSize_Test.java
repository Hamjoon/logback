package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.io.Serializable;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_setQueueSize_Test {

    private TestAppender<String> appender;

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for testing the protected {@code setQueueSize} method.
     */
    private static class TestAppender<E> extends AbstractSocketAppender<E> {

        TestAppender(QueueFactory queueFactory, ObjectWriterFactory objectWriterFactory) {
            super(queueFactory, objectWriterFactory);
        }

        @Override
        protected PreSerializationTransformer<E> getPST() {
            // Simple identity transformer – sufficient for the test.
            // The transformer must return a {@link Serializable}; we cast the
            // generic event to {@link Serializable} because the generic type
            // is not bounded by that interface.
            return event -> (Serializable) event;
        }

        @Override
        protected void postProcessEvent(E event) {
            // No post‑processing needed for these tests.
        }
        // The abstract class already provides a concrete implementation of append,
        // connectionFailed, etc., which are not exercised in this test suite.
    }

    @BeforeEach
    void setupBeforeEach() {
        // The concrete subclass can be instantiated with the default factories.
        appender = new TestAppender<>(new QueueFactory(), new ObjectWriterFactory());
        // The appender does not need to be started for the setQueueSize/getQueueSize test.
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped to release any resources it might hold.
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    void setQueueSizeShouldUpdateQueueSize() {
        // given
        int expectedSize = 256;
        // when
        appender.setQueueSize(expectedSize);
        // then
        assertEquals(expectedSize, appender.getQueueSize(), "The queue size should be updated to the value passed to setQueueSize()");
    }

    @Test
    void setQueueSizeZeroShouldBeAccepted() {
        // given
        int expectedSize = 0;
        // when
        appender.setQueueSize(expectedSize);
        // then
        assertEquals(expectedSize, appender.getQueueSize(), "The queue size should accept zero as a valid value");
    }

    /**
     * Verify that the default queue size equals the constant {@code DEFAULT_QUEUE_SIZE}
     * immediately after construction (i.e. before any call to {@code setQueueSize}).
     */
    @Test
    void defaultQueueSizeShouldBeConstant() {
        // given – appender is freshly instantiated in @BeforeEach
        // when
        int actual = appender.getQueueSize();
        // then
        assertEquals(AbstractSocketAppender.DEFAULT_QUEUE_SIZE, actual, "The default queue size should be the constant DEFAULT_QUEUE_SIZE (128)");
    }

    /**
     * Parameterized test covering a variety of valid and edge‑case inputs:
     * positive, zero, negative, {@code Integer.MAX_VALUE}, {@code Integer.MIN_VALUE}.
     */
    @ParameterizedTest(name = "setQueueSize({0}) → getQueueSize() == {0}")
    @CsvSource({ // typical positive
    // zero
    "256", // negative value
    "0", // smallest positive
    "-10", // Integer.MAX_VALUE
    "1", // Integer.MIN_VALUE
    "2147483647", "-2147483648" })
    void setQueueSizeVariousValues(int queueSize) {
        // when
        appender.setQueueSize(queueSize);
        // then
        assertEquals(queueSize, appender.getQueueSize(), "Getter should return exactly the value supplied to setQueueSize");
    }

    /**
     * Verify that a second call overwrites the previous value.
     */
    @Test
    void setQueueSizeTwice_LastCallWins() {
        appender.setQueueSize(50);
        appender.setQueueSize(75);
        assertEquals(75, appender.getQueueSize(), "After calling setQueueSize twice, the last supplied value should be stored");
    }

    /**
     * Explicitly set the queue size to the default constant value and ensure the
     * getter still returns the same number.
     */
    @Test
    void setQueueSizeToDefaultConstant() {
        int defaultSize = AbstractSocketAppender.DEFAULT_QUEUE_SIZE;
        appender.setQueueSize(defaultSize);
        assertEquals(defaultSize, appender.getQueueSize(), "Setting the queue size to the default constant should be reflected by the getter");
    }
}
