package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.classic.PatternLayout;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Unit test for {@link SMTPAppenderBase#setLocalhost(String)}.
 */
public class SMTPAppenderBase_setLocalhost_22_STest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and invoke the {@code setLocalhost} method.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected String makeSubject(Object event) {
            // Dummy implementation – not used in this test.
            return "dummy-subject";
        }

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op – not used in this test.
        }

        /**
         * The abstract {@code makeNewToPatternLayout} method must be implemented.
         * It is not used by this test, so a simple {@code null} return value is sufficient.
         */
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            // Return null because the layout is irrelevant for the current test.
            return null;
        }
    }

    @Test
    public void testSetLocalhost() throws Exception {
        // Arrange
        DummySMTPAppender appender = new DummySMTPAppender();
        String expectedHost = "mail.example.com";

        // Act
        appender.setLocalhost(expectedHost);

        // Assert – use reflection to read the private field that stores the value.
        Field localhostField = SMTPAppenderBase.class.getDeclaredField("localhost");
        localhostField.setAccessible(true);
        String actualHost = (String) localhostField.get(appender);

        assertEquals("The localhost field should be set to the value passed to setLocalhost",
                expectedHost, actualHost);
    }
}
