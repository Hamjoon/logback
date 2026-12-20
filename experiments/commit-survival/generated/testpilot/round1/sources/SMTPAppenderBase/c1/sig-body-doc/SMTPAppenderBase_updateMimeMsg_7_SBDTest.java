package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import javax.mail.Message;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code updateMimeMsg} method of {@link SMTPAppenderBase}.
 */
public class SMTPAppenderBase_updateMimeMsg_7_SBDTest {

    /**
     * Concrete subclass that exposes the protected {@code updateMimeMsg} method.
     */
    private static class TestAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we never actually append anything in this test.
        }

        void callUpdate(MimeMessage mimeMsg,
                        CyclicBuffer<Object> cb,
                        Object lastEventObject) {
            super.updateMimeMsg(mimeMsg, cb, lastEventObject);
        }
    }

    @Test
    public void testUpdateMimeMsg() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – configure a concrete appender and a mocked MimeMessage
        // -----------------------------------------------------------------
        TestAppender appender = new TestAppender();
        appender.setSubject("Test Subject");
        appender.setFrom("sender@example.com");
        appender.setTo("receiver@example.com");
        // start() initialises internal state that updateMimeMsg relies on
        appender.start();

        MimeMessage mimeMsg = Mockito.mock(MimeMessage.class);
        CyclicBuffer<Object> cb = new CyclicBuffer<>(0); // empty buffer – not used by the method

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        appender.callUpdate(mimeMsg, cb, null);

        // -----------------------------------------------------------------
        // Assert – verify that the MimeMessage was populated correctly
        // -----------------------------------------------------------------
        // subject
        Mockito.verify(mimeMsg).setSubject("Test Subject");

        // from address
        ArgumentCaptor<InternetAddress> fromCaptor = ArgumentCaptor.forClass(InternetAddress.class);
        Mockito.verify(mimeMsg).setFrom(fromCaptor.capture());
        assertEquals("sender@example.com", fromCaptor.getValue().getAddress());

        // TO recipient
        ArgumentCaptor<InternetAddress> toCaptor = ArgumentCaptor.forClass(InternetAddress.class);
        Mockito.verify(mimeMsg).addRecipient(Mockito.eq(Message.RecipientType.TO), toCaptor.capture());
        assertEquals("receiver@example.com", toCaptor.getValue().getAddress());
    }
}
