package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link SMTPAppenderBase#setFrom(String)}.
 */
public class SMTPAppenderBase_setFrom_11_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} required for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public String getSubject() {
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String toPattern) {
            // Minimal stub implementation – not needed for this test
            return null;
        }
    }

    @Test
    public void testSetFrom() throws Exception {
        // Arrange
        TestSMTPAppender appender = new TestSMTPAppender();
        String expectedFrom = "sender@example.com";

        // Act
        appender.setFrom(expectedFrom);

        // Assert – use reflection to read the private 'from' field
        Field fromField = SMTPAppenderBase.class.getDeclaredField("from");
        fromField.setAccessible(true);
        Object actual = fromField.get(appender);
        assertEquals("The 'from' field should be set to the supplied value", expectedFrom, actual);
    }
}
