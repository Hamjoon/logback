package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import org.mockito.Mockito;

import javax.mail.internet.MimeMessage;
import java.util.Properties;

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
        // expose the protected method as public for testing
        @Override
        public void updateMimeMsg(MimeMessage mimeMsg,
                                  CyclicBuffer<String> cb,
                                  String lastEventObject) {
            super.updateMimeMsg(mimeMsg, cb, lastEventObject);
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
        Mockito.verify(mockMsg, Mockito.times(1)).setSentDate(Mockito.any(java.util.Date.class));

        // No other unexpected interactions should have occurred.
        Mockito.verifyNoMoreInteractions(mockMsg);
    }
}
