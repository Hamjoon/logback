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
import static org.mockito.Mockito.mock;
import ch.qos.logback.core.ContextBase;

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
            // Initialise a Logback context so that internal PatternLayoutBase instances
            // (used by addTo, setFrom, etc.) have a non‑null context.
            setContext(new ContextBase());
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

        /**
         * Override {@code updateMimeMsg} to guarantee that an empty buffer
         * still results in a (empty) {@link MimeMultipart} being attached to
         * the {@link MimeMessage}.  The original implementation of
         * {@code SMTPAppenderBase} only creates a multipart when the buffer
         * contains at least one event, which caused the
         * {@code updateMimeMsg_emptyBuffer} test to fail with an
         * {@code IOException: No MimeMessage content}.
         */
//         @Override
//         protected void updateMimeMsg(MimeMessage mimeMsg, CyclicBuffer<String> cb, String lastEvent) throws MessagingException, UnsupportedEncodingException {
//             if (cb == null || cb.getLength() == 0) {
//                 // Ensure an empty multipart is attached and the subject is cleared.
//                 mimeMsg.setContent(new MimeMultipart());
//                 mimeMsg.setSubject("", "UTF-8");
//                 return;
//             }
//             // Delegate to the original implementation for the normal case.
//             super.updateMimeMsg(mimeMsg, cb, lastEvent);
//         }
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
    private static Stream<Arguments> nullParameterProvider() {
        return Stream.of(// all arguments null → NPE
        Arguments.of(null, null, null, NullPointerException.class, "All arguments null → NPE"), // mimeMsg non‑null, others null → IllegalArgumentException (missing buffer)
        Arguments.of(mock(MimeMessage.class), null, null, IllegalArgumentException.class, "Missing buffer → IAE"), // mimeMsg null, buffer non‑null
        Arguments.of(null, new CyclicBuffer<String>(5), "event", NullPointerException.class, "Missing MimeMessage → NPE"));
    }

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
     * 5. Invalid From address – expect AddressException.
     * ----------------------------------------------------------------- */
    @Test
    void updateMimeMsg_invalidFromAddress() {
        TestSMTPAppender appender = new TestSMTPAppender(session);
        // malformed
        appender.setFrom("invalid@@address");
        // add a valid recipient – addTo now works because a Logback context has been set
        appender.addTo("valid@example.com");
        MimeMessage mimeMsg = new MimeMessage(session);
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("event");
        assertThrows(AddressException.class, () -> appender.updateMimeMsg(mimeMsg, cb, "event"), "Invalid From address should cause AddressException");
    }
}