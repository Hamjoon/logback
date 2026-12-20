package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import jakarta.mail.internet.MimeMultipart;
import static org.mockito.ArgumentMatchers.*;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_sendBuffer_Test {

    private TestSMTPAppender appender;

    @Mock
    private Layout<String> layout;

    @Mock
    private Layout<String> subjectLayout;

    @Mock
    private EventEvaluator<String> evaluator;

    private Session session;

    private static class SpyAppender extends SMTPAppenderBase<String> {

        private final SMTPAppenderBase<String> delegate;

        SpyAppender(SMTPAppenderBase<String> delegate) {
            this.delegate = delegate;
        }

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return delegate.eventMarksEndOfLife(eventObject);
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            delegate.fillBuffer(cb, sbuf);
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            delegate.subAppend(cb, eventObject);
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            return delegate.makeNewToPatternLayout(toPattern);
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            return delegate.makeSubjectLayout(subjectStr);
        }

        @Override
        public void addInfo(String msg) {
            super.addInfo(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            super.addError(msg, ex);
        }
    }

    /**
     * Concrete appender used only for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // Concatenate the string representation of each buffered event.
            for (int i = 0; i < cb.length(); i++) {
                sbuf.append(cb.get(i));
            }
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // Not needed for the sendBuffer tests.
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            return null;
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            return null;
        }

        // -----------------------------------------------------------------
        // Helper setters needed for the test suite (the original base class
        // does not expose public setters for these fields).
        // -----------------------------------------------------------------
        public void setSubjectLayout(Layout<String> subjectLayout) {
            this.subjectLayout = subjectLayout;
        }

        public void setSession(Session session) {
            this.session = session;
        }
    }

    /**
     * Subclass that makes the protected logging methods public for verification.
     */
    private static class SpyableSMTPAppender extends TestSMTPAppender {

        @Override
        public void addInfo(String msg) {
            super.addInfo(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            super.addError(msg, ex);
        }

        // expose the same setters as TestSMTPAppender (they are already public,
        // but we keep the methods here for clarity)
        @Override
        public void setSubjectLayout(Layout<String> subjectLayout) {
            super.setSubjectLayout(subjectLayout);
        }

        @Override
        public void setSession(Session session) {
            super.setSession(session);
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        Properties props = new Properties();
        session = Session.getInstance(props);
        // First appender instance (will be overwritten later, but kept for completeness)
        appender = new TestSMTPAppender();
        appender.setLayout(layout);
        appender.setSubjectLayout(subjectLayout);
        appender.setSession(session);
        appender.setFrom("sender@example.com");
        appender.addTo("receiver@example.com");
        when(layout.getFileHeader()).thenReturn("FILE-HEADER\n");
        when(layout.getPresentationHeader()).thenReturn("PRES-HEADER\n");
        when(layout.getPresentationFooter()).thenReturn("\nPRES-FOOTER");
        when(layout.getFileFooter()).thenReturn("\nFILE-FOOTER");
        when(layout.getContentType()).thenReturn("text/plain");
        when(subjectLayout.doLayout(anyString())).thenReturn("Test Subject\nExtra line");
        // Re‑create the appender as a spy for the actual tests
        appender = spy(new SpyableSMTPAppender());
        appender.setLayout(layout);
        appender.setSubjectLayout(subjectLayout);
        appender.setSession(session);
        appender.setFrom("sender@example.com");
        appender.addTo("receiver@example.com");
        // Re‑stub layout methods for the spy instance
        when(layout.getFileHeader()).thenReturn("FILE-HEADER\n");
        when(layout.getPresentationHeader()).thenReturn("PRES-HEADER\n");
        when(layout.getPresentationFooter()).thenReturn("\nPRES-FOOTER");
        when(layout.getFileFooter()).thenReturn("\nFILE-FOOTER");
        when(layout.getContentType()).thenReturn("text/plain");
        // Under test must truncate at the first newline.
        when(subjectLayout.doLayout(anyString())).thenReturn("Test Subject\nExtra line");
    }

    @Test
    void sendBuffer_buildsAndSendsMimeMessage() throws Exception {
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        buffer.add("event-1");
        buffer.add("event-2");
        buffer.add("event-3");
        try (MockedStatic<Transport> transportMock = mockStatic(Transport.class)) {
            appender.sendBuffer(buffer, "last-event");
            ArgumentCaptor<MimeMessage> messageCaptor = ArgumentCaptor.forClass(MimeMessage.class);
            transportMock.verify(() -> Transport.send(messageCaptor.capture()), times(1));
            MimeMessage sentMessage = messageCaptor.getValue();
            assertEquals("Test Subject", sentMessage.getSubject());
            Address[] from = sentMessage.getFrom();
            assertNotNull(from);
            assertEquals(1, from.length);
            assertEquals(new InternetAddress("sender@example.com"), from[0]);
            Address[] to = sentMessage.getRecipients(Message.RecipientType.TO);
            assertNotNull(to);
            assertEquals(1, to.length);
            assertEquals(new InternetAddress("receiver@example.com"), to[0]);
            Object content = sentMessage.getContent();
            assertTrue(content instanceof Multipart, "Message content should be a Multipart");
            Multipart multipart = (Multipart) content;
            assertEquals(1, multipart.getCount());
            BodyPart part = multipart.getBodyPart(0);
            String body = (String) part.getContent();
            String expectedBody = "FILE-HEADER\n" + "PRES-HEADER\n" + "event-1event-2event-3" + "\nPRES-FOOTER" + "\nFILE-FOOTER";
            assertEquals(expectedBody, body);
        }
    }

    @Test
    void sendBuffer_withoutRecipientLogsInfoAndDoesNotSend() throws Exception {
        TestSMTPAppender noRecipientAppender = new TestSMTPAppender();
        noRecipientAppender.setLayout(layout);
        noRecipientAppender.setSubjectLayout(subjectLayout);
        noRecipientAppender.setSession(session);
        noRecipientAppender.setFrom("sender@example.com");
        when(layout.getFileHeader()).thenReturn(null);
        when(layout.getPresentationHeader()).thenReturn(null);
        when(layout.getPresentationFooter()).thenReturn(null);
        when(layout.getFileFooter()).thenReturn(null);
        when(layout.getContentType()).thenReturn("text/plain");
        when(subjectLayout.doLayout(anyString())).thenReturn("Subject");
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        buffer.add("event");
        try (MockedStatic<Transport> transportMock = mockStatic(Transport.class)) {
            noRecipientAppender.sendBuffer(buffer, "event");
            transportMock.verifyNoInteractions();
            SpyAppender spyAppender = spy(new SpyAppender(noRecipientAppender));
            spyAppender.sendBuffer(buffer, "event");
            verify(spyAppender, times(1)).addInfo(contains("Empty destination address"));
        }
    }

    @Test
    void sendBuffer_normalFlow_buildsAndSendsMimeMessage() throws Exception {
        // -------------------------------------------------------------
        // 4️⃣  Prepare a CyclicBuffer with a few dummy events.
        // -------------------------------------------------------------
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        buffer.add("event-1");
        buffer.add("event-2");
        buffer.add("event-3");
        // -------------------------------------------------------------
        // 5️⃣  Mock the static Transport.send method.
        // -------------------------------------------------------------
        try (MockedStatic<Transport> transportMock = mockStatic(Transport.class)) {
            // Act
            appender.sendBuffer(buffer, "last-event");
            // ---------------------------------------------------------
            // 6️⃣  Capture the MimeMessage handed to Transport.
            // ---------------------------------------------------------
            ArgumentCaptor<MimeMessage> messageCaptor = ArgumentCaptor.forClass(MimeMessage.class);
            transportMock.verify(() -> Transport.send(messageCaptor.capture()), times(1));
            MimeMessage sentMessage = messageCaptor.getValue();
            // ---------------------------------------------------------
            // 7️⃣  Assertions on the constructed MimeMessage.
            // ---------------------------------------------------------
            // Subject must be truncated at the first newline.
            assertEquals("Test Subject", sentMessage.getSubject());
            // From address
            Address[] from = sentMessage.getFrom();
            assertNotNull(from);
            assertEquals(1, from.length);
            assertEquals(new InternetAddress("sender@example.com"), from[0]);
            // Recipients (TO)
            Address[] to = sentMessage.getRecipients(Message.RecipientType.TO);
            assertNotNull(to);
            assertEquals(1, to.length);
            assertEquals(new InternetAddress("receiver@example.com"), to[0]);
            // Body content – should be a multipart with a single part.
            Object content = sentMessage.getContent();
            assertTrue(content instanceof Multipart, "Message content should be a Multipart");
            Multipart multipart = (Multipart) content;
            assertEquals(1, multipart.getCount());
            BodyPart part = multipart.getBodyPart(0);
            String body = (String) part.getContent();
            // Expected body is the concatenation of layout fragments and buffered events.
            String expectedBody = "FILE-HEADER\n" + "PRES-HEADER\n" + "event-1event-2event-3" + "\nPRES-FOOTER" + "\nFILE-FOOTER";
            assertEquals(expectedBody, body);
        }
    }

    @Test
    void sendBuffer_noRecipients_logsInfoAndSkipsSend() throws Exception {
        // Build a fresh appender without calling {@code addTo}.
        SpyableSMTPAppender noRecipientAppender = spy(new SpyableSMTPAppender());
        noRecipientAppender.setLayout(layout);
        noRecipientAppender.setSubjectLayout(subjectLayout);
        noRecipientAppender.setSession(session);
        noRecipientAppender.setFrom("sender@example.com");
        // Minimal stubbing for layout (null headers are acceptable for this test).
        when(layout.getFileHeader()).thenReturn(null);
        when(layout.getPresentationHeader()).thenReturn(null);
        when(layout.getPresentationFooter()).thenReturn(null);
        when(layout.getFileFooter()).thenReturn(null);
        when(layout.getContentType()).thenReturn("text/plain");
        when(subjectLayout.doLayout(anyString())).thenReturn("Subject");
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        buffer.add("event");
        try (MockedStatic<Transport> transportMock = mockStatic(Transport.class)) {
            noRecipientAppender.sendBuffer(buffer, "event");
            // Transport.send must never be invoked.
            transportMock.verifyNoInteractions();
            // Verify that an informational log about empty destination address was emitted.
            verify(noRecipientAppender, times(1)).addInfo(contains("Empty destination address"));
        }
    }

    @Test
    void sendBuffer_nonTextualContent_usesSetContent() throws Exception {
        // Change the content type to a non‑textual one.
        when(layout.getContentType()).thenReturn("application/octet-stream");
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        buffer.add("binary-event");
        try (MockedStatic<Transport> transportMock = mockStatic(Transport.class)) {
            appender.sendBuffer(buffer, "last-event");
            ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
            transportMock.verify(() -> Transport.send(captor.capture()), times(1));
            MimeMessage message = captor.getValue();
            // Verify body part content type.
            Multipart multipart = (Multipart) message.getContent();
            BodyPart part = multipart.getBodyPart(0);
            assertTrue(part.getContentType().startsWith("application/octet-stream"));
            // The content itself should be the concatenated string.
            assertEquals("binary-event", part.getContent());
        }
    }

    @Test
    void sendBuffer_transportThrows_logsError() throws Exception {
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        buffer.add("event");
        try (MockedStatic<Transport> transportMock = mockStatic(Transport.class)) {
            transportMock.when(() -> Transport.send(any(MimeMessage.class))).thenThrow(new MessagingException("simulated failure"));
            appender.sendBuffer(buffer, "event");
            // Verify that addError was called with a message containing the expected text.
            verify(appender, times(1)).addError(contains("Error occurred while sending e-mail notification."), any(MessagingException.class));
        }
    }
}
