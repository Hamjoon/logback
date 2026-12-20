package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SiftingAppenderBase_stop_9_STest {

    // Minimal concrete subclass so we can instantiate SiftingAppenderBase
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {
        @Override
        protected Appender<Object> buildAppender(String discriminatingValue) {
            // Not needed for this test
            return null;
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            // Not needed for this test – simply return false
            return false;
        }
    }

    @Test
    public void testStop() throws Exception {
        // Create the sifting appender instance
        TestSiftingAppender siftingAppender = new TestSiftingAppender();

        // Create a mock child appender
        @SuppressWarnings("unchecked")
        AppenderBase<Object> childAppender = mock(AppenderBase.class);
        // Ensure the mock reports that it is started so that stop() will be invoked
        when(childAppender.isStarted()).thenReturn(true);

        // Insert the mock into the private appenderMap via reflection
        Field mapField = SiftingAppenderBase.class.getDeclaredField("appenderMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Appender<Object>> appenderMap = (Map<String, Appender<Object>>) mapField.get(siftingAppender);
        appenderMap.put("testKey", childAppender);

        // Start the sifting appender so that its internal started flag is true
        siftingAppender.start();
        assertTrue("SiftingAppender should be started before stop()", siftingAppender.isStarted());

        // Invoke stop()
        siftingAppender.stop();

        // Verify that the child appender's stop() method was called exactly once
        verify(childAppender, times(1)).stop();

        // After stop, the internal map should be cleared
        assertTrue("Appender map should be empty after stop()", appenderMap.isEmpty());

        // The sifting appender itself should no longer be started
        assertFalse("SiftingAppender should not be started after stop()", siftingAppender.isStarted());
    }
}
