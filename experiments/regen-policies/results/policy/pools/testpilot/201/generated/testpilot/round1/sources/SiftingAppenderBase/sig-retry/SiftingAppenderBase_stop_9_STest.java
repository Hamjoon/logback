package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SiftingAppenderBase_stop_9_STest {

    /**
     * Verify that {@link SiftingAppenderBase#stop()} stops all child appenders
     * and clears the internal appender map.
     */
    @Test
    public void testStop() throws Exception {
        // Create a concrete instance of the abstract SiftingAppenderBase
        TestSiftingAppender sut = new TestSiftingAppender();

        // Prepare a mock child appender
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);

        // Use reflection to access the (possibly private) appenderMap field
        Field mapField = SiftingAppenderBase.class.getDeclaredField("appenderMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Appender<Object>> appenderMap = (Map<String, Appender<Object>>) mapField.get(sut);

        // Put the mock into the map
        appenderMap.put("key", mockAppender);

        // Invoke the method under test
        sut.stop();

        // The child appender must have been stopped
        verify(mockAppender, times(1)).stop();

        // The internal map must be cleared
        assertTrue("Appender map should be empty after stop()", appenderMap.isEmpty());
    }

    /**
     * Minimal concrete subclass of {@link SiftingAppenderBase} that allows us
     * to instantiate the abstract class for testing purposes.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {
        @Override
        protected Appender<Object> buildAppender(Object discriminatingValue) {
            // Not needed for this test
            return null;
        }

        @Override
        public void start() {
            // No‑op – we don't need the full start logic for this test
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            // Simple implementation for the test – events do not mark end of life
            return false;
        }
    }
}
