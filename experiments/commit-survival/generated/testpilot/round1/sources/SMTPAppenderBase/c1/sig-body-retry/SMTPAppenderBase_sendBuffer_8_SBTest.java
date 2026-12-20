package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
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
            setLayout(new SimpleLayout());

            // no subject layout – we want the default subject path
            setSubjectLayout(null);

            // a real (but inert) Jakarta Mail Session
            setSession(Session.getInstance(new Properties()));

            // from address – any valid address works
            setFrom("test@example.com");

            // charset used by the layout
            setCharsetEncoding("UTF-8");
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

        /** required abstract method – not used in this test */
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout pl = new PatternLayout();
            pl.setPattern(pattern);
            pl.setContext(getContext());
            pl.start();
            return pl;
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
            expected.append(appender.getLayout().getFileHeader());
            expected.append(appender.getLayout().getPresentationHeader());
            // events from the buffer (order preserved)
            expected.append(appender.getLayout().doLayout("first"));
            expected.append(appender.getLayout().doLayout("second"));
            expected.append(appender.getLayout().getPresentationFooter());
            expected.append(appender.getLayout().getFileFooter());

            assertEquals(expected.toString(), body);
        }
    }
}
