package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import jakarta.mail.Message;
import jakarta.mail.Multipart;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;

import java.util.Collections;
import java.util.List;
import java.util.Properties;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SMTPAppenderBase_sendBuffer_8_SBDTest {

    /**
     * Concrete subclass of {@link SMTPAppenderBase} that supplies the minimal
     * abstract implementations required for the test.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }

        @Override
        protected Layout<Object> makeSubjectLayout() {
            // not used – we set the subject layout explicitly in the test
            return null;
        }

        @Override
        protected List<InternetAddress> parseAddress(Object eventObject) {
            try {
                // Return a single, deterministic recipient address
                return Collections.singletonList(new InternetAddress("test@example.com"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /**
         * New abstract method introduced in recent Logback versions.
         * For the purpose of this test we simply return {@code null}
         * because the “to” pattern is never used.
         */
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }
    }

    @Test
    public void testSendBuffer() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a cyclic buffer with two dummy events
        // -----------------------------------------------------------------
        CyclicBuffer<Object> cb = new CyclicBuffer<>(5);
        Object ev1 = "event1";
        Object ev2 = "event2";
        cb.add(ev1);
        cb.add(ev2);

        // -----------------------------------------------------------------
        // 2. Mock the layout used for the message body
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Layout<Object> layout = Mockito.mock(Layout.class);
        Mockito.when(layout.getFileHeader()).thenReturn("FILE_HEADER\n");
        Mockito.when(layout.getPresentationHeader()).thenReturn("PRES_HEADER\n");
        Mockito.when(layout.getPresentationFooter()).thenReturn("\nPRES_FOOTER");
        Mockito.when(layout.getFileFooter()).thenReturn("\nFILE_FOOTER");
        Mockito.when(layout.getContentType()).thenReturn("text/plain");
        // each event is rendered as "LINE:<event>"
        Mockito.when(layout.doLayout(ev1)).thenReturn("LINE:" + ev1 + "\n");
        Mockito.when(layout.doLayout(ev2)).thenReturn("LINE:" + ev2 + "\n");

        // -----------------------------------------------------------------
        // 3. Mock the layout used for the subject line (contains a newline)
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Layout<Object> subjectLayout = Mockito.mock(Layout.class);
        Mockito.when(subjectLayout.doLayout(ev2)).thenReturn("SubjectLine\nSecondLine");

        // -----------------------------------------------------------------
        // 4. Create a real JavaMail Session (no network activity)
        // -----------------------------------------------------------------
        Session session = Session.getInstance(new Properties());

        // -----------------------------------------------------------------
        // 5. Assemble the appender under test
        // -----------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setLayout(layout);
        appender.setSubjectLayout(subjectLayout);
        appender.setSession(session);
        appender.setCharsetEncoding("UTF-8"); // default charset for the test

        // -----------------------------------------------------------------
        // 6. Capture the MimeMessage passed to Transport.send via a static mock
        // -----------------------------------------------------------------
        try (MockedStatic<Transport> transportMock = Mockito.mockStatic(Transport.class)) {
            ArgumentCaptor<MimeMessage> messageCaptor = ArgumentCaptor.forClass(MimeMessage.class);
            transportMock.when(() -> Transport.send(messageCaptor.capture()))
                         .thenAnswer(invocation -> null); // no‑op

            // -----------------------------------------------------------------
            // 7. Invoke the method under test
            // -----------------------------------------------------------------
            appender.sendBuffer(cb, ev2);

            // -----------------------------------------------------------------
            // 8. Verify that Transport.send was called exactly once
            // -----------------------------------------------------------------
            transportMock.verify(() -> Transport.send(Mockito.any(MimeMessage.class)), Mockito.times(1));

            // -----------------------------------------------------------------
            // 9. Inspect the captured MimeMessage
            // -----------------------------------------------------------------
            MimeMessage sentMsg = messageCaptor.getValue();
            assertNotNull("MimeMessage should have been captured", sentMsg);

            // Subject must be truncated at the first newline
            assertEquals("SubjectLine", sentMsg.getSubject());

            // Recipients must contain the address supplied by parseAddress()
            InternetAddress[] toAddrs = (InternetAddress[]) sentMsg.getRecipients(Message.RecipientType.TO);
            assertNotNull(toAddrs);
            assertThat(toAddrs.length, is(1));
            assertEquals("test@example.com", toAddrs[0].getAddress());

            // The content must be a multipart with a single text body part
            Object content = sentMsg.getContent();
            assertTrue(content instanceof Multipart);
            Multipart mp = (Multipart) content;
            assertEquals(1, mp.getCount());

            // Verify the body part text
            MimeBodyPart part = (MimeBodyPart) mp.getBodyPart(0);
            String expectedBody = new StringBuilder()
                    .append("FILE_HEADER\n")
                    .append("PRES_HEADER\n")
                    .append("LINE:event1\n")
                    .append("LINE:event2\n")
                    .append("\nPRES_FOOTER")
                    .append("\nFILE_FOOTER")
                    .toString();
            assertEquals(expectedBody, part.getContent().toString().trim());
        }
    }
}
