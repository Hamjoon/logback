package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link SMTPAppenderBase#setSubject(String)}.
 */
public class SMTPAppenderBase_setSubject_12_SBDTest {

    /**
     * Verifies that {@code setSubject} stores the supplied value in the
     * {@code subjectStr} field of {@link SMTPAppenderBase}.
     */
    @Test
    public void testSetSubject() throws Exception {
        // Arrange: create a concrete instance of the abstract class
        TestSMTPAppender appender = new TestSMTPAppender();

        // Act: set a subject
        String expectedSubject = "Test Subject";
        appender.setSubject(expectedSubject);

        // Assert: the private/protected field 'subjectStr' now holds the same value
        Field subjectField = SMTPAppenderBase.class.getDeclaredField("subjectStr");
        subjectField.setAccessible(true);
        String actualSubject = (String) subjectField.get(appender);
        assertEquals(expectedSubject, actualSubject);
    }

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} required for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public Layout<Object> getLayout() {
            return null; // not needed for this test
        }

        @Override
        public EventEvaluator<Object> getEvaluator() {
            return null; // not needed for this test
        }

        @Override
        public CyclicBufferTracker<Object> getCyclicBufferTracker() {
            return null; // not needed for this test
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // not needed for this test – return null or a dummy layout if desired
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for this test
        }
    }
}
