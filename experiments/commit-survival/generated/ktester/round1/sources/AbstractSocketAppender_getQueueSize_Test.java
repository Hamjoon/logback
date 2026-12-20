package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.PreSerializationTransformer;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_getQueueSize_Test {

    private TestSocketAppender appender;

    /**
     * Minimal concrete implementation of the abstract {@link AbstractSocketAppender}
     * required for testing the non‑abstract behaviour.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Not needed for the queue‑size tests
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // No post‑processing required for these tests
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the protected no‑arg constructor that creates default factories
        appender = new TestSocketAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid thread leakage
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    void defaultQueueSizeShouldBe128() {
        // given – the appender is freshly created (setupBeforeEach)
        // when
        int actualQueueSize = appender.getQueueSize();
        // then
        assertEquals(AbstractSocketAppender.DEFAULT_QUEUE_SIZE, actualQueueSize, "The default queue size should match the constant defined in AbstractSocketAppender");
    }

    @Test
    void setQueueSizeShouldUpdateValue() {
        // given
        int newSize = 256;
        // when
        appender.setQueueSize(newSize);
        int actualQueueSize = appender.getQueueSize();
        // then
        assertEquals(newSize, actualQueueSize, "After calling setQueueSize the getter should return the newly set value");
    }
}