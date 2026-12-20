package ch.qos.logback.core.net;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import org.mockito.Mockito;

import javax.mail.Message;
import javax.mail.Session;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

import static org.junit.Assert.*;

public class SMTPAppenderBase_updateMimeMsg_7_STest {

    /**
     * Tests that {@code SMTPAppenderBase.updateMimeMsg} correctly builds the
     * {@link MimeMessage} body from the supplied {@link CyclicBuffer} and the
     * last event object, and that the message headers (subject, from, to) are
     * set as expected.
     */
    @Test
    public void testUpdateMimeMsg() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – mock layout and events
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Layout<ILoggingEvent> layout = Mockito.mock(Layout.class);

        ILoggingEvent ev1 = Mockito.mock(ILoggingEvent.class);
        ILoggingEvent ev2 = Mockito.mock(ILoggingEvent.class);
        ILoggingEvent evLast = Mockito.mock(ILoggingEvent.class);

        Mockito.when(layout.doLayout(ev1)).thenReturn("first\n");
        Mockito.when(layout.doLayout(ev2)).thenReturn("second\n");
        Mockito.when(layout.doLayout(evLast)).thenReturn("last\n");

        // Buffer containing the first two events
        CyclicBuffer<ILoggingEvent> buffer = new CyclicBuffer<>(10);
        buffer.add(ev1);
        buffer.add(ev2);

        // -----------------------------------------------------------------
        // Arrange – concrete appender instance
        // -----------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setLayout(layout);
        appender.setSubject("TestSubject");
        appender.setFrom("from@example.com");
        appender.addTo("to@example.com");
        appender.start(); // initialise internal state

        // -----------------------------------------------------------------
        // Arrange – a MimeMessage to be populated
        // -----------------------------------------------------------------
        Session session = Session.getInstance(new Properties());
        MimeMessage mimeMsg = new MimeMessage(session);

        // -----------------------------------------------------------------
        // Act – invoke the protected method via reflection
        // -----------------------------------------------------------------
        java.lang.reflect.Method updateMethod = SMTPAppenderBase.class
                .getDeclaredMethod("updateMimeMsg", MimeMessage.class,
                        CyclicBuffer.class, ILoggingEvent.class);
        updateMethod.setAccessible(true);
        updateMethod.invoke(appender, mimeMsg, buffer, evLast);

        // -----------------------------------------------------------------
        // Assert – verify headers
        // -----------------------------------------------------------------
        assertEquals("TestSubject", mimeMsg.getSubject());

        InternetAddress fromAddr = (InternetAddress) mimeMsg.getFrom()[0];
        assertEquals("from@example.com", fromAddr.getAddress());

        InternetAddress toAddr = (InternetAddress) mimeMsg.getRecipients(Message.RecipientType.TO)[0];
        assertEquals("to@example.com", toAddr.getAddress());

        // -----------------------------------------------------------------
        // Assert – verify body content
        // -----------------------------------------------------------------
        Object content = mimeMsg.getContent();
        assertTrue("MimeMessage content should be a String", content instanceof String);
        String body = (String) content;
        assertEquals("first\nsecond\nlast\n", body);
    }

    /**
     * Minimal concrete subclass of {@link SMTPAppenderBase} that does not add
     * any extra behaviour. All required configuration is supplied via setters
     * in the test.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<ILoggingEvent> {
        // No additional implementation needed for this test.
    }
}
