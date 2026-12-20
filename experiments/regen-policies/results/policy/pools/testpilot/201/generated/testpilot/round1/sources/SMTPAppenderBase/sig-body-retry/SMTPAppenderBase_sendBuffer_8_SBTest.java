package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import jakarta.mail.BodyPart;
import jakarta.mail.Message;
import jakarta.mail.Multipart;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Collections;
import java.util.Properties;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SMTPAppenderBase_sendBuffer_8_SBTest {

    /**
     * Subclass that makes the protected {@code sendBuffer} method accessible and supplies
     * minimal implementations of the abstract/required methods.
     */
    static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        /** expose the protected method for the test */
        void callSendBuffer(CyclicBuffer<Object> cb, Object lastEvent) {
            super.sendBuffer(cb, lastEvent);
        }

        @Override
        protected java.util.List<InternetAddress> parseAddress(Object event) {
            try {
                return Collections.singletonList(new InternetAddress("to@example.com"));
            } catch (Exception e) {
                return Collections.emptyList();
            }
        }

        @Override
        protected InternetAddress getAddress(String address) {
            try {
                return new InternetAddress(address);
            } catch (Exception e) {
                return null;
            }
        }

        /**
         * The base class requires a concrete implementation of this method.
         * For the purpose of this test we can simply return {@code null}
         * because the method is never exercised.
         */
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }
    }

    @Test
    public void testSendBuffer() throws Exception {
        /* -------------------------------------------------
         * 1. Mock the Layouts used by the appender
         * ------------------------------------------------- */
        @SuppressWarnings("unchecked")
        Layout<Object> layout = Mockito.mock(Layout.class);
        @SuppressWarnings("unchecked")
        Layout<Object> subjectLayout = Mockito.mock(Layout.class);

        // file / presentation headers & footers
        Mockito.when(layout.getFileHeader()).thenReturn("FILE_HEADER\n");
        Mockito.when(layout.getPresentationHeader()).thenReturn("PRES_HEADER\n");
        Mockito.when(layout.getPresentationFooter()).thenReturn("\nPRES_FOOTER");
        Mockito.when(layout.getFileFooter()).thenReturn("\nFILE_FOOTER");
        // content type – textual so setText() will be used
        Mockito.when(layout.getContentType()).thenReturn("text/plain");
        // each event is turned into a line
        Mockito.when(layout.doLayout(Mockito.any()))
                .thenAnswer(inv -> "LINE:" + inv.getArgument(0));

        // subject layout returns a string containing a newline (to test truncation)
        Mockito.when(subjectLayout.doLayout(Mockito.any()))
                .thenReturn("My Subject\nSecond line");

        /* -------------------------------------------------
         * 2. Prepare the appender instance and inject fields
         * ------------------------------------------------- */
        TestSMTPAppender appender = new TestSMTPAppender();

        // use reflection because the fields are protected in the base class
        java.lang.reflect.Field fLayout = SMTPAppenderBase.class.getDeclaredField("layout");
        fLayout.setAccessible(true);
        fLayout.set(appender, layout);

        java.lang.reflect.Field fSubjectLayout = SMTPAppenderBase.class.getDeclaredField("subjectLayout");
        fSubjectLayout.setAccessible(true);
        fSubjectLayout.set(appender, subjectLayout);

        java.lang.reflect.Field fCharset = SMTPAppenderBase.class.getDeclaredField("charsetEncoding");
        fCharset.setAccessible(true);
        fCharset.set(appender, "UTF-8");

        java.lang.reflect.Field fSession = SMTPAppenderBase.class.getDeclaredField("session");
        fSession.setAccessible(true);
        Session session = Session.getInstance(new Properties()); // dummy session
        fSession.set(appender, session);

        java.lang.reflect.Field fFrom = SMTPAppenderBase.class.getDeclaredField("from");
        fFrom.setAccessible(true);
        fFrom.set(appender, "from@example.com");

        /* -------------------------------------------------
         * 3. Build a CyclicBuffer with a few events
         * ------------------------------------------------- */
        CyclicBuffer<Object> cb = new CyclicBuffer<>(5);
        cb.add("event1");
        cb.add("event2");
        cb.add("event3");
        Object lastEvent = "lastEvent";

        /* -------------------------------------------------
         * 4. Mock static Transport.send to capture the MimeMessage
         * ------------------------------------------------- */
        try (MockedStatic<Transport> mockedTransport = Mockito.mockStatic(Transport.class)) {
            mockedTransport.when(() -> Transport.send(Mockito.any(MimeMessage.class)))
                    .thenAnswer(inv -> null); // no‑op

            // invoke the method under test
            appender.callSendBuffer(cb, lastEvent);

            // capture the MimeMessage that was handed to Transport.send
            ArgumentCaptor<MimeMessage> msgCaptor = ArgumentCaptor.forClass(MimeMessage.class);
            mockedTransport.verify(() -> Transport.send(msgCaptor.capture()));
            MimeMessage sentMsg = msgCaptor.getValue();

            /* -------------------------------------------------
             * 5. Verify subject handling (newline truncated)
             * ------------------------------------------------- */
            assertEquals("My Subject", sentMsg.getSubject());

            /* -------------------------------------------------
             * 6. Verify recipients, from address and charset
             * ------------------------------------------------- */
            assertArrayEquals(
                    new InternetAddress[]{new InternetAddress("to@example.com")},
                    sentMsg.getRecipients(Message.RecipientType.TO));
            assertEquals(new InternetAddress("from@example.com"), sentMsg.getFrom()[0]);

            /* -------------------------------------------------
             * 7. Verify the body content assembled from headers,
             *    events and footers.
             * ------------------------------------------------- */
            Object content = sentMsg.getContent();
            assertTrue(content instanceof Multipart);
            Multipart mp = (Multipart) content;
            assertEquals(1, mp.getCount());

            BodyPart part = mp.getBodyPart(0);
            String body = (String) part.getContent();

            // check that each piece contributed by the layout appears
            assertThat(body, containsString("FILE_HEADER"));
            assertThat(body, containsString("PRES_HEADER"));
            assertThat(body, containsString("LINE:event1"));
            assertThat(body, containsString("LINE:event2"));
            assertThat(body, containsString("LINE:event3"));
            assertThat(body, containsString("PRES_FOOTER"));
            assertThat(body, containsString("FILE_FOOTER"));
        }
    }
}
