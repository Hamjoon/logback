package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import java.io.Serializable;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_setQueueSize_Test {

    /**
     * Concrete appender used for the tests.
     */
    private TestAppender appender;

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * needed for testing the protected/public API.
     */
    private static class TestAppender extends AbstractSocketAppender<Serializable> {

        TestAppender() {
            super(new QueueFactory(), new ObjectWriterFactory());
        }

        @Override
        protected PreSerializationTransformer<Serializable> getPST() {
            // No transformation needed for the test – return the object unchanged.
            return event -> event;
        }

        @Override
        protected void postProcessEvent(Serializable event) {
            // No post‑processing required for this test.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The concrete subclass uses the default QueueFactory and ObjectWriterFactory.
        appender = new TestAppender();
        // The appender does not need to be started for the simple getter/setter test,
        // but calling start() ensures the internal state is consistent with typical usage.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        if (appender != null) {
            appender.stop();
            appender = null;
        }
    }

    private static Stream<Arguments> queueSizeProvider() {
        return Stream.of(// typical positive value (default size)
        Arguments.of(128), // zero – allowed by the setter (no validation)
        Arguments.of(0), // negative value – also accepted (no guard clauses)
        Arguments.of(-1), // upper bound of int
        Arguments.of(Integer.MAX_VALUE), // lower bound of int
        Arguments.of(Integer.MIN_VALUE));
    }

    @Test
    void setQueueSize_updatesQueueSize() {
        // given
        int newSize = 256;
        // when
        appender.setQueueSize(newSize);
        // then
        assertEquals(newSize, appender.getQueueSize(), "The queue size should be updated to the value passed to setQueueSize");
    }

    /* --------------------------------------------------------------
     *  Parameterized tests covering the first group of cases.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] queueSize={0}")
    @MethodSource("queueSizeProvider")
    void setQueueSize_variousValues_updatesQueueSize(int queueSize) {
        // when
        appender.setQueueSize(queueSize);
        // then
        assertEquals(queueSize, appender.getQueueSize(), "Queue size should be stored exactly as the supplied value");
    }

    @Test
    void setQueueSize_smallestPositiveValue_isStoredCorrectly() {
        // given
        int smallestPositive = 1;
        // when
        appender.setQueueSize(smallestPositive);
        // then
        assertEquals(smallestPositive, appender.getQueueSize(), "The smallest positive queue size should be stored unchanged");
    }

    @Test
    void setQueueSize_multipleCalls_lastValueWins() {
        // first call
        appender.setQueueSize(50);
        // second call – should overwrite the first
        appender.setQueueSize(100);
        assertEquals(100, appender.getQueueSize(), "The last invocation of setQueueSize must determine the stored value");
    }

    @Test
    void setQueueSize_isPreservedAcrossLifecycleMethods() {
        // set a value before any lifecycle changes
        int expected = 256;
        appender.setQueueSize(expected);
        // simulate a full lifecycle: stop then start again
        appender.stop();
        appender.start();
        // verify the value survived the stop/start sequence
        assertEquals(expected, appender.getQueueSize(), "Queue size must remain unchanged after start() and stop() calls");
    }
}
