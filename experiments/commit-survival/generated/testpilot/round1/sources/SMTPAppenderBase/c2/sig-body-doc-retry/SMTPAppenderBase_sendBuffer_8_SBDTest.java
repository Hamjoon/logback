package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import jakarta.mail.Address;
import jakarta.mail.Message;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

import static org.junit.Assert.*;

public class SMTPAppenderBase_sendBuffer_8_SBDTest {

    /**
     * Concrete subclass that makes {@code sendBuffer} visible and overrides
     * address‑parsing related methods so that no real e‑mail infrastructure is needed.
     */
    private static class TestAppender extends SMTPAppenderBase<Object> {

        TestAppender() {
            // make the appender think it is started – required for some internal checks
            this.started = true;
        }

        // expose the protected method for the test
        void exposeSendBuffer(CyclicBuffer<Object> cb, Object lastEvent) {
            super.sendBuffer(cb, lastEvent);
        }

        // Return a single, deterministic recipient address
        @Override
        protected List<InternetAddress> parseAddress(Object event) {
            try {
                return Collections.singletonList(new InternetAddress("test@example.com"));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        // No‑op – we do not need to modify the message before sending
        @Override
        protected void updateMimeMsg(MimeMessage mimeMsg, CyclicBuffer<Object> cb, Object lastEventObject) {
            // intentionally empty
        }

        // Required abstract methods from SMTPAppenderBase
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            PatternLayout pl = new PatternLayout();
            pl.setPattern(pattern);
            pl.setContext(getContext());
            pl.start();
            return pl;
        }

        @Override
        protected Layout<Object> makeNewFromPatternLayout(String pattern) {
            PatternLayout pl = new PatternLayout();
            pl.setPattern(pattern);
            pl.setContext(getContext());
            pl.start();
            return pl;
        }
    }

    @Test
    public void testSendBuffer() throws Exception {
        // --------------------------------------------------------------------
        // Mock layout and subject layout
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Layout<Object> layout = Mockito.mock(Layout.class);
        @SuppressWarnings("unchecked")
        Layout<Object> subjectLayout = Mockito.mock(Layout.class);

        // Header / footer strings
        Mockito.when(layout.getFileHeader()).thenReturn("FILE_HEADER\n");
        Mockito.when(layout.getPresentationHeader()).thenReturn("PRES_HEADER\n");
        Mockito.when(layout.getPresentationFooter()).thenReturn("\nPRES_FOOTER");
        Mockito.when(layout.getFileFooter()).thenReturn("\nFILE_FOOTER");
        Mockito.when(layout.getContentType()).thenReturn("text/plain");

        // Each event is rendered as its toString() plus a newline
        Mockito.when(layout.doLayout(Mockito.any()))
                .thenAnswer(invocation -> invocation.getArgument(0).toString() + "\n");

        // Subject layout returns a string containing a newline – the appender must truncate it
        Mockito.when(subjectLayout.doLayout(Mockito.any())).thenReturn("MySubject\nIgnore this part");

        // --------------------------------------------------------------------
        // Prepare the appender
        // --------------------------------------------------------------------
        TestAppender appender = new TestAppender();
        appender.setLayout(layout);
        appender.setSubjectLayout(subjectLayout);
        appender.setCharsetEncoding("UTF-8");
        // a minimal Session – we never really connect because Transport.send is mocked
        Session session = Session.getInstance(new Properties());
        appender.setSession(session);
        // leave 'from' null so that MimeMessage.setFrom() uses the default address

        // --------------------------------------------------------------------
        // Fill a cyclic buffer with two events
        // --------------------------------------------------------------------
        CyclicBuffer<Object> cb = new CyclicBuffer<>(5);
        cb.add("eventA");
        cb.add("eventB");

        // --------------------------------------------------------------------
        // Mock static Transport.send to capture the MimeMessage without sending
        // --------------------------------------------------------------------
        try (MockedStatic<Transport> mockedTransport = Mockito.mockStatic(Transport.class)) {
            ArgumentCaptor<Message> messageCaptor = ArgumentCaptor.forClass(Message.class);
            mockedTransport.when(() -> Transport.send(messageCaptor.capture()))
                    .thenAnswer(invocation -> null); // no‑op

            // ----------------------------------------------------------------
            // Invoke the method under test
            // ----------------------------------------------------------------
            appender.exposeSendBuffer(cb, "lastEventObject");

            // ----------------------------------------------------------------
            // Verify that Transport.send was called exactly once
            // ----------------------------------------------------------------
            mockedTransport.verify(() -> Transport.send(Mockito.any(Message.class)), Mockito.times(1));

            // ----------------------------------------------------------------
            // Inspect the captured MimeMessage
            // ----------------------------------------------------------------
            Message sentMsg = messageCaptor.getValue();
            assertNotNull("Message should have been captured", sentMsg);
            assertTrue("Message should be a MimeMessage", sentMsg instanceof MimeMessage);
            MimeMessage mimeMsg = (MimeMessage) sentMsg;

            // Subject must be truncated before the newline
            assertEquals("MySubject", mimeMsg.getSubject());

            // Recipients must contain the address supplied by parseAddress()
            Address[] to = mimeMsg.getRecipients(Message.RecipientType.TO);
            assertNotNull(to);
            assertEquals(1, to.length);
            assertEquals("test@example.com", ((InternetAddress) to[0]).getAddress());

            // ----------------------------------------------------------------
            // Verify the body content (textual part)
            // ----------------------------------------------------------------
            Object content = mimeMsg.getContent();
            assertTrue("Content should be a Multipart", content instanceof Multipart);
            Multipart mp = (Multipart) content;
            assertEquals(1, mp.getCount());

            Part part = mp.getBodyPart(0);
            String body = (String) part.getContent();

            // Build the expected body string
            StringBuilder expected = new StringBuilder();
            expected.append("FILE_HEADER\n");
            expected.append("PRES_HEADER\n");
            expected.append("eventA\n");
            expected.append("eventB\n");
            expected.append("\nPRES_FOOTER");
            expected.append("\nFILE_FOOTER");

            assertEquals(expected.toString(), body);
        }
    }
}
