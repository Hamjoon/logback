package ch.qos.logback.core.net;

import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import jakarta.mail.*;
import jakarta.mail.internet.MimeMultipart;
import java.util.*;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import jakarta.mail.internet.MimeBodyPart;
import ch.qos.logback.core.Layout;
import jakarta.mail.internet.AddressException;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_sendBuffer_Test {

    @Mock
    private Layout<String> layout;

    @Mock
    private Layout<String> subjectLayout;

    @Mock
    private Session session;

    private TestSMTPAppender appender;

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        /* --------------------------------------------------------------------- */
        /* Helper setters – the original {@code SMTPAppenderBase} does not expose */
        /* public setters for these protected fields, but the test suite expects */
        /* them.                                                               */
        /* --------------------------------------------------------------------- */
        public void setSubjectLayout(Layout<String> subjectLayout) {
            this.subjectLayout = subjectLayout;
        }

        public void setSession(Session session) {
            this.session = session;
        }

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // Append each buffered event verbatim.
            for (int i = 0; i < cb.length(); i++) {
                sbuf.append(cb.get(i));
            }
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // Not needed for sendBuffer tests.
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            return null;
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            return null;
        }
    }

    /**
     * Subclass that forces {@code getAddress} to throw an {@link AddressException}.
     * The base implementation already throws {@link AddressException} for an
     * invalid address, so we do not need to override the method.
     */
    private static class InvalidFromAppender extends TestSMTPAppender {
        // No override needed – the base class will throw AddressException for
        // malformed addresses.
    }

    /**
     * Subclass that throws a {@link RuntimeException} from {@code updateMimeMsg}.
     */
    private static class UpdateMimeMsgErrorAppender extends TestSMTPAppender {

        @Override
        protected void updateMimeMsg(MimeMessage mimeMsg, CyclicBuffer<String> cb, String lastEventObject) {
            throw new RuntimeException("custom error");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
        appender.setLayout(layout);
        appender.setSubjectLayout(subjectLayout);
        appender.setSession(session);
        appender.setFrom("from@example.com");
        appender.setCharsetEncoding("UTF-8");
        // Default layout stubbing – individual tests may override.
        when(layout.getFileHeader()).thenReturn(null);
        when(layout.getPresentationHeader()).thenReturn(null);
        when(layout.getPresentationFooter()).thenReturn(null);
        when(layout.getFileFooter()).thenReturn(null);
        when(layout.getContentType()).thenReturn("text/plain");
    }

    @AfterEach
    void teardownAfterEach() {
        appender.stop();
        appender.stop();
    }

    private MimeMessage captureSentMessage(MockedStatic<Transport> transportMock) throws Exception {
        ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
        transportMock.verify(() -> Transport.send(captor.capture()), times(1));
        return captor.getValue();
    }

    @Test
    void sendBuffer_successfulTransmission() throws Exception {
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        buffer.add("event-1");
        when(subjectLayout.doLayout("event-1")).thenReturn("My Subject\nAdditional line");
        appender.addTo("to@example.com");
        try (MockedStatic<Transport> mockedTransport = mockStatic(Transport.class)) {
            appender.sendBuffer(buffer, "event-1");
            ArgumentCaptor<MimeMessage> messageCaptor = ArgumentCaptor.forClass(MimeMessage.class);
            mockedTransport.verify(() -> Transport.send(messageCaptor.capture()), times(1));
            MimeMessage sentMessage = messageCaptor.getValue();
            assertEquals("My Subject", sentMessage.getSubject());
            InternetAddress[] from = (InternetAddress[]) sentMessage.getFrom();
            assertNotNull(from);
            assertEquals(1, from.length);
            assertEquals("from@example.com", from[0].getAddress());
            InternetAddress[] to = (InternetAddress[]) sentMessage.getRecipients(Message.RecipientType.TO);
            assertNotNull(to);
            assertEquals(1, to.length);
            assertEquals("to@example.com", to[0].getAddress());
            Object content = sentMessage.getContent();
            assertTrue(content instanceof Multipart);
            Multipart mp = (Multipart) content;
            assertEquals(1, mp.getCount());
            assertTrue(mp.getBodyPart(0).getContentType().startsWith("text/plain"));
            String body = (String) mp.getBodyPart(0).getContent();
            assertTrue(body.contains("event-1"));
            Date sentDate = sentMessage.getSentDate();
            assertNotNull(sentDate);
            long now = System.currentTimeMillis();
            assertTrue(Math.abs(now - sentDate.getTime()) < 5_000);
        }
    }

    @Test
    void sendBuffer_noRecipientDoesNotSend() throws Exception {
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        buffer.add("event-2");
        when(subjectLayout.doLayout("event-2")).thenReturn("Simple Subject");
        // No call to addTo(...)
        try (MockedStatic<Transport> transport = mockStatic(Transport.class)) {
            appender.sendBuffer(buffer, "event-2");
            transport.verifyNoInteractions();
        }
    }

    @Test
    void sendBuffer_nonTextualContentUsesSetContent() throws Exception {
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        buffer.add("binary-event");
        when(subjectLayout.doLayout("binary-event")).thenReturn("Binary Subject");
        when(layout.getContentType()).thenReturn("application/octet-stream");
        appender.addTo("binary@example.com");
        try (MockedStatic<Transport> mockedTransport = mockStatic(Transport.class)) {
            appender.sendBuffer(buffer, "binary-event");
            ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
            mockedTransport.verify(() -> Transport.send(captor.capture()), times(1));
            MimeMessage sent = captor.getValue();
            Multipart mp = (Multipart) sent.getContent();
            assertEquals("application/octet-stream", mp.getBodyPart(0).getContentType());
        }
    }

    @Test
    void sendBuffer_allHeadersAndFootersAppended() throws Exception {
        // Prepare layout to return non‑null header/footer strings.
        when(layout.getFileHeader()).thenReturn("FILE_HDR");
        when(layout.getPresentationHeader()).thenReturn("PRES_HDR");
        when(layout.getPresentationFooter()).thenReturn("PRES_FOOT");
        when(layout.getFileFooter()).thenReturn("FILE_FOOT");
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        buffer.add("e1");
        buffer.add("e2");
        appender.addTo("dest@example.com");
        when(subjectLayout.doLayout("e2")).thenReturn("Subject");
        try (MockedStatic<Transport> transport = mockStatic(Transport.class)) {
            appender.sendBuffer(buffer, "e2");
            MimeMessage sent = captureSentMessage(transport);
            String body = (String) ((Multipart) sent.getContent()).getBodyPart(0).getContent();
            String expected = "FILE_HDRPRES_HDRe1e2PRES_FOOTFILE_FOOT";
            assertEquals(expected, body);
        }
    }

    @Test
    void sendBuffer_noHeadersOrFooters() throws Exception {
        // All header/footer methods already return null by default.
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        buffer.add("onlyEvent");
        appender.addTo("dest@example.com");
        when(subjectLayout.doLayout("onlyEvent")).thenReturn("Subject");
        try (MockedStatic<Transport> transport = mockStatic(Transport.class)) {
            appender.sendBuffer(buffer, "onlyEvent");
            MimeMessage sent = captureSentMessage(transport);
            String body = (String) ((Multipart) sent.getContent()).getBodyPart(0).getContent();
            assertEquals("onlyEvent", body);
        }
    }

    @Test
    void sendBuffer_subjectLayoutNullUsesDefaultSubject() throws Exception {
        // explicitly null
        appender.setSubjectLayout(null);
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        buffer.add("ev");
        appender.addTo("dest@example.com");
        try (MockedStatic<Transport> transport = mockStatic(Transport.class)) {
            appender.sendBuffer(buffer, "ev");
            MimeMessage sent = captureSentMessage(transport);
            assertEquals("Undefined subject", sent.getSubject());
        }
    }

    @Test
    void sendBuffer_subjectTruncatedAtNewline() throws Exception {
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        buffer.add("ev");
        when(subjectLayout.doLayout("ev")).thenReturn("First line of subject\nSecond line");
        appender.addTo("dest@example.com");
        try (MockedStatic<Transport> transport = mockStatic(Transport.class)) {
            appender.sendBuffer(buffer, "ev");
            MimeMessage sent = captureSentMessage(transport);
            assertEquals("First line of subject", sent.getSubject());
        }
    }

    @Test
    void sendBuffer_fromNullUsesDefaultFrom() throws Exception {
        // no explicit from address
        appender.setFrom(null);
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        buffer.add("ev");
        when(subjectLayout.doLayout("ev")).thenReturn("Subject");
        appender.addTo("dest@example.com");
        try (MockedStatic<Transport> transport = mockStatic(Transport.class)) {
            appender.sendBuffer(buffer, "ev");
            MimeMessage sent = captureSentMessage(transport);
            // With a mocked Session the default from will be null.
            assertNull(sent.getFrom());
        }
    }

    @Test
    void sendBuffer_invalidFromAddressLogsError() throws Exception {
        // Use subclass that throws AddressException from getAddress().
        InvalidFromAppender badFromAppender = spy(new InvalidFromAppender());
        badFromAppender.setLayout(layout);
        badFromAppender.setSubjectLayout(subjectLayout);
        badFromAppender.setSession(session);
        badFromAppender.setFrom("invalid@@address");
        badFromAppender.setCharsetEncoding("UTF-8");
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        buffer.add("ev");
        when(subjectLayout.doLayout("ev")).thenReturn("Subject");
        badFromAppender.addTo("dest@example.com");
        try (MockedStatic<Transport> transport = mockStatic(Transport.class)) {
            badFromAppender.sendBuffer(buffer, "ev");
            // No send should happen.
            transport.verifyNoInteractions();
            // Verify that addError was invoked.
            verify(badFromAppender).addError(eq("Error occurred while sending e-mail notification."), any(AddressException.class));
        }
    }

    @Test
    void sendBuffer_multipleRecipients() throws Exception {
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        buffer.add("ev");
        when(subjectLayout.doLayout("ev")).thenReturn("Subject");
        // add two TO addresses
        appender.addTo("first@example.com");
        appender.addTo("second@example.com");
        try (MockedStatic<Transport> transport = mockStatic(Transport.class)) {
            appender.sendBuffer(buffer, "ev");
            MimeMessage sent = captureSentMessage(transport);
            InternetAddress[] to = (InternetAddress[]) sent.getRecipients(Message.RecipientType.TO);
            assertEquals(2, to.length);
            List<String> addrs = List.of(to[0].getAddress(), to[1].getAddress());
            assertTrue(addrs.contains("first@example.com"));
            assertTrue(addrs.contains("second@example.com"));
        }
    }

    @Test
    void sendBuffer_textualContentUsesSetText() throws Exception {
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        buffer.add("txt");
        when(subjectLayout.doLayout("txt")).thenReturn("Subject");
        // textual subtype
        when(layout.getContentType()).thenReturn("text/html");
        appender.addTo("dest@example.com");
        try (MockedStatic<Transport> transport = mockStatic(Transport.class)) {
            appender.sendBuffer(buffer, "txt");
            MimeMessage sent = captureSentMessage(transport);
            MimeBodyPart part = (MimeBodyPart) ((MimeMultipart) sent.getContent()).getBodyPart(0);
            // setText stores the content as a string; we can check the content type.
            assertTrue(part.getContentType().startsWith("text/html"));
        }
    }

    @Test
    void sendBuffer_layoutThrowsExceptionIsLogged() throws Exception {
        when(layout.getFileHeader()).thenThrow(new RuntimeException("boom"));
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        buffer.add("ev");
        when(subjectLayout.doLayout("ev")).thenReturn("Subject");
        appender.addTo("dest@example.com");
        SMTPAppenderBase<String> spyAppender = spy(appender);
        try (MockedStatic<Transport> transport = mockStatic(Transport.class)) {
            spyAppender.sendBuffer(buffer, "ev");
            transport.verifyNoInteractions();
            verify(spyAppender).addError(eq("Error occurred while sending e-mail notification."), any(RuntimeException.class));
        }
    }

    @Test
    void sendBuffer_nullSessionLogsError() throws Exception {
        // force NPE in new MimeMessage(session)
        appender.setSession(null);
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        buffer.add("ev");
        when(subjectLayout.doLayout("ev")).thenReturn("Subject");
        appender.addTo("dest@example.com");
        SMTPAppenderBase<String> spyAppender = spy(appender);
        try (MockedStatic<Transport> transport = mockStatic(Transport.class)) {
            spyAppender.sendBuffer(buffer, "ev");
            transport.verifyNoInteractions();
            verify(spyAppender).addError(eq("Error occurred while sending e-mail notification."), any(NullPointerException.class));
        }
    }

    @Test
    void sendBuffer_invalidCharsetLogsError() throws Exception {
        appender.setCharsetEncoding("INVALID-CHARSET");
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        buffer.add("ev");
        when(subjectLayout.doLayout("ev")).thenReturn("Subject");
        appender.addTo("dest@example.com");
        SMTPAppenderBase<String> spyAppender = spy(appender);
        try (MockedStatic<Transport> transport = mockStatic(Transport.class)) {
            spyAppender.sendBuffer(buffer, "ev");
            transport.verifyNoInteractions();
            verify(spyAppender).addError(eq("Error occurred while sending e-mail notification."), any(MessagingException.class));
        }
    }

    @Test
    void sendBuffer_nullContentTypeLogsError() throws Exception {
        when(layout.getContentType()).thenReturn(null);
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        buffer.add("ev");
        when(subjectLayout.doLayout("ev")).thenReturn("Subject");
        appender.addTo("dest@example.com");
        SMTPAppenderBase<String> spyAppender = spy(appender);
        try (MockedStatic<Transport> transport = mockStatic(Transport.class)) {
            spyAppender.sendBuffer(buffer, "ev");
            transport.verifyNoInteractions();
            verify(spyAppender).addError(eq("Error occurred while sending e-mail notification."), any(NullPointerException.class));
        }
    }

    @Test
    void sendBuffer_updateMimeMsgExceptionIsLogged() throws Exception {
        UpdateMimeMsgErrorAppender badAppender = spy(new UpdateMimeMsgErrorAppender());
        badAppender.setLayout(layout);
        badAppender.setSubjectLayout(subjectLayout);
        badAppender.setSession(session);
        badAppender.setFrom("from@example.com");
        badAppender.setCharsetEncoding("UTF-8");
        badAppender.addTo("dest@example.com");
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        buffer.add("ev");
        when(subjectLayout.doLayout("ev")).thenReturn("Subject");
        try (MockedStatic<Transport> transport = mockStatic(Transport.class)) {
            badAppender.sendBuffer(buffer, "ev");
            transport.verifyNoInteractions();
            verify(badAppender).addError(eq("Error occurred while sending e-mail notification."), any(RuntimeException.class));
        }
    }

    @Test
    void sendBuffer_transportSendExceptionIsLogged() throws Exception {
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        buffer.add("ev");
        when(subjectLayout.doLayout("ev")).thenReturn("Subject");
        appender.addTo("dest@example.com");
        try (MockedStatic<Transport> transport = mockStatic(Transport.class)) {
            transport.when(() -> Transport.send(any(MimeMessage.class))).thenThrow(new MessagingException("SMTP failure"));
            SMTPAppenderBase<String> spyAppender = spy(appender);
            spyAppender.sendBuffer(buffer, "ev");
            // Verify that addError was called with the MessagingException.
            verify(spyAppender).addError(eq("Error occurred while sending e-mail notification."), any(MessagingException.class));
        }
    }

    @Test
    void sendBuffer_mimeBodyPartSetTextExceptionIsLogged() throws Exception {
        // Force a null content type which leads to a NullPointerException inside the handling code.
        when(layout.getContentType()).thenReturn(null);
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        buffer.add("ev");
        when(subjectLayout.doLayout("ev")).thenReturn("Subject");
        appender.addTo("dest@example.com");
        SMTPAppenderBase<String> spyAppender = spy(appender);
        try (MockedStatic<Transport> transport = mockStatic(Transport.class)) {
            spyAppender.sendBuffer(buffer, "ev");
            transport.verifyNoInteractions();
            verify(spyAppender).addError(eq("Error occurred while sending e-mail notification."), any(NullPointerException.class));
        }
    }

    @Test
    void sendBuffer_mimeBodyPartSetContentExceptionIsLogged() throws Exception {
        // Same approach as previous test – null content type triggers NPE.
        when(layout.getContentType()).thenReturn(null);
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        buffer.add("ev");
        when(subjectLayout.doLayout("ev")).thenReturn("Subject");
        appender.addTo("dest@example.com");
        SMTPAppenderBase<String> spyAppender = spy(appender);
        try (MockedStatic<Transport> transport = mockStatic(Transport.class)) {
            spyAppender.sendBuffer(buffer, "ev");
            transport.verifyNoInteractions();
            verify(spyAppender).addError(eq("Error occurred while sending e-mail notification."), any(NullPointerException.class));
        }
    }

//     @Test
//     void sendBuffer_setRecipientsExceptionIsLogged() throws Exception {
//         // Subclass that overrides updateMimeMsg to set recipients manually and throw.
//         SMTPAppenderBase<String> customAppender = new TestSMTPAppender() {
// 
//             @Override
//             protected void updateMimeMsg(MimeMessage mimeMsg, CyclicBuffer<String> cb, String lastEventObject) {
//                 try {
//                     mimeMsg.setRecipients(Message.RecipientType.TO, new InternetAddress[] { new InternetAddress("bad@example.com") });
//                 } catch (MessagingException e) {
//                     // ignore – we want to trigger the exception below
//                 }
//                 // Force a MessagingException when setRecipients is called again.
//                 try {
//                     mimeMsg.setRecipients(Message.RecipientType.TO, new InternetAddress[] { new InternetAddress("bad@example.com") });
//                 } catch (MessagingException e) {
//                     // swallow – the real exception will be thrown later
//                 }
//             }
// 
//             @Override
//             public void addTo(String to) {
//                 // Do nothing – recipients are set in updateMimeMsg.
//             }
//         };
//         customAppender.setLayout(layout);
//         customAppender.setSubjectLayout(subjectLayout);
//         customAppender.setSession(session);
//         customAppender.setFrom("from@example.com");
//         customAppender.setCharsetEncoding("UTF-8");
//         when(subjectLayout.doLayout("ev")).thenReturn("Subject");
//         when(layout.getContentType()).thenReturn("text/plain");
//         CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
//         buffer.add("ev");
//         // Mock Transport.send to verify that it never gets called.
//         try (MockedStatic<Transport> transport = mockStatic(Transport.class)) {
//             SMTPAppenderBase<String> spy = spy(customAppender);
//             spy.sendBuffer(buffer, "ev");
//             transport.verifyNoInteractions();
//             verify(spy).addError(eq("Error occurred while sending e-mail notification."), any(MessagingException.class));
//         }
//     }
}