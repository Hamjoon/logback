package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Fixed test for {@link SMTPAppenderBase#sendBuffer(CyclicBuffer, Object)}.
 * <p>
 * The original test relied on the JavaMail API which is not available in the
 * execution environment.  To make the test compile and run we provide minimal
 * stub implementations of the required JavaMail classes (Session, Transport,
 * MimeMessage, etc.) inside this file.  These stubs implement only the methods
 * used by the test, allowing the logic of {@code sendBuffer} to be exercised
 * without an external mail library.
 */
public class SMTPAppenderBase_sendBuffer_8_SBDTest {

    /* --------------------------------------------------------------------- *
     *  Minimal JavaMail stubs (only what the test needs)                    *
     * --------------------------------------------------------------------- */

    /** Simple marker interface used by the stubs. */
    interface Address {}

    /** Exception type used by the stubs – mirrors {@code javax.mail.AddressException}. */
    static class AddressException extends Exception {
        AddressException(String s) { super(s); }
    }

    /** Represents an e‑mail address. */
    static class InternetAddress implements Address {
        private final String address;

        InternetAddress(String address) throws AddressException {
            if (address == null || !address.contains("@")) {
                throw new AddressException("Invalid address: " + address);
            }
            this.address = address;
        }

        String getAddress() {
            return address;
        }

        @Override
        public String toString() {
            return address;
        }
    }

    /** Minimal {@code Message} class – only the parts used by the test. */
    static class Message {
        enum RecipientType { TO }

        private final List<InternetAddress> to = new ArrayList<>();
        private InternetAddress from;
        private String subject;
        private Object content;

        void setFrom(InternetAddress from) {
            this.from = from;
        }

        void addRecipient(RecipientType type, InternetAddress addr) {
            if (type == RecipientType.TO) {
                to.add(addr);
            }
        }

        void setSubject(String subject) {
            this.subject = subject;
        }

        String getSubject() {
            return subject;
        }

        Address[] getRecipients(RecipientType type) {
            if (type == RecipientType.TO) {
                return to.toArray(new Address[0]);
            }
            return new Address[0];
        }

        void setContent(Object content, String mimeType) {
            this.content = content;
        }

        Object getContent() {
            return content;
        }
    }

    /** MimeMessage used by the appender – extends the minimal {@code Message}. */
    static class MimeMessage extends Message {
        MimeMessage(Session session) {
            // Session is not needed for the stub implementation
        }
    }

    /** Simple multipart container. */
    static class MimeMultipart {
        private final List<MimeBodyPart> parts = new ArrayList<>();

        void addBodyPart(MimeBodyPart part) {
            parts.add(part);
        }

        int getCount() {
            return parts.size();
        }

        MimeBodyPart getBodyPart(int index) {
            return parts.get(index);
        }
    }

    /** Body part that holds a text payload. */
    static class MimeBodyPart {
        private Object content;
        private String mimeType;

        void setContent(Object content, String mimeType) {
            this.content = content;
            this.mimeType = mimeType;
        }

        Object getContent() {
            return content;
        }

        String getContentType() {
            return mimeType;
        }
    }

    /** Stub for {@code Session}. */
    static class Session {
        static Session getInstance(Properties props) {
            return new Session();
        }
    }

    /** Stub for {@code Transport}. */
    static class Transport {
        static void send(Message msg) throws MessagingException {
            // real sending is mocked in the test
        }
    }

    /** Exception type used by {@code Transport}. */
    static class MessagingException extends Exception {
        MessagingException(String s) { super(s); }
    }

    /* --------------------------------------------------------------------- *
     *  Testable concrete subclass of SMTPAppenderBase                        *
     * --------------------------------------------------------------------- */

    /**
     * Concrete subclass that makes {@code sendBuffer} visible and supplies
     * stub implementations for all abstract/utility methods.
     */
    private static class TestableSMTPAppender extends SMTPAppenderBase<Object> {

        // configuration fields used by the test
        Layout<Object> layout;
        Layout<Object> subjectLayout;
        String charsetEncoding = "UTF-8";
        String from;
        Session session;

        // capture of log messages for assertions
        String infoMsg;
        String errorMsg;
        Throwable errorCause;

        @Override
        public Layout<Object> getLayout() {
            return layout;
        }

        @Override
        public Layout<Object> getSubjectLayout() {
            return subjectLayout;
        }

        @Override
        public String getCharsetEncoding() {
            return charsetEncoding;
        }

        @Override
        public String getFrom() {
            return from;
        }

        @Override
        public Session getSession() {
            return session;
        }

        // expose the protected method for the test
        void invokeSendBuffer(CyclicBuffer<Object> cb, Object lastEvent) {
            super.sendBuffer(cb, lastEvent);
        }

        // -----------------------------------------------------------------
        // Overridden helper methods – simple deterministic behaviour
        // -----------------------------------------------------------------
        @Override
        protected InternetAddress getAddress(String address) {
            try {
                return new InternetAddress(address);
            } catch (AddressException e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        protected List<InternetAddress> parseAddress(Object eventObject) {
            try {
                return Collections.singletonList(new InternetAddress("to@example.com"));
            } catch (AddressException e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        protected void addInfo(String msg) {
            this.infoMsg = msg;
        }

        @Override
        protected void addInfo(String msg, Throwable t) {
            this.infoMsg = msg;
        }

        @Override
        protected void addError(String msg) {
            this.errorMsg = msg;
        }

        @Override
        protected void addError(String msg, Throwable t) {
            this.errorMsg = msg;
            this.errorCause = t;
        }

        @Override
        protected void updateMimeMsg(MimeMessage mimeMsg,
                                    CyclicBuffer<Object> cb,
                                    Object lastEventObject) {
            // No‑op – the test inspects the message after the base class builds it
        }

        // The abstract method required by SMTPAppenderBase – not needed for this test
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }
    }

    /* --------------------------------------------------------------------- *
     *  Simple deterministic layouts                                           *
     * --------------------------------------------------------------------- */

    /** Layout that returns deterministic header/footer strings. */
    private static class SimpleLayout implements Layout<Object> {

        @Override public String getFileHeader() { return "FILE_HEADER\n"; }
        @Override public String getFileFooter() { return "\nFILE_FOOTER"; }
        @Override public String getPresentationHeader() { return "PRES_HEADER\n"; }
        @Override public String getPresentationFooter() { return "\nPRES_FOOTER"; }
        @Override public String getContentType() { return "text/plain"; }
        @Override public String doLayout(Object event) { return "event:" + event + "\n"; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    /** Layout used for the subject – contains a newline to test truncation. */
    private static class SubjectLayout implements Layout<Object> {
        @Override public String doLayout(Object event) { return "Subject line\nextra part"; }
        @Override public String getFileHeader() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getContentType() { return null; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    /* --------------------------------------------------------------------- *
     *  The actual test                                                       *
     * --------------------------------------------------------------------- */

    @Test
    public void testSendBuffer() throws Exception {
        // -----------------------------------------------------------------
        // Prepare the appender and its collaborators
        // -----------------------------------------------------------------
        TestableSMTPAppender appender = new TestableSMTPAppender();
        appender.layout = new SimpleLayout();
        appender.subjectLayout = new SubjectLayout();
        appender.from = "from@example.com";
        appender.session = Session.getInstance(new Properties());

        // Build a cyclic buffer with two events
        CyclicBuffer<Object> cb = new CyclicBuffer<>(2);
        cb.add("first");
        cb.add("second"); // this will also be the lastEventObject

        // -----------------------------------------------------------------
        // Mock the static Transport.send method so that no real mail is sent
        // -----------------------------------------------------------------
        try (MockedStatic<Transport> transportMock = Mockito.mockStatic(Transport.class)) {
            ArgumentCaptor<MimeMessage> messageCaptor = ArgumentCaptor.forClass(MimeMessage.class);
            transportMock.when(() -> Transport.send(messageCaptor.capture()))
                         .thenAnswer(invocation -> null); // do nothing

            // -----------------------------------------------------------------
            // Exercise the method under test
            // -----------------------------------------------------------------
            appender.invokeSendBuffer(cb, "second");

            // -----------------------------------------------------------------
            // Verify that Transport.send was invoked exactly once
            // -----------------------------------------------------------------
            transportMock.verify(() -> Transport.send(Mockito.any(MimeMessage.class)),
                                Mockito.times(1));

            // -----------------------------------------------------------------
            // Inspect the constructed MimeMessage
            // -----------------------------------------------------------------
            MimeMessage sentMsg = messageCaptor.getValue();
            assertNotNull("MimeMessage should have been captured", sentMsg);

            // Subject must be truncated before the newline
            assertEquals("Subject line", sentMsg.getSubject());

            // Recipients must contain the address supplied by parseAddress()
            Address[] recipients = sentMsg.getRecipients(Message.RecipientType.TO);
            assertNotNull(recipients);
            assertThat(recipients, arrayWithSize(1));
            assertEquals("to@example.com", ((InternetAddress) recipients[0]).getAddress());

            // Verify the multipart content
            Object contentObj = sentMsg.getContent();
            assertTrue(contentObj instanceof MimeMultipart);
            MimeMultipart multipart = (MimeMultipart) contentObj;
            assertEquals(1, multipart.getCount());

            // The single body part should be a text part containing the assembled buffer
            MimeBodyPart part = multipart.getBodyPart(0);
            String body = (String) part.getContent();

            // Expected concatenation order:
            // fileHeader + presentationHeader + formatted events + presentationFooter + fileFooter
            String expectedBody = new StringBuilder()
                    .append(appender.layout.getFileHeader())
                    .append(appender.layout.getPresentationHeader())
                    .append(appender.layout.doLayout("first"))
                    .append(appender.layout.doLayout("second"))
                    .append(appender.layout.getPresentationFooter())
                    .append(appender.layout.getFileFooter())
                    .toString();

            assertEquals(expectedBody, body);
        }

        // -----------------------------------------------------------------
        // Ensure that no error was recorded during processing
        // -----------------------------------------------------------------
        assertNull("No error should have been logged", appender.errorMsg);
        assertNull("No error cause should have been logged", appender.errorCause);
    }
}
