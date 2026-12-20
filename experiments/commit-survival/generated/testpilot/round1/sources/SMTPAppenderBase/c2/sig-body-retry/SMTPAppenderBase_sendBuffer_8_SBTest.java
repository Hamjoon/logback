package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.classic.PatternLayout;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import java.util.Date;
import java.util.Properties;

import static org.junit.Assert.*;

public class SMTPAppenderBase_sendBuffer_8_SBTest {

    /**
     * Concrete subclass that exposes the protected {@code sendBuffer} method for testing
     * and implements the abstract {@code makeNewToPatternLayout} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op – not needed for this test
        }

        // expose the protected method
        public void callSendBuffer(CyclicBuffer<Object> cb, Object lastEvent) {
            super.sendBuffer(cb, lastEvent);
        }

        // SMTPAppenderBase requires a concrete implementation for creating a PatternLayout
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout pl = new PatternLayout();
            pl.setPattern(pattern);
            // the context is provided by the parent AppenderBase; ensure it is set before start()
            pl.setContext(getContext());
            pl.start();
            return pl;
        }
    }

    @Test
    public void testSendBuffer() throws Exception {
        // ----- mocks & test data -------------------------------------------------
        Layout<Object> layout = Mockito.mock(Layout.class);
        Mockito.when(layout.getFileHeader()).thenReturn("FILE_HEADER\n");
        Mockito.when(layout.getPresentationHeader()).thenReturn("PRES_HEADER\n");
        Mockito.when(layout.getPresentationFooter()).thenReturn("\nPRES_FOOTER");
        Mockito.when(layout.getFileFooter()).thenReturn("\nFILE_FOOTER");
        Mockito.when(layout.getContentType()).thenReturn("text/plain");
        // each event will be rendered as this line
        Mockito.when(layout.doLayout(Mockito.any())).thenReturn("EVENT_LINE\n");

        Layout<Object> subjectLayout = Mockito.mock(Layout.class);
        // include a newline to test truncation logic
        Mockito.when(subjectLayout.doLayout(Mockito.any())).thenReturn("Subject line\nextra");

        // a real (but inert) Jakarta Mail Session
        Session session = Session.getInstance(new Properties());

        // ----- appender configuration -------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setLayout(layout);
        appender.setSubjectLayout(subjectLayout);
        appender.setSession(session);
        appender.setFrom("sender@example.com");
        appender.setTo("dest@example.com");
        appender.setCharsetEncoding("UTF-8");

        // ----- buffer with two dummy events --------------------------------------
        CyclicBuffer<Object> cb = new CyclicBuffer<>(2);
        cb.add("event1");
        cb.add("event2");

        // ----- capture the MimeMessage passed to Transport.send ------------------
        ArgumentCaptor<MimeMessage> messageCaptor = ArgumentCaptor.forClass(MimeMessage.class);
        try (MockedStatic<Transport> mockedTransport = Mockito.mockStatic(Transport.class)) {
            mockedTransport.when(() -> Transport.send(messageCaptor.capture()))
                    .thenAnswer(invocation -> null); // do nothing

            // ----- invoke the method under test ----------------------------------
            appender.callSendBuffer(cb, "lastEventObject");

            // ----- verify that Transport.send was called exactly once -------------
            mockedTransport.verify(() -> Transport.send(Mockito.any(MimeMessage.class)),
                    Mockito.times(1));
        }

        // ----- inspect the captured MimeMessage ---------------------------------
        MimeMessage sentMsg = messageCaptor.getValue();
        assertNotNull("MimeMessage should have been captured", sentMsg);

        // subject must be truncated at the first newline
        assertEquals("Subject line", sentMsg.getSubject());

        // recipients must contain the address we configured
        Address[] recipients = sentMsg.getAllRecipients();
        assertNotNull(recipients);
        assertEquals(1, recipients.length);
        assertEquals("dest@example.com", ((InternetAddress) recipients[0]).getAddress());

        // content must be a multipart with a single body part containing the assembled text
        Object content = sentMsg.getContent();
        assertTrue("Content should be a Multipart", content instanceof Multipart);
        Multipart mp = (Multipart) content;
        assertEquals(1, mp.getCount());

        BodyPart part = mp.getBodyPart(0);
        assertTrue(part instanceof MimeBodyPart);
        String body = (String) part.getContent();

        // Expected body composition:
        // header + presentationHeader + rendered events + presentationFooter + footer
        String expectedBody = ""
                + "FILE_HEADER\n"
                + "PRES_HEADER\n"
                + "EVENT_LINE\n"   // from event1
                + "EVENT_LINE\n"   // from event2
                + "\nPRES_FOOTER"
                + "\nFILE_FOOTER";

        assertEquals(expectedBody, body);
    }
}
