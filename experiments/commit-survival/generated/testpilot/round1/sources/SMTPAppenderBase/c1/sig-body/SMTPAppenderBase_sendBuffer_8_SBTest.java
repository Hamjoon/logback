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
import java.util.Collections;
import java.util.Properties;

import static org.junit.Assert.*;

public class SMTPAppenderBase_sendBuffer_8_SBTest {

    /**
     * Minimal concrete subclass that exposes the protected {@code sendBuffer} method
     * and supplies the required collaborators (layout, session, address handling, …).
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        TestSMTPAppender() {
            // simple layout that returns deterministic strings
            this.layout = new SimpleLayout();

            // no subject layout – we want the default subject path
            this.subjectLayout = null;

            // a real (but inert) JavaMail Session
            this.session = Session.getInstance(new Properties());

            // from address – any valid address works
            this.from = "test@example.com";

            // charset used by the layout
            this.charsetEncoding = "UTF-8";
        }

        /** expose the protected method for the test */
        void callSendBuffer(CyclicBuffer<String> cb, String lastEvent) {
            super.sendBuffer(cb, lastEvent);
        }

        /** use a fixed destination address for every event */
        @Override
        protected java.util.List<InternetAddress> parseAddress(String eventObject) {
            return Collections.singletonList(new InternetAddress("dest@example.com"));
        }

        /** simple conversion of a string address to an {@link InternetAddress} */
        @Override
        protected InternetAddress getAddress(String address) {
            return new InternetAddress(address);
        }
    }

    /** Very small Layout implementation that supplies all header/footer methods used by the appender */
    private static class SimpleLayout implements Layout<String> {

        @Override
        public String doLayout(String event) {
            return "EVENT:" + event + "\n";
        }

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
        public void start() { }

        @Override
        public void stop() { }

        @Override
        public boolean isStarted() { return true; }

        @Override
        public void setContext(ch.qos.logback.core.Context context) { }

        @Override
        public ch.qos.logback.core.Context getContext() { return null; }

        @Override
        public void addError(String msg) { }

        @Override
        public void addError(String msg, Throwable ex) { }

        @Override
        public void addInfo(String msg) { }

        @Override
        public void addInfo(String msg, Throwable ex) { }

        @Override
        public void addWarn(String msg) { }

        @Override
        public void addWarn(String msg, Throwable ex) { }
    }

    @Test
    public void testSendBuffer() throws Exception {
        // ------------------------------------------------------------
        // Arrange – build a buffer with two events and a concrete appender
        // ------------------------------------------------------------
        CyclicBuffer<String> buffer = new CyclicBuffer<>(5);
        buffer.add("first");
        buffer.add("second");               // this will be the lastEventObject

        TestSMTPAppender appender = new TestSMTPAppender();

        // ------------------------------------------------------------
        // Act – invoke the method while mocking the static Transport.send(...)
        // ------------------------------------------------------------
        try (MockedStatic<Transport> mockedTransport = Mockito.mockStatic(Transport.class)) {
            appender.callSendBuffer(buffer, "second");

            // capture the MimeMessage that the appender tried to send
            ArgumentCaptor<MimeMessage> msgCaptor = ArgumentCaptor.forClass(MimeMessage.class);
            mockedTransport.verify(() -> Transport.send(msgCaptor.capture()));
            MimeMessage sentMsg = msgCaptor.getValue();

            // ------------------------------------------------------------
            // Assert – verify the message content
            // ------------------------------------------------------------
            // 1. Subject must be the default one because we did not set a subjectLayout
            assertEquals("Undefined subject", sentMsg.getSubject());

            // 2. Destination address must be the one returned by parseAddress(...)
            Address[] to = sentMsg.getRecipients(Message.RecipientType.TO);
            assertNotNull(to);
            assertEquals(1, to.length);
            assertEquals("dest@example.com", ((InternetAddress) to[0]).getAddress());

            // 3. The body must contain the headers, the two events, and the footers in order
            Object content = sentMsg.getContent();
            assertTrue(content instanceof MimeMultipart);
            MimeMultipart mp = (MimeMultipart) content;
            assertEquals(1, mp.getCount());

            MimeBodyPart part = (MimeBodyPart) mp.getBodyPart(0);
            String body = (String) part.getContent();

            // Build the expected body string
            StringBuilder expected = new StringBuilder();
            expected.append(appender.layout.getFileHeader());
            expected.append(appender.layout.getPresentationHeader());
            // events from the buffer (order preserved)
            expected.append(appender.layout.doLayout("first"));
            expected.append(appender.layout.doLayout("second"));
            expected.append(appender.layout.getPresentationFooter());
            expected.append(appender.layout.getFileFooter());

            assertEquals(expected.toString(), body);
        }
    }
}
