package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.util.ContentTypeUtil;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Test for {@link SMTPAppenderBase#setAsynchronousSending(boolean)}.
 */
public class SMTPAppenderBase_setAsynchronousSending_28_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code setAsynchronousSending} method.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        protected String getSubject(Object event) {
            return "subject";
        }

        @Override
        protected String getBody(Object event) {
            return "body";
        }

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op for testing
        }

        /**
         * The abstract {@code makeNewToPatternLayout} method must be provided.
         * For the purposes of this test a very simple Layout implementation is
         * sufficient – it just returns {@code event.toString()}.
         */
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return new Layout<Object>() {
                @Override
                public String doLayout(Object event) {
                    return event == null ? "" : event.toString();
                }

                @Override
                public void start() {
                    // no‑op
                }

                @Override
                public void stop() {
                    // no‑op
                }

                @Override
                public boolean isStarted() {
                    return true;
                }
            };
        }
    }

    @Test
    public void testSetAsynchronousSending() throws Exception {
        DummySMTPAppender appender = new DummySMTPAppender();

        // Use reflection to read the private field 'asynchronousSending'
        Field asyncField = SMTPAppenderBase.class.getDeclaredField("asynchronousSending");
        asyncField.setAccessible(true);

        // Default value should be false (as per Logback's source)
        assertFalse("Default asynchronousSending should be false",
                (Boolean) asyncField.get(appender));

        // Set to true and verify
        appender.setAsynchronousSending(true);
        assertTrue("asynchronousSending should be true after setting true",
                (Boolean) asyncField.get(appender));

        // Set back to false and verify
        appender.setAsynchronousSending(false);
        assertFalse("asynchronousSending should be false after setting false",
                (Boolean) asyncField.get(appender));
    }
}
