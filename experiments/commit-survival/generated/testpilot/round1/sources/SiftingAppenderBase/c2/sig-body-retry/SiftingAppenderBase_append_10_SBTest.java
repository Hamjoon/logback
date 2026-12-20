package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.SiftingAppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SiftingAppenderBase_append_10_SBTest {

    @Test
    public void testAppend() {
        // Mock discriminator that always returns the same key
        @SuppressWarnings("unchecked")
        Discriminator<String> discriminator = mock(Discriminator.class);
        when(discriminator.getDiscriminatingValue(anyString())).thenReturn("key");

        // Mock appender that will receive the event
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = mock(Appender.class);

        // Concrete SiftingAppenderBase that returns the mock appender
        TestSiftingAppender siftingAppender = new TestSiftingAppender(mockAppender);
        siftingAppender.setDiscriminator(discriminator);

        // 1) When not started, append should be a no‑op
        siftingAppender.append("event-before-start");
        verifyNoInteractions(mockAppender);

        // 2) Start the sifting appender and append an event
        siftingAppender.start();
        siftingAppender.append("event-after-start");

        // Verify that the mock appender received exactly one call with the correct event
        verify(mockAppender, times(1)).doAppend("event-after-start");
    }

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase} that always
     * returns the supplied mock appender from {@link #buildAppender(String, long)}.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {
        private final Appender<String> appenderToReturn;

        TestSiftingAppender(Appender<String> appenderToReturn) {
            this.appenderToReturn = appenderToReturn;
        }

        @Override
        protected Appender<String> buildAppender(String discriminatingValue, long timestamp) {
            // In a real implementation the appender would be configured and started.
            // For the test we simply return the mock.
            return appenderToReturn;
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            // For the purpose of this test we consider no event to mark the end of life.
            return false;
        }
    }
}
