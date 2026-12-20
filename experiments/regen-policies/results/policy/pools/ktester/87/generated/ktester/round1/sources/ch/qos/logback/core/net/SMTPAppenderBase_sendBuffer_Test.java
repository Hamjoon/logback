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
import static org.mockito.ArgumentMatchers.*;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.ContextBase;
// import ch.qos.logback.core.pattern.PatternLayout;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_sendBuffer_Test {

    private TestSMTPAppender appender;

    @Mock
//     private Layout<String> layout;

    @Mock
//     private Layout<String> subjectLayout;

    @Mock
//     private EventEvaluator<String> evaluator;

    private Session session;

    /**
     * Delegating wrapper used in a few tests to verify protected logging
     * methods.
     */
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

//         @Override
//         protected Layout<String> makeSubjectLayout(String subjectStr) {
//             return delegate.makeSubjectLayout(subjectStr);
//         }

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
     * Concrete appender used only for testing.  Most abstract methods have
     * trivial implementations because the tests focus on {@code sendBuffer}.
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

        /**
         * Return a minimal {@link PatternLayout} that is fully initialised.
         * This prevents the NPE that occurred when the original implementation
         * returned {@code null}.
         */
//         @Override
//         protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
//             PatternLayout pl = new PatternLayout();
//             pl.setPattern(toPattern);
//             // The appender already has a context; reuse it.
//             pl.setContext(getContext());
//             pl.start();
//             return pl;
//         }

//         @Override
//         protected Layout<String> makeSubjectLayout(String subjectStr) {
//             // Subject layout is supplied by the test via {@code setSubjectLayout},
//             // so we simply return {@code null} here.
//             return null;
//         }

        // -----------------------------------------------------------------
        // Helper setters needed for the test suite (the original base class
        // does not expose public setters for these fields).
        // -----------------------------------------------------------------
//         public void setSubjectLayout(Layout<String> subjectLayout) {
//             this.subjectLayout = subjectLayout;
//         }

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
//         @Override
//         public void setSubjectLayout(Layout<String> subjectLayout) {
//             super.setSubjectLayout(subjectLayout);
//         }

        @Override
        public void setSession(Session session) {
            super.setSession(session);
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        Properties props = new Properties();
        session = Session.getInstance(props);
        // -----------------------------------------------------------------
        // 1️⃣  Create a plain TestSMTPAppender, give it a Context and configure
        //     the basic properties (layout, subject layout, session, from, to).
        // -----------------------------------------------------------------
        appender = new TestSMTPAppender();
        // <-- crucial fix
        appender.setContext(new ContextBase());
        appender.setLayout(layout);
        appender.setSubjectLayout(subjectLayout);
        appender.setSession(session);
        appender.setFrom("sender@example.com");
        appender.addTo("receiver@example.com");
        // -----------------------------------------------------------------
        // 2️⃣  Stub the layout behaviour.
        // -----------------------------------------------------------------
        when(layout.getFileHeader()).thenReturn("FILE-HEADER\n");
        when(layout.getPresentationHeader()).thenReturn("PRES-HEADER\n");
        when(layout.getPresentationFooter()).thenReturn("\nPRES-FOOTER");
        when(layout.getFileFooter()).thenReturn("\nFILE-FOOTER");
        when(layout.getContentType()).thenReturn("text/plain");
        // Subject layout must be truncated at the first newline.
        when(subjectLayout.doLayout(anyString())).thenReturn("Test Subject\nExtra line");
        // -----------------------------------------------------------------
        // 3️⃣  Re‑create the appender as a spy for the actual tests.
        // -----------------------------------------------------------------
        appender = spy(new SpyableSMTPAppender());
        // ensure context again
        appender.setContext(new ContextBase());
        appender.setLayout(layout);
        appender.setSubjectLayout(subjectLayout);
        appender.setSession(session);
        appender.setFrom("sender@example.com");
        appender.addTo("receiver@example.com");
        // Re‑stub layout methods for the spy instance (the previous stubs are still
        // valid, but we repeat them for clarity).
        when(layout.getFileHeader()).thenReturn("FILE-HEADER\n");
        when(layout.getPresentationHeader()).thenReturn("PRES-HEADER\n");
        when(layout.getPresentationFooter()).thenReturn("\nPRES-FOOTER");
        when(layout.getFileFooter()).thenReturn("\nFILE-FOOTER");
        when(layout.getContentType()).thenReturn("text/plain");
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
        noRecipientAppender.setContext(new ContextBase());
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
    void sendBuffer_noRecipients_logsInfoAndSkipsSend() throws Exception {
        SpyableSMTPAppender noRecipientAppender = spy(new SpyableSMTPAppender());
        noRecipientAppender.setContext(new ContextBase());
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
            verify(noRecipientAppender, times(1)).addInfo(contains("Empty destination address"));
        }
    }

    @Test
    void sendBuffer_nonTextualContent_usesSetContent() throws Exception {
        when(layout.getContentType()).thenReturn("application/octet-stream");
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        buffer.add("binary-event");
        try (MockedStatic<Transport> transportMock = mockStatic(Transport.class)) {
            appender.sendBuffer(buffer, "last-event");
            ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
            transportMock.verify(() -> Transport.send(captor.capture()), times(1));
            MimeMessage message = captor.getValue();
            Multipart multipart = (Multipart) message.getContent();
            BodyPart part = multipart.getBodyPart(0);
            assertTrue(part.getContentType().startsWith("application/octet-stream"));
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
            verify(appender, times(1)).addError(contains("Error occurred while sending e-mail notification."), any(MessagingException.class));
        }
    }
}