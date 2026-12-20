package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.layout.PatternLayout;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Test for {@link SMTPAppenderBase#setCyclicBufferTracker(CyclicBufferTracker)}.
 */
public class SMTPAppenderBase_setCyclicBufferTracker_24_SBTest {

    /**
     * Minimal concrete subclass of {@link SMTPAppenderBase} so that we can instantiate it.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public String getSubject() {
            return null;
        }

        @Override
        public String getFrom() {
            return null;
        }

        @Override
        public String getTo() {
            return null;
        }

        @Override
        public String getSMTPHost() {
            return null;
        }

        @Override
        public int getSMTPPort() {
            return 0;
        }

        @Override
        public String getSMTPUsername() {
            return null;
        }

        @Override
        public String getSMTPPassword() {
            return null;
        }

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public EventEvaluator<Object> getEvaluator() {
            return null;
        }

        @Override
        public int getBufferSize() {
            return 0;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            // No‑op for testing
            return null;
        }
    }

    @Test
    public void testSetCyclicBufferTracker() throws Exception {
        // Arrange: create appender and a mock tracker
        TestSMTPAppender appender = new TestSMTPAppender();
        @SuppressWarnings("unchecked")
        CyclicBufferTracker<Object> mockTracker = (CyclicBufferTracker<Object>) Mockito.mock(CyclicBufferTracker.class);

        // Act: set the tracker
        appender.setCyclicBufferTracker(mockTracker);

        // Assert: the internal field 'cbTracker' now references the mock instance
        Field cbTrackerField = SMTPAppenderBase.class.getDeclaredField("cbTracker");
        cbTrackerField.setAccessible(true);
        Object actual = cbTrackerField.get(appender);
        assertSame("The cbTracker field should be set to the provided instance", mockTracker, actual);
    }
}
