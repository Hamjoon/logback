package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import java.util.Collections;
import java.util.Properties;

import static org.junit.Assert.*;

public class SMTPAppenderBase_sendBuffer_8_SBDTest {

    /**
     * Verify that {@code SMTPAppenderBase.sendBuffer} builds a MIME message with the
     * expected subject (truncated at the first newline) and body that contains
     * the layout headers/footers as well as the rendered events.
     */
    @Test
    public void testSendBuffer() throws Exception {
        // -----------------------------------------------------------------
        // 1. Mock the layout used for the e‑mail body
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Layout<Object> bodyLayout = Mockito.mock(Layout.class);
        Mockito.when(bodyLayout.getFileHeader()).thenReturn("FILE_HEADER\n");
        Mockito.when(bodyLayout.getPresentationHeader()).thenReturn("PRES_HEADER\n");
        Mockito.when(bodyLayout.getPresentationFooter()).thenReturn("PRES_FOOTER\n");
        Mockito.when(bodyLayout.getFileFooter()).thenReturn("FILE_FOOTER\n");
        Mockito.when(bodyLayout.getContentType()).thenReturn("text/plain");
        // each event is rendered as a single line
        Mockito.when(bodyLayout.doLayout(Mockito.any()))
                .thenReturn("EVENT_LINE\n");

        // -----------------------------------------------------------------
        // 2. Mock the layout used for the e‑mail subject (contains a newline)
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Layout<Object> subjectLayout = Mockito.mock(Layout.class);
        Mockito.when(subjectLayout.doLayout(Mockito.any()))
                .thenReturn("Subject line with newline\nand more");

        // -----------------------------------------------------------------
        // 3. Create a dummy Jakarta Mail Session (no real transport will be used)
        // -----------------------------------------------------------------
        Session session = Session.getInstance(new Properties());

        // -----------------------------------------------------------------
        // 4. Instantiate a concrete appender that exposes the protected method
        // -----------------------------------------------------------------
        TestableSMTPAppender appender = new TestableSMTPAppender();
        appender.layout = bodyLayout;
        appender.subjectLayout = subjectLayout;
        appender.session = session;
        appender.from = "from@example.com";

        // -----------------------------------------------------------------
        // 5. Fill a CyclicBuffer with a single event
        // -----------------------------------------------------------------
        CyclicBuffer<Object> buffer = new CyclicBuffer<>(2);
        buffer.add("event-1");

        // -----------------------------------------------------------------
        // 6. Mock the static Transport.send(...) method and capture the message
        // -----------------------------------------------------------------
        try (MockedStatic<Transport> mockedTransport = Mockito.mockStatic(Transport.class)) {
            appender.sendBuffer(buffer, "event-1");

            ArgumentCaptor<MimeMessage> messageCaptor = ArgumentCaptor.forClass(MimeMessage.class);
            mockedTransport.verify(() -> Transport.send(messageCaptor.capture()));
            MimeMessage sentMessage = messageCaptor.getValue();

            // -----------------------------------------------------------------
            // 7. Assertions on the generated MimeMessage
            // -----------------------------------------------------------------
            // Subject must be truncated before the first newline
            assertEquals("Subject line with newline", sentMessage.getSubject());

            // From address must be set
            assertEquals("from@example.com", ((InternetAddress) sentMessage.getFrom()[0]).getAddress());

            // Recipients must contain the address supplied by parseAddress()
            assertEquals(1, sentMessage.getAllRecipients().length);
            assertEquals("to@example.com", ((InternetAddress) sentMessage.getAllRecipients()[0]).getAddress());

            // Content must be a multipart with a single text part containing all headers/footers
            Object content = sentMessage.getContent();
            assertTrue(content instanceof MimeMultipart);
            MimeMultipart multipart = (MimeMultipart) content;
            assertEquals(1, multipart.getCount());

            String body = (String) multipart.getBodyPart(0).getContent();
            // The body should contain the concatenated headers/footers and the rendered event
            String expectedBody = ""
                    + "FILE_HEADER\n"
                    + "PRES_HEADER\n"
                    + "EVENT_LINE\n"
                    + "PRES_FOOTER\n"
                    + "FILE_FOOTER\n";
            assertEquals(expectedBody, body);
        }
    }

    /**
     * Minimal concrete subclass that makes {@code sendBuffer} callable and
     * supplies a deterministic list of destination addresses.
     */
    private static class TestableSMTPAppender extends SMTPAppenderBase<Object> {

        // expose the protected fields for the test
        Layout<Object> layout;
        Layout<Object> subjectLayout;
        Session session;
        String from;

        @Override
        protected void start() {
            // no‑op – we do not need the full start‑up logic for this test
        }

        @Override
        protected java.util.List<InternetAddress> parseAddress(Object event) {
            try {
                return Collections.singletonList(new InternetAddress("to@example.com"));
            } catch (AddressException e) {
                throw new RuntimeException(e);
            }
        }

        // The protected fields in the superclass are accessed directly by the
        // test code (they are package‑private in this test class's package).
        // No further overrides are required.
    }
}
