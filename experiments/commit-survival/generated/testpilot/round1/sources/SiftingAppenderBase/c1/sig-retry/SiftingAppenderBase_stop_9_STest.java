package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Map;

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

        /**
         * The {@code SiftingAppenderBase} class now declares the abstract method
         * {@code eventMarksEndOfLife(Object)}. For the purpose of this test we
         * simply return {@code false}.
         */
        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            return false;
        }

        /** Adds an appender to the internal map under the given key. */
        void addAppender(String key, Appender<Object> appender) {
            try {
                // The field name in recent Logback versions is still "appenderMap"
                // but it is private. Use reflection to access it.
                java.lang.reflect.Field f = SiftingAppenderBase.class.getDeclaredField("appenderMap");
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<String, Appender<Object>> map = (Map<String, Appender<Object>>) f.get(this);
                map.put(key, appender);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /** Returns the current number of managed appenders. */
        int appenderCount() {
            try {
                java.lang.reflect.Field f = SiftingAppenderBase.class.getDeclaredField("appenderMap");
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<String, Appender<Object>> map = (Map<String, Appender<Object>>) f.get(this);
                return map.size();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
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
