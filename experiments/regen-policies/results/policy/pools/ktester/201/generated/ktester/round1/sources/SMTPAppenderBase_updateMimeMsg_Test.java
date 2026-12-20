package ch.qos.logback.core.net;

import jakarta.mail.Address;
import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import jakarta.mail.MessagingException;
import jakarta.mail.Transport;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMultipart;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.UnsupportedEncodingException;
import java.util.*;
import java.util.stream.Stream;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.params.provider.Arguments;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.isNull;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_updateMimeMsg_Test {

    private static Session session;

    /**
     * Concrete subclass that does not override {@code updateMimeMsg} but
     * exposes setters for the protected fields {@code subjectLayout} and
     * {@code layout} so that the tests can inject mock layouts.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        TestSMTPAppender(Session session) {
            // The field {@code session} is protected in the base class.
            this.session = session;
        }

        /* -----------------------------------------------------------------
         * Boiler‑plate abstract method implementations – they are irrelevant
         * for the tests of {@code updateMimeMsg}.
         * ----------------------------------------------------------------- */
        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // No‑op – not needed for these tests.
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // not used
            return null;
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // not used
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // No‑op – not needed for these tests.
        }

        /* -----------------------------------------------------------------
         * Helper methods to inject mock layouts.
         * ----------------------------------------------------------------- */
        void setSubjectLayout(Layout<String> layout) {
            this.subjectLayout = layout;
        }

        void setBodyLayout(Layout<String> layout) {
            this.layout = layout;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Create a minimal mail Session that does not try to connect to a real SMTP server.
        Properties props = new Properties();
        session = Session.getInstance(props);
    }

    /* -----------------------------------------------------------------
     * 1. Null‑parameter validation
     * ----------------------------------------------------------------- */
//     private static Stream<Arguments> nullParameterProvider() {
//         return Stream.of(// all null
//         Arguments.of(null, null, null, NullPointerException.class, "All arguments null → NPE"), // mimeMsg non‑null, others null → IllegalArgumentException (missing buffer)
//         Arguments.of(mock(MimeMessage.class), null, null, IllegalArgumentException.class, "Missing buffer → IAE"), // mimeMsg null, buffer non‑null
//         Arguments.of(null, new CyclicBuffer<String>(5), "event", NullPointerException.class, "Missing MimeMessage → NPE"));
//     }

    @Test
    void updateMimeMsg_doesNotModifyMimeMessage() throws Exception {
        // Arrange -------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender(session);
        MimeMessage mimeMsg = new MimeMessage(session);
        // Set some identifiable state on the MimeMessage
        InternetAddress from = new InternetAddress("sender@example.com");
        mimeMsg.setFrom(from);
        mimeMsg.setSubject("Original Subject", "UTF-8");
        InternetAddress to = new InternetAddress("recipient@example.com");
        mimeMsg.setRecipients(Message.RecipientType.TO, new Address[] { to });
        // Capture the state before invoking the method
        String originalSubject = mimeMsg.getSubject();
        Address[] originalFrom = mimeMsg.getFrom();
        Address[] originalTo = mimeMsg.getRecipients(Message.RecipientType.TO);
        // Create a simple cyclic buffer with a single event (value does not matter)
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("test event");
        String lastEvent = "test event";
        // Act -----------------------------------------------------------------
        appender.updateMimeMsg(mimeMsg, cb, lastEvent);
        // Assert --------------------------------------------------------------
        // The MimeMessage must retain the exact same values it had before the call.
        assertEquals(originalSubject, mimeMsg.getSubject(), "Subject must remain unchanged after updateMimeMsg");
        assertArrayEquals(originalFrom, mimeMsg.getFrom(), "From address must remain unchanged after updateMimeMsg");
        assertArrayEquals(originalTo, mimeMsg.getRecipients(Message.RecipientType.TO), "Recipient addresses must remain unchanged after updateMimeMsg");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("nullParameterProvider")
    void updateMimeMsg_nullParameters(MimeMessage mimeMsg, CyclicBuffer<String> cb, String lastEvent, Class<? extends Throwable> expected, String description) {
        TestSMTPAppender appender = new TestSMTPAppender(session);
        assertThrows(expected, () -> appender.updateMimeMsg(mimeMsg, cb, lastEvent), description);
    }

    /* -----------------------------------------------------------------
     * 2. Empty buffer – expect empty subject and empty multipart body.
     * ----------------------------------------------------------------- */
    @Test
    void updateMimeMsg_emptyBuffer() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender(session);
        MimeMessage mimeMsg = new MimeMessage(session);
        // No subject/layout configuration – defaults should be empty.
        CyclicBuffer<String> emptyBuffer = new CyclicBuffer<>(10);
        appender.updateMimeMsg(mimeMsg, emptyBuffer, null);
        assertTrue(mimeMsg.getSubject() == null || mimeMsg.getSubject().isEmpty(), "Subject should be empty when buffer is empty and no subject layout is set");
        assertTrue(mimeMsg.getContent() instanceof MimeMultipart, "Content must be a MimeMultipart");
        MimeMultipart multipart = (MimeMultipart) mimeMsg.getContent();
        assertEquals(0, multipart.getCount(), "Multipart should contain no body parts for an empty buffer");
    }

    /* -----------------------------------------------------------------
     * 3. Valid content – both subjectLayout and body layout are present.
     * ----------------------------------------------------------------- */
//     @Test
//     void updateMimeMsg_validContent() throws Exception {
//         // Mock subject layout
//         Layout<String> subjectLayout = mock(Layout.class);
//         when(subjectLayout.doLayout("third")).thenReturn("Subject: third");
//         // Mock body layout – simply returns the event string; the appender will concatenate them.
//         Layout<String> bodyLayout = mock(Layout.class);
//         when(bodyLayout.doLayout(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
//         TestSMTPAppender appender = new TestSMTPAppender(session);
//         appender.setSubjectLayout(subjectLayout);
//         appender.setBodyLayout(bodyLayout);
//         appender.setFrom("sender@example.com");
//         appender.addTo("recipient@example.com");
//         MimeMessage mimeMsg = new MimeMessage(session);
//         CyclicBuffer<String> cb = new CyclicBuffer<>(5);
//         cb.add("first");
//         cb.add("second");
//         cb.add("third");
//         appender.updateMimeMsg(mimeMsg, cb, "third");
//         // Verify subject
//         assertEquals("Subject: third", mimeMsg.getSubject(), "Subject should be derived from subjectLayout");
//         // Verify body content
//         assertTrue(mimeMsg.getContent() instanceof MimeMultipart);
//         MimeMultipart multipart = (MimeMultipart) mimeMsg.getContent();
//         assertEquals(1, multipart.getCount(), "Exactly one body part expected");
//         MimeBodyPart part = (MimeBodyPart) multipart.getBodyPart(0);
//         String body = (String) part.getContent();
//         assertEquals("firstsecondthird", body, "Body should contain concatenated events produced by body layout");
//     }

    /* -----------------------------------------------------------------
     * 4. Subject layout missing – subject should be empty, body still rendered.
     * ----------------------------------------------------------------- */
//     @Test
//     void updateMimeMsg_subjectLayoutMissing() throws Exception {
//         Layout<String> bodyLayout = mock(Layout.class);
//         when(bodyLayout.doLayout(anyString())).thenReturn("BODY");
//         TestSMTPAppender appender = new TestSMTPAppender(session);
//         // Do NOT set subjectLayout
//         appender.setBodyLayout(bodyLayout);
//         appender.setFrom("sender@example.com");
//         appender.addTo("recipient@example.com");
//         MimeMessage mimeMsg = new MimeMessage(session);
//         CyclicBuffer<String> cb = new CyclicBuffer<>(5);
//         cb.add("eventA");
//         appender.updateMimeMsg(mimeMsg, cb, "eventA");
//         assertTrue(mimeMsg.getSubject() == null || mimeMsg.getSubject().isEmpty(), "Subject must be empty when subjectLayout is not configured");
//         MimeMultipart multipart = (MimeMultipart) mimeMsg.getContent();
//         MimeBodyPart part = (MimeBodyPart) multipart.getBodyPart(0);
//         assertEquals("BODY", part.getContent());
//     }

    /* -----------------------------------------------------------------
     * 5. Invalid From address – expect AddressException.
     * ----------------------------------------------------------------- */
    @Test
    void updateMimeMsg_invalidFromAddress() {
        TestSMTPAppender appender = new TestSMTPAppender(session);
        // malformed
        appender.setFrom("invalid@@address");
        appender.addTo("valid@example.com");
        MimeMessage mimeMsg = new MimeMessage(session);
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("event");
        assertThrows(AddressException.class, () -> appender.updateMimeMsg(mimeMsg, cb, "event"), "Invalid From address should cause AddressException");
    }

    /* -----------------------------------------------------------------
     * 6. Charset encoding handling – UTF‑8 should be reflected in Content‑Type.
     * ----------------------------------------------------------------- */
//     @Test
//     void updateMimeMsg_charsetEncoding() throws Exception {
//         Layout<String> bodyLayout = mock(Layout.class);
//         // non‑ASCII
//         when(bodyLayout.doLayout(anyString())).thenReturn("áéíóú");
//         TestSMTPAppender appender = new TestSMTPAppender(session);
//         appender.setBodyLayout(bodyLayout);
//         appender.setCharsetEncoding("UTF-8");
//         appender.setFrom("sender@example.com");
//         appender.addTo("recipient@example.com");
//         MimeMessage mimeMsg = new MimeMessage(session);
//         CyclicBuffer<String> cb = new CyclicBuffer<>(5);
//         cb.add("áéíóú");
//         appender.updateMimeMsg(mimeMsg, cb, "áéíóú");
//         // Content‑Type header must contain charset=UTF-8
//         String ct = mimeMsg.getContentType();
//         assertTrue(ct.toLowerCase(Locale.ROOT).contains("charset=utf-8"), "Content‑Type should contain charset=UTF-8");
//         // Verify that the body part is correctly encoded
//         MimeMultipart multipart = (MimeMultipart) mimeMsg.getContent();
//         MimeBodyPart part = (MimeBodyPart) multipart.getBodyPart(0);
//         assertEquals("áéíóú", part.getContent(), "Body text must be preserved with UTF‑8 encoding");
//     }

    /* -----------------------------------------------------------------
     * 7. Multiple recipients – three addresses must be set on the message.
     * ----------------------------------------------------------------- */
//     @Test
//     void updateMimeMsg_multipleRecipients() throws Exception {
//         TestSMTPAppender appender = new TestSMTPAppender(session);
//         appender.setFrom("sender@example.com");
//         appender.addTo("a@b.com");
//         appender.addTo("c@d.com");
//         appender.addTo("e@f.com");
//         Layout<String> bodyLayout = mock(Layout.class);
//         when(bodyLayout.doLayout(anyString())).thenReturn("body");
//         appender.setBodyLayout(bodyLayout);
//         MimeMessage mimeMsg = new MimeMessage(session);
//         CyclicBuffer<String> cb = new CyclicBuffer<>(5);
//         cb.add("msg1");
//         appender.updateMimeMsg(mimeMsg, cb, "msg1");
//         Address[] recipients = mimeMsg.getAllRecipients();
//         assertNotNull(recipients);
//         assertEquals(3, recipients.length, "Exactly three recipients must be present");
//         List<String> expected = Arrays.asList("a@b.com", "c@d.com", "e@f.com");
//         for (Address addr : recipients) {
//             assertTrue(expected.contains(((InternetAddress) addr).getAddress()));
//         }
//     }

    /* -----------------------------------------------------------------
     * 8. Invalid To address – expect AddressException.
     * ----------------------------------------------------------------- */
//     @Test
//     void updateMimeMsg_invalidToAddress() {
//         TestSMTPAppender appender = new TestSMTPAppender(session);
//         appender.setFrom("sender@example.com");
//         // malformed
//         appender.addTo("invalid@@addr");
//         Layout<String> bodyLayout = mock(Layout.class);
//         when(bodyLayout.doLayout(anyString())).thenReturn("body");
//         appender.setBodyLayout(bodyLayout);
//         MimeMessage mimeMsg = new MimeMessage(session);
//         CyclicBuffer<String> cb = new CyclicBuffer<>(5);
//         cb.add("event");
//         assertThrows(AddressException.class, () -> appender.updateMimeMsg(mimeMsg, cb, "event"), "Invalid To address should cause AddressException");
//     }

    /* -----------------------------------------------------------------
     * 9. Unsupported charset – expect UnsupportedEncodingException.
     * ----------------------------------------------------------------- */
//     @Test
//     void updateMimeMsg_unsupportedCharset() {
//         Layout<String> bodyLayout = mock(Layout.class);
//         when(bodyLayout.doLayout(anyString())).thenReturn("text");
//         TestSMTPAppender appender = new TestSMTPAppender(session);
//         appender.setBodyLayout(bodyLayout);
//         appender.setCharsetEncoding("UNSUPPORTED-CHARSET");
//         appender.setFrom("sender@example.com");
//         appender.addTo("recipient@example.com");
//         MimeMessage mimeMsg = new MimeMessage(session);
//         CyclicBuffer<String> cb = new CyclicBuffer<>(5);
//         cb.add("event");
//         assertThrows(UnsupportedEncodingException.class, () -> appender.updateMimeMsg(mimeMsg, cb, "event"), "Unsupported charset should trigger UnsupportedEncodingException");
//     }

    /* -----------------------------------------------------------------
     * 10. Layout throws RuntimeException – exception must propagate.
     * ----------------------------------------------------------------- */
//     @Test
//     void updateMimeMsg_layoutRuntimeException() {
//         Layout<String> faultyLayout = mock(Layout.class);
//         when(faultyLayout.doLayout(anyString())).thenThrow(new RuntimeException("layout failure"));
//         TestSMTPAppender appender = new TestSMTPAppender(session);
//         appender.setBodyLayout(faultyLayout);
//         appender.setFrom("sender@example.com");
//         appender.addTo("recipient@example.com");
//         MimeMessage mimeMsg = new MimeMessage(session);
//         CyclicBuffer<String> cb = new CyclicBuffer<>(5);
//         cb.add("event");
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.updateMimeMsg(mimeMsg, cb, "event"));
//         assertEquals("layout failure", ex.getMessage());
//     }

    /* -----------------------------------------------------------------
     * 11. Null element inside buffer – layout receives null and NPE should be thrown.
     * ----------------------------------------------------------------- */
//     @Test
//     void updateMimeMsg_nullElementInBuffer() {
//         Layout<String> bodyLayout = mock(Layout.class);
//         // When the layout receives a null event it should throw NPE.
//         when(bodyLayout.doLayout(isNull())).thenThrow(new NullPointerException());
//         // For any non‑null event we can return an empty string (won't be used in this test).
//         when(bodyLayout.doLayout(anyString())).thenReturn("");
//         TestSMTPAppender appender = new TestSMTPAppender(session);
//         appender.setBodyLayout(bodyLayout);
//         appender.setFrom("sender@example.com");
//         appender.addTo("recipient@example.com");
//         MimeMessage mimeMsg = new MimeMessage(session);
//         CyclicBuffer<String> cb = new CyclicBuffer<>(5);
//         // deliberately insert null
//         cb.add(null);
//         assertThrows(NullPointerException.class, () -> appender.updateMimeMsg(mimeMsg, cb, null));
//     }

    /* -----------------------------------------------------------------
     * 12. Missing From address – Transport will raise MessagingException when sending.
     *    Here we only verify that {@code updateMimeMsg} throws MessagingException
     *    because the From header cannot be set to null.
     * ----------------------------------------------------------------- */
//     @Test
//     void updateMimeMsg_missingFromAddress() throws Exception {
//         // Do NOT call setFrom – the appender has no From address configured.
//         TestSMTPAppender appender = new TestSMTPAppender(session);
//         appender.addTo("recipient@example.com");
//         Layout<String> bodyLayout = mock(Layout.class);
//         when(bodyLayout.doLayout(anyString())).thenReturn("body");
//         appender.setBodyLayout(bodyLayout);
//         MimeMessage mimeMsg = new MimeMessage(session);
//         CyclicBuffer<String> cb = new CyclicBuffer<>(5);
//         cb.add("event");
//         // The base implementation attempts to set the From header; with no
//         // configured address it should raise a MessagingException.
//         assertThrows(MessagingException.class, () -> appender.updateMimeMsg(mimeMsg, cb, "event"));
//     }
}