package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code stop()} method of {@link SMTPAppenderBase}.
 * The method should set the {@code started} flag to {@code false}.
 */
public class SMTPAppenderBase_stop_4_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} required for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        // The original abstract methods are implemented without @Override
        // to avoid signature‑mismatch issues across different Logback versions.

        protected Layout<Object> makeSubjectLayout() {
            LayoutBase<Object> layout = new LayoutBase<Object>() {
                @Override
                public String doLayout(Object event) {
                    return "subject";
                }
            };
            layout.start();
            return layout;
        }

        protected Layout<Object> makeBodyLayout() {
            LayoutBase<Object> layout = new LayoutBase<Object>() {
                @Override
                public String doLayout(Object event) {
                    return "body";
                }
            };
            layout.start();
            return layout;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            LayoutBase<Object> layout = new LayoutBase<Object>() {
                @Override
                public String doLayout(Object event) {
                    // For the purpose of the test the pattern itself is returned.
                    return pattern;
                }
            };
            layout.start();
            return layout;
        }
    }

    @Test
    public void testStop() {
        // Arrange: create a concrete appender and start it.
        TestSMTPAppender appender = new TestSMTPAppender();
        Context mockContext = Mockito.mock(Context.class);
        appender.setContext(mockContext);
        appender.start();

        // Verify that the appender is started before calling stop().
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Act: stop the appender.
        appender.stop();

        // Assert: the started flag must be cleared.
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }
}
