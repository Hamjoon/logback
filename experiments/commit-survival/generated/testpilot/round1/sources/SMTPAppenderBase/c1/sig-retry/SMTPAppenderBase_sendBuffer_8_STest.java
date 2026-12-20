package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Properties;

/**
 * Test for {@link SMTPAppenderBase#sendBuffer(CyclicBuffer, Object)}.
 */
public class SMTPAppenderBase_sendBuffer_8_STest {

    /* --------------------------------------------------------------------- *
     * Minimal stubs that replace the missing JavaMail classes                *
     * --------------------------------------------------------------------- */

    /** Very small stub for {@code javax.mail.Session}. */
    static class Session {
        static Session getInstance(Properties props) {
            return new Session();
        }
    }

    /** Very small stub for {@code javax.mail.internet.MimeMessage}. */
    static class MimeMessage {
        private final Session session;
        private Object content; // either String or Multipart

        MimeMessage(Session session) {
            this.session = session;
        }

        // methods used by {@link SMTPAppenderBase}
        void setSubject(String subject) { /* no‑op for test */ }

        void setFrom(Object from) { /* no‑op for test */ }

        void setRecipients(Object type, String[] addresses) { /* no‑op for test */ }

        void setSentDate(java.util.Date date) { /* no‑op for test */ }

        void setText(String text) {
            this.content = text;
        }

        void setContent(Object obj, String type) {
            this.content = obj;
        }

        void saveChanges() { /* no‑op for test */ }

        Object getContent() {
            return content;
        }
    }

    /** Very small stub for {@code javax.mail.Multipart}. */
    static class Multipart {
        private final java.util.List<BodyPart> parts = new java.util.ArrayList<>();

        void addBodyPart(BodyPart part) {
            parts.add(part);
        }

        BodyPart getBodyPart(int index) {
            return parts.get(index);
        }
    }

    /** Very small stub for {@code javax.mail.BodyPart}. */
    static class BodyPart {
        private Object content;

        void setContent(Object obj, String type) {
            this.content = obj;
        }

        Object getContent() {
            return content;
        }
    }

    /* --------------------------------------------------------------------- *
     * Test helper classes                                                   *
     * --------------------------------------------------------------------- */

    /** Simple event class used by the test. */
    static class DummyEvent {
        private final String msg;
        DummyEvent(String msg) { this.msg = msg; }
        String getMsg() { return msg; }
    }

    /** Very small layout that just returns the event's message plus a line separator. */
    static class SimpleLayout extends LayoutBase<DummyEvent> {
        @Override
        public String doLayout(DummyEvent event) {
            return event.getMsg() + CoreConstants.LINE_SEPARATOR;
        }
    }

    /**
     * Concrete subclass exposing {@code sendBuffer} and capturing the {@link MimeMessage}
     * that would be sent.
     */
    static class TestSMTPAppender extends SMTPAppenderBase<DummyEvent> {

        private MimeMessage capturedMessage;

        @Override
        protected void send(MimeMessage message) {
            // capture the message instead of really sending it
            this.capturedMessage = message;
        }

        @Override
        protected MimeMessage createMimeMessage() {
            // a minimal Session is sufficient for a MimeMessage used in the test
            Session session = Session.getInstance(new Properties());
            return new MimeMessage(session);
        }

        /** Required abstract method from {@link SMTPAppenderBase}. */
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout pl = new PatternLayout();
            pl.setPattern(pattern);
            pl.setContext(getContext());
            pl.start();
            return pl;
        }

        /** Public wrapper to invoke the protected {@code sendBuffer}. */
        void callSendBuffer(CyclicBuffer<DummyEvent> cb, DummyEvent last) {
            super.sendBuffer(cb, last);
        }

        MimeMessage getCapturedMessage() {
            return capturedMessage;
        }
    }

    @Test
    public void testSendBuffer() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a cyclic buffer with two events
        // --------------------------------------------------------------------
        CyclicBuffer<DummyEvent> buffer = new CyclicBuffer<>(3);
        DummyEvent ev1 = new DummyEvent("first");
        DummyEvent ev2 = new DummyEvent("second");
        buffer.add(ev1);
        buffer.add(ev2);

        // The event that triggered the send
        DummyEvent last = new DummyEvent("last");

        // --------------------------------------------------------------------
        // Configure the test appender
        // --------------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();
        SimpleLayout layout = new SimpleLayout();
        layout.start();                     // LayoutBase requires start()
        appender.setLayout(layout);
        appender.start();                   // initialise internal structures

        // --------------------------------------------------------------------
        // Invoke the method under test
        // --------------------------------------------------------------------
        appender.callSendBuffer(buffer, last);

        // --------------------------------------------------------------------
        // Verify that a message was created and that its content contains the
        // formatted events in the correct order.
        // --------------------------------------------------------------------
        MimeMessage msg = appender.getCapturedMessage();
        assertNotNull("The MimeMessage should have been captured", msg);

        Object contentObj = msg.getContent();
        String body;

        if (contentObj instanceof String) {
            body = (String) contentObj;
        } else if (contentObj instanceof Multipart) {
            Multipart mp = (Multipart) contentObj;
            // the first body part holds the text generated by the layout
            body = (String) mp.getBodyPart(0).getContent();
        } else {
            fail("Unexpected content type: " + contentObj.getClass());
            return; // unreachable, but keeps the compiler happy
        }

        // All three messages must be present
        assertThat(body, Matchers.containsString("first"));
        assertThat(body, Matchers.containsString("second"));
        assertThat(body, Matchers.containsString("last"));

        // And they must appear in the order they were added to the buffer
        int idxFirst = body.indexOf("first");
        int idxSecond = body.indexOf("second");
        int idxLast = body.indexOf("last");
        assertTrue("Order should be first < second < last", idxFirst < idxSecond && idxSecond < idxLast);
    }
}
