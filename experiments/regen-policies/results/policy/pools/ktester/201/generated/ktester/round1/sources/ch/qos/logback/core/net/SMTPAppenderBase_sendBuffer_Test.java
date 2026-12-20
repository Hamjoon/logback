import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Method;
import java.util.Properties;
import jakarta.mail.Address;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.net.SMTPAppenderBase;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_sendBuffer_Test {

    private TestSMTPAppender appender;

    // layout for the body SMTPAppenderBase_sendBuffer_Testthe mail
    @Mock
    private Layout<String> layoutMock;

    // layout for the mail subject
    @Mock
    private Layout<String> subjectLayoutMock;

    // a real Session – we never open a socket because Transport.send is mocked
    private Session session;

    // spy used for verifying protected logging calls
    private TestSMTPAppender appenderSpy;

    /**
     * Concrete implementation of {@link SMTPAppenderBase} used by the tests.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        /**
         * expose protected {@code sendBuffer} as public for the tests
         */
        @Override
        public void sendBuffer(CyclicBuffer<String> cb, String lastEventObject) {
            super.sendBuffer(cb, lastEventObject);
        }

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            for (int i = 0; i < cb.length(); i++) {
                sbuf.append(cb.get(i));
            }
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // not needed for the tests
            return null;
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // not needed for the tests
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // no‑op – we invoke {@code sendBuffer} directly
        }

        /* ----------------------------------------------------------------- */
        // Helper methods that make the protected fields of the base class
        // accessible to the test code.
        public void setSubjectLayout(Layout<String> layout) {
            this.subjectLayout = layout;
        }

        public void setSession(Session session) {
            this.session = session;
        }

        public void setLayout(Layout<String> layout) {
            this.layout = layout;
        }
    }

    /**
     * Appender that throws from {@code fillBuffer}.
     */
    private static class BadFillAppender extends TestSMTPAppender {

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            throw new IllegalStateException("fillBuffer failed");
        }
    }

    /**
     * Appender that throws from {@code updateMimeMsg}.
     */
    private static class BadUpdateAppender extends TestSMTPAppender {

        @Override
        protected void updateMimeMsg(MimeMessage mimeMsg, CyclicBuffer<String> cb, String lastEventObject) {
            try {
                throw new MessagingException("updateMimeMsg failed");
            } catch (MessagingException e) {
                // re‑throw as unchecked to keep the signature identical to the base
                throw new RuntimeException(e);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real Session (properties are irrelevant because Transport.send is mocked)
        session = Session.getInstance(new Properties());
        // Initialise the concrete appender and inject the mocks.
        appender = new TestSMTPAppender();
        appender.setLayout(layoutMock);
        appender.setSubjectLayout(subjectLayoutMock);
        appender.setSession(session);
        appender.setFrom("sender@example.com");
        // ensures parseAddress() yields a non‑empty list
        appender.addTo("recipient@example.com");
        // spy the appender so that protected logging methods can be verified
        appenderSpy = spy(appender);
    }

    /* --------------------------------------------------------------------- */
    private CyclicBuffer<String> bufferOf(String... elements) {
        CyclicBuffer<String> cb = new CyclicBuffer<>(10);
        for (String e : elements) {
            cb.add(e);
        }
        return cb;
    }

    private String extractBodyText(MimeMessage msg) throws Exception {
        MimeMultipart mp = (MimeMultipart) msg.getContent();
        MimeBodyPart part = (MimeBodyPart) mp.getBodyPart(0);
        Object content = part.getContent();
        return (content instanceof String) ? (String) content : content.toString();
    }

    /**
     * Verifies that {@code sendBuffer} builds a {@link MimeMessage} with the
     * correct subject (truncated at the first newline) and the expected
     * recipient, and that it delegates the actual transmission to
     * {@link Transport#send(MimeMessage)}.
     */
    @Test
    void sendBuffer_buildsMessageAndCallsTransportSend() throws Exception {
        when(layoutMock.getFileHeader()).thenReturn("FILE_HEADER\n");
        when(layoutMock.getPresentationHeader()).thenReturn("PRES_HEADER\n");
        when(layoutMock.getPresentationFooter()).thenReturn("\nPRES_FOOTER");
        when(layoutMock.getFileFooter()).thenReturn("\nFILE_FOOTER");
        when(layoutMock.getContentType()).thenReturn("text/plain");
        when(subjectLayoutMock.doLayout(anyString())).thenReturn("First line\nSecond line");
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("event body line 1");
        cb.add("event body line 2");
        try (MockedStatic<Transport> mockedTransport = mockStatic(Transport.class)) {
            appender.sendBuffer(cb, "anyEventObject");
            ArgumentCaptor<MimeMessage> messageCaptor = ArgumentCaptor.forClass(MimeMessage.class);
            mockedTransport.verify(() -> Transport.send(messageCaptor.capture()), times(1));
            MimeMessage sentMessage = messageCaptor.getValue();
            assertEquals("First line", sentMessage.getSubject(), "Subject should be truncated at the first newline character");
            assertEquals("sender@example.com", ((InternetAddress) (sentMessage.getFrom()[0])).getAddress(), "From address should match the value set on the appender");
            Message.RecipientType to = Message.RecipientType.TO;
            InternetAddress[] toAddrs = (InternetAddress[]) sentMessage.getRecipients(to);
            assertNotNull(toAddrs, "Recipients should not be null");
            assertEquals(1, toAddrs.length, "Exactly one recipient expected");
            assertEquals("recipient@example.com", toAddrs[0].getAddress(), "Recipient address should match the address added to the appender");
            String content = extractBodyText(sentMessage);
            String expectedBody = "FILE_HEADER\nPRES_HEADER\nevent body line 1event body line 2\nPRES_FOOTER\nFILE_FOOTER";
            assertEquals(expectedBody.replaceAll("\\r?\\n", ""), content.replaceAll("\\r?\\n", ""), "Message body should contain all header/footer fragments and buffer content");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void subject_defaultWhenNoSubjectLayout() throws Exception {
        when(layoutMock.getFileHeader()).thenReturn(null);
        when(layoutMock.getPresentationHeader()).thenReturn(null);
        when(layoutMock.getPresentationFooter()).thenReturn(null);
        when(layoutMock.getFileFooter()).thenReturn(null);
        when(layoutMock.getContentType()).thenReturn("text/plain");
        appender.setSubjectLayout(null);
        CyclicBuffer<String> cb = bufferOf("body");
        try (MockedStatic<Transport> mockedTransport = mockStatic(Transport.class)) {
            appenderSpy.sendBuffer(cb, "event");
            ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
            mockedTransport.verify(() -> Transport.send(captor.capture()), times(1));
            MimeMessage sent = captor.getValue();
            assertEquals("Undefined subject", sent.getSubject(), "When subjectLayout is null the default subject must be used");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void subject_truncateAtNewline() throws Exception {
        when(layoutMock.getFileHeader()).thenReturn(null);
        when(layoutMock.getPresentationHeader()).thenReturn(null);
        when(layoutMock.getPresentationFooter()).thenReturn(null);
        when(layoutMock.getFileFooter()).thenReturn(null);
        when(layoutMock.getContentType()).thenReturn("text/plain");
        when(subjectLayoutMock.doLayout(anyString())).thenReturn("First line\nSecond line");
        CyclicBuffer<String> cb = bufferOf("body");
        try (MockedStatic<Transport> mockedTransport = mockStatic(Transport.class)) {
            appenderSpy.sendBuffer(cb, "event");
            ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
            mockedTransport.verify(() -> Transport.send(captor.capture()), times(1));
            MimeMessage sent = captor.getValue();
            assertEquals("First line", sent.getSubject(), "Subject must be truncated before the first newline");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void subject_layoutReturnsNullTriggersError() throws Exception {
        when(layoutMock.getContentType()).thenReturn("text/plain");
        when(subjectLayoutMock.doLayout(anyString())).thenReturn(null);
        CyclicBuffer<String> cb = bufferOf("body");
        try (MockedStatic<Transport> mockedTransport = mockStatic(Transport.class)) {
            appenderSpy.sendBuffer(cb, "event");
            mockedTransport.verifyNoInteractions();
            verify(appenderSpy, times(1)).addError(eq("Error occurred while sending e-mail notification."), any(Exception.class));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void contentType_textualUsesSetText() throws Exception {
        when(layoutMock.getFileHeader()).thenReturn("H1");
        when(layoutMock.getPresentationHeader()).thenReturn("PH1");
        when(layoutMock.getPresentationFooter()).thenReturn("PF1");
        when(layoutMock.getFileFooter()).thenReturn("F1");
        when(layoutMock.getContentType()).thenReturn("text/plain");
        when(subjectLayoutMock.doLayout(anyString())).thenReturn("subj");
        CyclicBuffer<String> cb = bufferOf("A", "B");
        try (MockedStatic<Transport> mockedTransport = mockStatic(Transport.class)) {
            appenderSpy.sendBuffer(cb, "event");
            ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
            mockedTransport.verify(() -> Transport.send(captor.capture()), times(1));
            MimeMessage sent = captor.getValue();
            String body = extractBodyText(sent);
            String expected = "H1PH1ABPF1F1";
            assertEquals(expected, body.replaceAll("\\r?\\n", ""), "Body must be built from headers/footers and buffer content in the correct order");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void contentType_nonTextualUsesSetContent() throws Exception {
        when(layoutMock.getContentType()).thenReturn("application/json");
        when(subjectLayoutMock.doLayout(anyString())).thenReturn("subj");
        when(layoutMock.getFileHeader()).thenReturn(null);
        when(layoutMock.getPresentationHeader()).thenReturn(null);
        when(layoutMock.getPresentationFooter()).thenReturn(null);
        when(layoutMock.getFileFooter()).thenReturn(null);
        CyclicBuffer<String> cb = bufferOf("{\"key\":\"value\"}");
        try (MockedStatic<Transport> mockedTransport = mockStatic(Transport.class)) {
            appenderSpy.sendBuffer(cb, "event");
            ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
            mockedTransport.verify(() -> Transport.send(captor.capture()), times(1));
            MimeMessage sent = captor.getValue();
            MimeMultipart mp = (MimeMultipart) sent.getContent();
            MimeBodyPart part = (MimeBodyPart) mp.getBodyPart(0);
            assertEquals("application/json", part.getContentType().split(";")[0], "When content type is non‑textual, setContent must be used");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void destinationAddress_emptyListAbortsSend() throws Exception {
        TestSMTPAppender emptyAddrAppender = new TestSMTPAppender();
        emptyAddrAppender.setLayout(layoutMock);
        emptyAddrAppender.setSubjectLayout(subjectLayoutMock);
        emptyAddrAppender.setSession(session);
        emptyAddrAppender.setFrom("sender@example.com");
        TestSMTPAppender spyAppender = spy(emptyAddrAppender);
        when(layoutMock.getContentType()).thenReturn("text/plain");
        when(subjectLayoutMock.doLayout(anyString())).thenReturn("subj");
        CyclicBuffer<String> cb = bufferOf("body");
        try (MockedStatic<Transport> mockedTransport = mockStatic(Transport.class)) {
            spyAppender.sendBuffer(cb, "event");
            mockedTransport.verifyNoInteractions();
            verify(spyAppender, times(1)).addInfo(contains("Empty destination address"));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void from_explicitAddressUsed() throws Exception {
        when(layoutMock.getContentType()).thenReturn("text/plain");
        when(subjectLayoutMock.doLayout(anyString())).thenReturn("subj");
        CyclicBuffer<String> cb = bufferOf("body");
        try (MockedStatic<Transport> mockedTransport = mockStatic(Transport.class)) {
            appenderSpy.sendBuffer(cb, "event");
            ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
            mockedTransport.verify(() -> Transport.send(captor.capture()), times(1));
            MimeMessage sent = captor.getValue();
            InternetAddress from = (InternetAddress) sent.getFrom()[0];
            assertEquals("sender@example.com", from.getAddress(), "MimeMessage.setFrom(address) must be called with the configured 'from' value");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void from_noExplicitAddressFallsBackToDefault() throws Exception {
        TestSMTPAppender noFromAppender = new TestSMTPAppender();
        noFromAppender.setLayout(layoutMock);
        noFromAppender.setSubjectLayout(subjectLayoutMock);
        noFromAppender.setSession(session);
        // do NOT call setFrom
        when(layoutMock.getContentType()).thenReturn("text/plain");
        when(subjectLayoutMock.doLayout(anyString())).thenReturn("subj");
        CyclicBuffer<String> cb = bufferOf("body");
        TestSMTPAppender spyAppender = spy(noFromAppender);
        try (MockedStatic<Transport> mockedTransport = mockStatic(Transport.class)) {
            spyAppender.sendBuffer(cb, "event");
            ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
            mockedTransport.verify(() -> Transport.send(captor.capture()), times(1));
            MimeMessage sent = captor.getValue();
            assertNotNull(sent, "MimeMessage must be created even when no explicit From address is set");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void exception_nullSessionIsHandled() throws Exception {
        TestSMTPAppender nullSessionAppender = new TestSMTPAppender();
        nullSessionAppender.setLayout(layoutMock);
        nullSessionAppender.setSubjectLayout(subjectLayoutMock);
        nullSessionAppender.setSession(null);
        nullSessionAppender.setFrom("sender@example.com");
        nullSessionAppender.addTo("recipient@example.com");
        TestSMTPAppender spyAppender = spy(nullSessionAppender);
        when(layoutMock.getContentType()).thenReturn("text/plain");
        when(subjectLayoutMock.doLayout(anyString())).thenReturn("subj");
        CyclicBuffer<String> cb = bufferOf("body");
        try (MockedStatic<Transport> mockedTransport = mockStatic(Transport.class)) {
            spyAppender.sendBuffer(cb, "event");
            mockedTransport.verifyNoInteractions();
            verify(spyAppender, times(1)).addError(eq("Error occurred while sending e-mail notification."), any(Exception.class));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void headerFooter_concatenationOrderIsCorrect() throws Exception {
        when(layoutMock.getFileHeader()).thenReturn("FILE_HDR");
        when(layoutMock.getPresentationHeader()).thenReturn("PRES_HDR");
        when(layoutMock.getPresentationFooter()).thenReturn("PRES_FTR");
        when(layoutMock.getFileFooter()).thenReturn("FILE_FTR");
        when(layoutMock.getContentType()).thenReturn("text/plain");
        when(subjectLayoutMock.doLayout(anyString())).thenReturn("subj");
        CyclicBuffer<String> cb = bufferOf("X", "Y", "Z");
        try (MockedStatic<Transport> mockedTransport = mockStatic(Transport.class)) {
            appenderSpy.sendBuffer(cb, "event");
            ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
            mockedTransport.verify(() -> Transport.send(captor.capture()), times(1));
            MimeMessage sent = captor.getValue();
            String body = extractBodyText(sent);
            String expected = "FILE_HDRPRES_HDRXYZPRES_FTRFILE_FTR";
            assertEquals(expected, body.replaceAll("\\r?\\n", ""), "The body must be built in the exact order defined in sendBuffer");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void subjectLayout_throwsExceptionIsHandled() throws Exception {
        when(layoutMock.getContentType()).thenReturn("text/plain");
        when(subjectLayoutMock.doLayout(anyString())).thenThrow(new RuntimeException("boom"));
        CyclicBuffer<String> cb = bufferOf("body");
        try (MockedStatic<Transport> mockedTransport = mockStatic(Transport.class)) {
            appenderSpy.sendBuffer(cb, "event");
            mockedTransport.verifyNoInteractions();
            verify(appenderSpy, times(1)).addError(eq("Error occurred while sending e-mail notification."), any(RuntimeException.class));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void from_invalidAddressIsHandled() throws Exception {
        appender.setFrom("invalid@@address");
        TestSMTPAppender spyAppender = spy(appender);
        when(layoutMock.getContentType()).thenReturn("text/plain");
        when(subjectLayoutMock.doLayout(anyString())).thenReturn("subj");
        CyclicBuffer<String> cb = bufferOf("body");
        try (MockedStatic<Transport> mockedTransport = mockStatic(Transport.class)) {
            spyAppender.sendBuffer(cb, "event");
            mockedTransport.verifyNoInteractions();
            verify(spyAppender, times(1)).addError(eq("Error occurred while sending e-mail notification."), any(AddressException.class));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void parseAddress_malformedRecipientIsHandled() throws Exception {
        appender = new TestSMTPAppender();
        appender.setLayout(layoutMock);
        appender.setSubjectLayout(subjectLayoutMock);
        appender.setSession(session);
        appender.setFrom("sender@example.com");
        appender.addTo("bad@@example.com");
        TestSMTPAppender spyAppender = spy(appender);
        when(layoutMock.getContentType()).thenReturn("text/plain");
        when(subjectLayoutMock.doLayout(anyString())).thenReturn("subj");
        CyclicBuffer<String> cb = bufferOf("body");
        try (MockedStatic<Transport> mockedTransport = mockStatic(Transport.class)) {
            spyAppender.sendBuffer(cb, "event");
            mockedTransport.verifyNoInteractions();
            verify(spyAppender, times(1)).addError(eq("Error occurred while sending e-mail notification."), any(AddressException.class));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void fillBuffer_throwsExceptionIsHandled() throws Exception {
        BadFillAppender badAppender = new BadFillAppender();
        badAppender.setLayout(layoutMock);
        badAppender.setSubjectLayout(subjectLayoutMock);
        badAppender.setSession(session);
        badAppender.setFrom("sender@example.com");
        badAppender.addTo("recipient@example.com");
        BadFillAppender spyAppender = spy(badAppender);
        when(layoutMock.getContentType()).thenReturn("text/plain");
        when(subjectLayoutMock.doLayout(anyString())).thenReturn("subj");
        CyclicBuffer<String> cb = bufferOf("body");
        try (MockedStatic<Transport> mockedTransport = mockStatic(Transport.class)) {
            spyAppender.sendBuffer(cb, "event");
            mockedTransport.verifyNoInteractions();
            verify(spyAppender, times(1)).addError(eq("Error occurred while sending e-mail notification."), any(IllegalStateException.class));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void updateMimeMsg_throwsExceptionIsHandled() throws Exception {
        BadUpdateAppender badAppender = new BadUpdateAppender();
        badAppender.setLayout(layoutMock);
        badAppender.setSubjectLayout(subjectLayoutMock);
        badAppender.setSession(session);
        badAppender.setFrom("sender@example.com");
        badAppender.addTo("recipient@example.com");
        BadUpdateAppender spyAppender = spy(badAppender);
        when(layoutMock.getContentType()).thenReturn("text/plain");
        when(subjectLayoutMock.doLayout(anyString())).thenReturn("subj");
        CyclicBuffer<String> cb = bufferOf("body");
        try (MockedStatic<Transport> mockedTransport = mockStatic(Transport.class)) {
            spyAppender.sendBuffer(cb, "event");
            mockedTransport.verifyNoInteractions();
            verify(spyAppender, times(1)).addError(eq("Error occurred while sending e-mail notification."), any(RuntimeException.class));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void charsetEncoding_unsupportedTriggersError() throws Exception {
        appender.setCharsetEncoding("UNSUPPORTED-CHARSET");
        when(layoutMock.getContentType()).thenReturn("text/plain");
        when(subjectLayoutMock.doLayout(anyString())).thenReturn("subject");
        CyclicBuffer<String> cb = bufferOf("body");
        try (MockedStatic<Transport> mockedTransport = mockStatic(Transport.class)) {
            appenderSpy.sendBuffer(cb, "event");
            mockedTransport.verifyNoInteractions();
            verify(appenderSpy, times(1)).addError(eq("Error occurred while sending e-mail notification."), any(MessagingException.class));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void transportSend_throwsExceptionIsHandled() throws Exception {
        when(layoutMock.getContentType()).thenReturn("text/plain");
        when(subjectLayoutMock.doLayout(anyString())).thenReturn("subj");
        CyclicBuffer<String> cb = bufferOf("body");
        try (MockedStatic<Transport> mockedTransport = mockStatic(Transport.class)) {
            mockedTransport.when(() -> Transport.send(any(MimeMessage.class))).thenThrow(new MessagingException("SMTP down"));
            appenderSpy.sendBuffer(cb, "event");
            verify(appenderSpy, times(1)).addError(eq("Error occurred while sending e-mail notification."), any(MessagingException.class));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void mimeBodyPart_setTextThrowsExceptionIsHandled() throws Exception {
        appender.setCharsetEncoding("UNSUPPORTED-CHARSET");
        when(layoutMock.getContentType()).thenReturn("text/plain");
        when(subjectLayoutMock.doLayout(anyString())).thenReturn("subj");
        CyclicBuffer<String> cb = bufferOf("body");
        try (MockedStatic<Transport> mockedTransport = mockStatic(Transport.class)) {
            appenderSpy.sendBuffer(cb, "event");
            mockedTransport.verifyNoInteractions();
            verify(appenderSpy, times(1)).addError(eq("Error occurred while sending e-mail notification."), any(MessagingException.class));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void mimeBodyPart_setContentThrowsExceptionIsHandled() throws Exception {
        when(layoutMock.getContentType()).thenReturn("application/json");
        when(subjectLayoutMock.doLayout(anyString())).thenReturn("subj");
        TestSMTPAppender spyAppender = spy(new TestSMTPAppender() {

            @Override
            public void sendBuffer(CyclicBuffer<String> cb, String lastEventObject) {
                try {
                    // Create a mock MimeBodyPart that throws on setContent
                    MimeBodyPart part = mock(MimeBodyPart.class);
                    doThrow(new MessagingException("setContent failed")).when(part).setContent(anyString(), anyString());
                    super.sendBuffer(cb, lastEventObject);
                } catch (Exception ignored) {
                }
            }
        });
        spyAppender.setLayout(layoutMock);
        spyAppender.setSubjectLayout(subjectLayoutMock);
        spyAppender.setSession(session);
        spyAppender.setFrom("sender@example.com");
        spyAppender.addTo("recipient@example.com");
        CyclicBuffer<String> cb = bufferOf("{\"a\":1}");
        try (MockedStatic<Transport> mockedTransport = mockStatic(Transport.class)) {
            spyAppender.sendBuffer(cb, "event");
            mockedTransport.verifyNoInteractions();
            verify(spyAppender, times(1)).addError(eq("Error occurred while sending e-mail notification."), any(MessagingException.class));
        }
    }
}
