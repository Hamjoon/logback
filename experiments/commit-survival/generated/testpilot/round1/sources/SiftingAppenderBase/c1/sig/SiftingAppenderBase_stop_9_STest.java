package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link SiftingAppenderBase#stop()} implementation.
 */
public class SiftingAppenderBase_stop_9_STest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} that
     * exposes the protected {@code appenderMap} for test manipulation.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {

        @Override
        protected Appender<Object> buildAppender(String discriminatingValue) {
            // Not used in this test – we will inject mock appenders directly.
            return null;
        }

        /** Adds an appender to the internal map under the given key. */
        void addAppender(String key, Appender<Object> appender) {
            this.appenderMap.put(key, appender);
        }

        /** Returns the current number of managed appenders. */
        int appenderCount() {
            return this.appenderMap.size();
        }
    }

    @Test
    public void testStop() {
        // Arrange: create the sifting appender and a mock child appender.
        TestSiftingAppender siftingAppender = new TestSiftingAppender();
        siftingAppender.start(); // puts the appender into the "started" state.

        @SuppressWarnings("unchecked")
        AppenderBase<Object> childAppender = Mockito.mock(AppenderBase.class);
        // Ensure the mock reports itself as started so that stop() will be invoked.
        Mockito.when(childAppender.isStarted()).thenReturn(true);

        // Inject the mock into the sifting appender's internal map.
        siftingAppender.addAppender("key1", childAppender);
        assertEquals(1, siftingAppender.appenderCount());

        // Act: stop the sifting appender.
        siftingAppender.stop();

        // Assert: the child appender's stop() method was called exactly once.
        Mockito.verify(childAppender, Mockito.times(1)).stop();

        // The internal map must be cleared.
        assertEquals(0, siftingAppender.appenderCount());

        // The sifting appender itself must no longer be started.
        assertFalse(siftingAppender.isStarted());
    }
}
