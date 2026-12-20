package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import jakarta.mail.*;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SMTPAppenderBase_sendBuffer_8_SBTest {

    /**
     * Concrete subclass that exposes the protected {@code sendBuffer} method and
     * overrides the few abstract/utility methods that would otherwise require a
     * full JavaMail environment.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        TestSMTPAppender() {
            // use a dummy name for the appender (required by AppenderBase)
            setName("TEST");
        }

        // expose the protected method for the test
        void invokeSendBuffer(CyclicBuffer<String> cb, String lastEvent) {
            sendBuffer(cb, lastEvent);
        }

        // -----------------------------------------------------------------
        // Overridden helpers to avoid external dependencies
        // -----------------------------------------------------------------
        @Override
        protected List<InternetAddress> parseAddress(String eventObject) {
            // always return a single dummy recipient
            try {
                return Collections.singletonList(new InternetAddress("recipient@example.com"));
            } catch (AddressException e) {
                return Collections.emptyList();
            }
        }

        @Override
        protected InternetAddress getAddress(String address) throws AddressException {
            return new InternetAddress(address);
        }

        @Override
        protected void updateMimeMsg(MimeMessage mimeMsg, CyclicBuffer<String> cb, String lastEventObject) {
            // no‑op for the test
        }

        @Override
        protected PatternLayout makeNewToPatternLayout(String toPattern) {
            // a minimal PatternLayout implementation – not used in this test
            PatternLayout pl = new PatternLayout();
            pl.setPattern(toPattern);
            pl.setContext(getContext());
            pl.start();
            return pl;
        }
    }

    @Test
    public void testSendBuffer() throws Exception {
        // -----------------------------------------------------------------
        // Mock layout and subject layout
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Layout<String> layout = Mockito.mock(Layout.class);
        Layout<String> subjectLayout = Mockito.mock(Layout.class);

        Mockito.when(layout.getFileHeader()).thenReturn("FILE_HEADER\n");
        Mockito.when(layout.getPresentationHeader()).thenReturn("PRES_HEADER\n");
        Mockito.when(layout.getPresentationFooter()).thenReturn("\nPRES_FOOTER");
        Mockito.when(layout.getFileFooter()).thenReturn("\nFILE_FOOTER");
        Mockito.when(layout.getContentType()).thenReturn("text/plain");
        // each event is rendered as "EVT:<event>"
        Mockito.when(layout.doLayout(Mockito.anyString()))
                .thenAnswer(invocation -> "EVT:" + invocation.getArgument(0));

        // subject layout returns a string containing a newline to test truncation
        Mockito.when(subjectLayout.doLayout(Mockito.anyString()))
                .thenReturn("Subject line with newline\nand more");

        // -----------------------------------------------------------------
        // Prepare the appender
        // -----------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setLayout(layout);
        appender.setSubjectLayout(subjectLayout);
        appender.setCharsetEncoding("UTF-8");
        appender.setFrom("sender@example.com");

        // a minimal Session (no real transport needed – we will mock Transport.send)
        Properties props = new Properties();
        props.put("mail.smtp.host", "localhost");
        Session session = Session.getInstance(props);
        // make the protected field 'session' visible via reflection
        java.lang.reflect.Field sessField = SMTPAppenderBase.class.getDeclaredField("session");
        sessField.setAccessible(true);
        sessField.set(appender, session);

        // -----------------------------------------------------------------
        // Build a CyclicBuffer with a couple of events
        // -----------------------------------------------------------------
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("first");
        cb.add("second");

        // -----------------------------------------------------------------
        // Mock static Transport.send to capture the MimeMessage
        // -----------------------------------------------------------------
        try (MockedStatic<Transport> mockedTransport = Mockito.mockStatic(Transport.class)) {
            ArgumentCaptor<MimeMessage> messageCaptor = ArgumentCaptor.forClass(MimeMessage.class);
            mockedTransport.when(() -> Transport.send(messageCaptor.capture()))
                           .thenAnswer(invocation -> null); // do nothing

            // -----------------------------------------------------------------
            // Invoke the method under test
            // -----------------------------------------------------------------
            appender.invokeSendBuffer(cb, "lastEvent");

            // -----------------------------------------------------------------
            // Verify that Transport.send was called exactly once
            // -----------------------------------------------------------------
            mockedTransport.verify(() -> Transport.send(Mockito.any(MimeMessage.class)), Mockito.times(1));

            // -----------------------------------------------------------------
            // Inspect the captured MimeMessage
            // -----------------------------------------------------------------
            MimeMessage sentMsg = messageCaptor.getValue();
            assertNotNull("MimeMessage should have been captured", sentMsg);

            // Subject must be truncated before the newline
            assertEquals("Subject line with newline", sentMsg.getSubject());

            // Recipients must contain the dummy address we supplied
            Address[] recipients = sentMsg.getRecipients(Message.RecipientType.TO);
            assertThat(recipients, arrayWithSize(1));
            assertEquals("recipient@example.com", ((InternetAddress) recipients[0]).getAddress());

            // Content type should be text/plain (as returned by layout)
            Object content = sentMsg.getContent();
            assertTrue(content instanceof Multipart);
            Multipart mp = (Multipart) content;
            assertEquals(1, mp.getCount());
            BodyPart part = mp.getBodyPart(0);
            assertEquals("text/plain; charset=UTF-8", part.getContentType());

            // Build the expected body string
            StringBuilder expected = new StringBuilder();
            expected.append("FILE_HEADER\n");
            expected.append("PRES_HEADER\n");
            // events rendered by layout.doLayout
            expected.append("EVT:first");
            expected.append("EVT:second");
            expected.append("\nPRES_FOOTER");
            expected.append("\nFILE_FOOTER");

            assertEquals(expected.toString(), part.getContent().toString().trim());
        }
    }
}
