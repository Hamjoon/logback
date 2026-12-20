package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link SMTPAppenderBase#setAsynchronousSending(boolean)}.
 */
public class SMTPAppenderBase_setAsynchronousSending_28_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code setAsynchronousSending} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op for testing
        }

        // -----------------------------------------------------------------
        // The following methods are abstract in SMTPAppenderBase.  For the
        // purpose of this test they can safely return {@code null} because
        // they are never invoked.
        // -----------------------------------------------------------------
        @Override
        protected Layout<Object> makeNewLayout(String pattern) {
            return null;
        }

        @Override
        protected Layout<Object> makeNewSubjectLayout(String pattern) {
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }

        @Override
        protected Layout<Object> makeNewCcPatternLayout(String pattern) {
            return null;
        }

        @Override
        protected Layout<Object> makeNewBccPatternLayout(String pattern) {
            return null;
        }

        @Override
        protected Layout<Object> makeNewFromPatternLayout(String pattern) {
            return null;
        }

        @Override
        protected Layout<Object> makeNewReplyToPatternLayout(String pattern) {
            return null;
        }

        @Override
        protected Layout<Object> makeNewMessageLayout(String pattern) {
            return null;
        }

        @Override
        protected Layout<Object> makeNewContentTypePatternLayout(String pattern) {
            return null;
        }

        @Override
        protected Layout<Object> makeNewEncodingPatternLayout(String pattern) {
            return null;
        }

        @Override
        protected Layout<Object> makeNewMimeTypePatternLayout(String pattern) {
            return null;
        }
    }

    @Test
    public void testSetAsynchronousSending() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the appender sends asynchronously
        assertThat("Default asynchronousSending should be true",
                appender.isAsynchronousSending(), is(true));

        // Switch to synchronous sending
        appender.setAsynchronousSending(false);
        assertThat("After setting to false, asynchronousSending should be false",
                appender.isAsynchronousSending(), is(false));

        // Switch back to asynchronous sending
        appender.setAsynchronousSending(true);
        assertThat("After setting to true again, asynchronousSending should be true",
                appender.isAsynchronousSending(), is(true));
    }
}
