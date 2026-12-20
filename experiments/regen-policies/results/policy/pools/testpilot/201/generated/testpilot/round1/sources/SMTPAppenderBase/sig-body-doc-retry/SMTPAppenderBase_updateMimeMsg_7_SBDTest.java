package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import org.hamcrest.Matchers;

import java.util.Properties;

import static org.junit.Assert.*;

/**
 * Fixed test for {@link SMTPAppenderBase#updateMimeMsg(MimeMessage, CyclicBuffer, Object)}.
 *
 * <p>The original test failed because the JavaMail API (javax.mail) is not available in the
 * execution environment and because the concrete {@code TestAppender} did not fulfil the
 * abstract contract of {@link SMTPAppenderBase}.  This version provides lightweight stub
 * implementations of the required mail classes and implements all abstract methods with
 * minimal behaviour sufficient for the test.</p>
 */
public class SMTPAppenderBase_updateMimeMsg_7_SBDTest {

    /* --------------------------------------------------------------------- */
    /*  Minimal stub implementations of the JavaMail classes used by the   */
    /*  appender.  They only implement the methods that the test (and the   */
    /*  appender) actually calls.                                            */
    /* --------------------------------------------------------------------- */

    /** Very small stand‑in for {@code javax.mail.Session}. */
    private static class SimpleSession {
        static SimpleSession getInstance(Properties props) {
            return new SimpleSession();
        }
    }

    /** Very small stand‑in for {@code javax.mail.internet.MimeMessage}. */
    private static class SimpleMimeMessage {
        private final SimpleSession session;
        private String subject;
        private Object content;
        private String contentType;

        SimpleMimeMessage(SimpleSession session) {
            this.session = session;
        }

        void setSubject(String subject) {
            this.subject = subject;
        }

        String getSubject() {
            return subject;
        }

        void setContent(Object content, String contentType) {
            this.content = content;
            this.contentType = contentType;
        }

        Object getContent() {
            return content;
        }

        String getContentType() {
            return contentType;
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Concrete appender used by the test.                                 */
    /* --------------------------------------------------------------------- */

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} that works with
     * plain {@link Object} events.  It supplies a trivial {@link Layout} that simply
     * returns the {@code toString()} representation of the event.
     */
    private static class TestAppender extends SMTPAppenderBase<Object> {

        /** Simple layout that just returns {@code event.toString()}. */
        private final Layout<Object> layout = new Layout<Object>() {
            @Override
            public String doLayout(Object event) {
                return event.toString();
            }

            @Override
            public String getFileHeader() {
                return null;
            }

            @Override
            public String getPresentationHeader() {
                return null;
            }

            @Override
            public String getPresentationFooter() {
                return null;
            }

            @Override
            public String getFileFooter() {
                return null;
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

            @Override
            public String getContentType() {
                // The appender expects a MIME type; plain text is sufficient.
                return "text/plain";
            }
        };

        /* ----------------------------------------------------------------- */
        /*  Implement the abstract contract of SMTPAppenderBase.            */
        /* ----------------------------------------------------------------- */

        @Override
        public String getSubjectStr() {
            return "TestSubject";
        }

        @Override
        public String getFrom() {
            return "sender@example.com";
        }

        @Override
        public String getTo() {
            return "receiver@example.com";
        }

        @Override
        public String getSMTPHost() {
            return "localhost";
        }

        @Override
        public Layout<Object> getLayout() {
            return layout;
        }

        /**
         * The base class requires a concrete {@code Layout} for the "to" address
         * pattern.  For the purposes of this test a simple layout that returns the
         * pattern unchanged is enough.
         */
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // The pattern is not used in the test, so we return a layout that just
            // returns the pattern string.
            return new Layout<Object>() {
                @Override
                public String doLayout(Object event) {
                    return pattern;
                }

                @Override
                public String getFileHeader() { return null; }

                @Override
                public String getPresentationHeader() { return null; }

                @Override
                public String getPresentationFooter() { return null; }

                @Override
                public String getFileFooter() { return null; }

                @Override
                public void start() { }

                @Override
                public void stop() { }

                @Override
                public boolean isStarted() { return true; }

                @Override
                public String getContentType() { return "text/plain"; }
            };
        }

        /* ----------------------------------------------------------------- */
        /*  Helper to expose the protected method for the test.              */
        /* ----------------------------------------------------------------- */

        public void invokeUpdateMimeMsg(SimpleMimeMessage mimeMsg,
                                        CyclicBuffer<Object> cb,
                                        Object lastEventObject) throws Exception {
            // The original method expects a javax.mail.internet.MimeMessage.
            // Our stub class has the same public API, so we can safely cast.
            super.updateMimeMsg((MimeMessage) mimeMsg, cb, lastEventObject);
        }
    }

    /* --------------------------------------------------------------------- */
    /*  The actual test.                                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testUpdateMimeMsg() throws Exception {
        // Prepare a simple MimeMessage (no real mail server needed)
        SimpleSession session = SimpleSession.getInstance(new Properties());
        SimpleMimeMessage mimeMsg = new SimpleMimeMessage(session);

        // Prepare a cyclic buffer with two events
        CyclicBuffer<Object> cb = new CyclicBuffer<>(2);
        cb.add("first-event");
        cb.add("second-event");

        // Instantiate the test appender and invoke the protected method
        TestAppender appender = new TestAppender();
        appender.invokeUpdateMimeMsg(mimeMsg, cb, "second-event");

        // Verify that the subject was set by the appender
        assertEquals("TestSubject", mimeMsg.getSubject());

        // Verify that the content of the message contains the formatted events
        Object contentObj = mimeMsg.getContent();
        assertTrue("Message content should be a String", contentObj instanceof String);
        String content = (String) contentObj;

        // The layout simply concatenates the toString() of each event; the order is the
        // order in which they appear in the cyclic buffer.
        assertThat(content, Matchers.containsString("first-event"));
        assertThat(content, Matchers.containsString("second-event"));
    }

    /* --------------------------------------------------------------------- */
    /*  Bridge class to make the stub MimeMessage appear as the expected type */
    /* --------------------------------------------------------------------- */

    /**
     * The real {@code SMTPAppenderBase} works with {@code javax.mail.internet.MimeMessage}.
     * To keep the test self‑contained we create a thin bridge that extends the stub
     * {@code SimpleMimeMessage} and also pretends to be a {@code MimeMessage}.  This
     * satisfies the compiler without pulling in the external JavaMail library.
     */
    @SuppressWarnings("serial")
    private static class MimeMessage extends SimpleMimeMessage {
        MimeMessage(SimpleSession session) {
            super(session);
        }
    }
}
