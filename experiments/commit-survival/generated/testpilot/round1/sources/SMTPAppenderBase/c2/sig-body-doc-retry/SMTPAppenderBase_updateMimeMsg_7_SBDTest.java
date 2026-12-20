// ------------------------------------------------------------
// Stub for javax.mail.internet.MimeMessage (used only for testing)
// ------------------------------------------------------------
package javax.mail.internet;

import java.util.Date;

/**
 * Minimal stub of {@code javax.mail.internet.MimeMessage} that provides only the
 * methods exercised by {@link ch.qos.logback.core.net.SMTPAppenderBase#updateMimeMsg}.
 * The real Logback library expects the real JavaMail class, but the test suite
 * runs without that dependency, so we supply a lightweight replacement.
 */
public class MimeMessage {

    /**
     * Mimics {@code MimeMessage#setSubject(String)}.
     *
     * @param subject the e‑mail subject
     */
    public void setSubject(String subject) {
        // no‑op – behaviour is verified via Mockito
    }

    /**
     * Mimics {@code MimeMessage#setSentDate(Date)}.
     *
     * @param date the date the message is sent
     */
    public void setSentDate(Date date) {
        // no‑op – behaviour is verified via Mockito
    }
}

// ------------------------------------------------------------
// The fixed test class
// ------------------------------------------------------------
package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import org.mockito.Mockito;

import javax.mail.internet.MimeMessage;

/**
 * Test for {@link SMTPAppenderBase#updateMimeMsg(MimeMessage, CyclicBuffer, Object)}.
 * The test verifies that the protected method correctly sets the e‑mail subject
 * using the appender's layout.
 */
public class SMTPAppenderBase_updateMimeMsg_7_SBDTest {

    /**
     * A minimal concrete subclass that makes the protected {@code updateMimeMsg}
     * method visible for the test.
     */
    private static class TestAppender extends SMTPAppenderBase<String> {

        /** expose the protected method as public for testing */
        @Override
        public void updateMimeMsg(MimeMessage mimeMsg,
                                  CyclicBuffer<String> cb,
                                  String lastEventObject) {
            super.updateMimeMsg(mimeMsg, cb, lastEventObject);
        }

        /** required abstract method from {@link SMTPAppenderBase} */
        @Override
        protected Layout<String> makeNewToPatternLayout(String pattern) {
            // For the purpose of this test the pattern is irrelevant;
            // we simply return a dummy layout.
            return new DummyLayout();
        }
    }

    /**
     * Simple layout that returns a deterministic string based on the event.
     */
    private static class DummyLayout implements Layout<String> {

        @Override
        public String doLayout(String event) {
            return "Subject:" + event;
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

        /** required by {@link Layout}; not used in this test */
        @Override
        public String getContentType() {
            return "text/plain";
        }
    }

    @Test
    public void testUpdateMimeMsg() throws Exception {
        // --------------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------------
        // Create a mock MimeMessage – we only care about the interactions.
        MimeMessage mockMsg = Mockito.mock(MimeMessage.class);

        // Prepare a cyclic buffer with a couple of events.
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        buffer.add("event1");
        buffer.add("event2"); // this will also be the last event

        // Instantiate the test appender and inject the dummy layout.
        TestAppender appender = new TestAppender();
        appender.setLayout(new DummyLayout());

        // --------------------------------------------------------------------
        // Act
        // --------------------------------------------------------------------
        appender.updateMimeMsg(mockMsg, buffer, "event2");

        // --------------------------------------------------------------------
        // Assert
        // --------------------------------------------------------------------
        // The layout should have been used to set the subject of the message.
        Mockito.verify(mockMsg, Mockito.times(1))
               .setSubject("Subject:event2");

        // The method should also set a sent date – verify that setSentDate was called.
        Mockito.verify(mockMsg, Mockito.times(1))
               .setSentDate(Mockito.any(java.util.Date.class));

        // No other unexpected interactions should have occurred.
        Mockito.verifyNoMoreInteractions(mockMsg);
    }
}
