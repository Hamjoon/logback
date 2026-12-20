package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SMTPAppenderBase_sendBuffer_8_SBDTest {

    /**
     * A concrete subclass that makes the protected {@code sendBuffer} method
     * accessible and overrides the abstract/utility methods that would otherwise
     * require a full JavaMail environment.
     */
    private static class TestableSMTPAppender extends SMTPAppenderBase<Object> {

        // configuration fields
        Layout<Object> layout;
        Layout<Object> subjectLayout;
        String charsetEncoding = "UTF-8";
        String from;
        Session session;

        // capture of info/error messages for possible assertions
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
        // Overridden helper methods so that no external resources are needed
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
            // always return a single, deterministic recipient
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
        protected void addError(String msg, Throwable t) {
            this.errorMsg = msg;
            this.errorCause = t;
        }

        @Override
        protected void updateMimeMsg(MimeMessage mimeMsg,
                                    CyclicBuffer<Object> cb,
                                    Object lastEventObject) {
            // no‑op for the test
        }
    }

    /**
     * Simple layout that returns deterministic strings for all header/footer
     * methods and formats the event as {@code "event:" + event}.
     */
    private static class SimpleLayout implements Layout<Object> {

        @Override
        public String getFileHeader() {
            return "FILE_HEADER\n";
        }

        @Override
        public String getFileFooter() {
            return "\nFILE_FOOTER";
        }

        @Override
        public String getPresentationHeader() {
            return "PRES_HEADER\n";
        }

        @Override
        public String getPresentationFooter() {
            return "\nPRES_FOOTER";
        }

        @Override
        public String getContentType() {
            return "text/plain";
        }

        @Override
        public String doLayout(Object event) {
            return "event:" + event + "\n";
        }

        @Override
        public void start() { }

        @Override
        public void stop() { }

        @Override
        public boolean isStarted() { return true; }
    }

    /**
     * Layout used for the subject. Returns a string that contains a newline to
     * verify that the implementation truncates the subject correctly.
     */
    private static class SubjectLayout implements Layout<Object> {

        @Override
        public String doLayout(Object event) {
            return "Subject line\nextra part";
        }

        // The remaining methods are not used by the subject handling code.
        @Override public String getFileHeader() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getContentType() { return null; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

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
            transportMock.verify(() -> Transport.send(Mockito.any(MimeMessage.class)), Mockito.times(1));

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
            MimeBodyPart part = (MimeBodyPart) multipart.getBodyPart(0);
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
