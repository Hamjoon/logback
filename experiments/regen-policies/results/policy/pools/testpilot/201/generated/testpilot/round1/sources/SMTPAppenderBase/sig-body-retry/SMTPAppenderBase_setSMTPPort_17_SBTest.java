package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.layout.PatternLayout;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Unit test for {@link SMTPAppenderBase#setSMTPPort(int)}.
 * <p>
 * The test creates a minimal concrete subclass of {@link SMTPAppenderBase}
 * (the class is abstract) and verifies that the supplied port value is stored
 * in the internal {@code smtpPort} field.
 * </p>
 */
public class SMTPAppenderBase_setSMTPPort_17_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} required for
     * instantiation. All abstract methods return {@code null} because they are
     * not needed for the {@code setSMTPPort} test.
     */
    private static class MinimalSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public String getSubject() {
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
        public CyclicBufferTracker getCyclicBufferTracker() {
            return null;
        }

        @Override
        public PatternLayout makeNewToPatternLayout(String pattern) {
            return null;
        }
    }

    @Test
    public void testSetSMTPPort() throws Exception {
        // Arrange
        MinimalSMTPAppender appender = new MinimalSMTPAppender();
        int expectedPort = 2525;

        // Act
        appender.setSMTPPort(expectedPort);

        // Assert – use reflection to read the private field that stores the port
        Field smtpPortField = SMTPAppenderBase.class.getDeclaredField("smtpPort");
        smtpPortField.setAccessible(true);
        int actualPort = (int) smtpPortField.get(appender);

        assertEquals("SMTP port should be set to the value passed to setSMTPPort()", expectedPort, actualPort);
    }
}
