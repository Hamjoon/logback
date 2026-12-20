package ch.qos.logback.core.net;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import org.mockito.Mockito;

import javax.mail.Session;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import java.util.Properties;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Tests the protected {@code updateMimeMsg} method of {@link SMTPAppenderBase}.
 */
public class SMTPAppenderBase_updateMimeMsg_7_STest {

    /**
     * Concrete subclass that exposes the protected {@code updateMimeMsg} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<ILoggingEvent> {

        // expose the protected method for testing
        public void callUpdateMimeMsg(MimeMessage mimeMsg,
                                      CyclicBuffer<ILoggingEvent> cb,
                                      ILoggingEvent lastEventObject) {
            super.updateMimeMsg(mimeMsg, cb, lastEventObject);
        }

        // -----------------------------------------------------------------
        // The abstract methods required by SMTPAppenderBase
        // -----------------------------------------------------------------
        @Override
        public String getSubject() {
            // the base class stores the subject in a protected field named 'subject'
            return this.subject;
        }

        @Override
        public String getFrom() {
            // the base class stores the from address in a protected field named 'from'
            return this.from;
        }

        @Override
        public String[] getTo() {
            // the base class stores the to‑addresses in a protected field named 'to'
            return this.to;
        }

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            // For the purpose of this test the concrete layout is not needed.
            // Returning null is acceptable because the test never uses the result.
            return null;
        }
    }

    @Test
    public void testUpdateMimeMsg() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a dummy JavaMail session and a MimeMessage instance.
        // -----------------------------------------------------------------
        Session session = Session.getInstance(new Properties());
        MimeMessage mimeMsg = new MimeMessage(session);

        // -----------------------------------------------------------------
        // 2. Create two mock logging events and a mock layout that formats them.
        // -----------------------------------------------------------------
        ILoggingEvent ev1 = Mockito.mock(ILoggingEvent.class);
        ILoggingEvent ev2 = Mockito.mock(ILoggingEvent.class);

        Layout<ILoggingEvent> layout = Mockito.mock(Layout.class);
        Mockito.when(layout.doLayout(ev1)).thenReturn("formatted‑event‑1");
        Mockito.when(layout.doLayout(ev2)).thenReturn("formatted‑event‑2");

        // -----------------------------------------------------------------
        // 3. Fill a CyclicBuffer with the two events.
        // -----------------------------------------------------------------
        CyclicBuffer<ILoggingEvent> buffer = new CyclicBuffer<>(5);
        buffer.add(ev1);
        buffer.add(ev2);

        // -----------------------------------------------------------------
        // 4. Configure the test appender (subject, from, to, layout).
        // -----------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setSubject("Test‑Subject");
        appender.setFrom("sender@example.com");
        appender.addTo("receiver@example.com");
        appender.setLayout(layout);
        // start() initialises internal state that updateMimeMsg expects
        appender.start();

        // -----------------------------------------------------------------
        // 5. Invoke the method under test.
        // -----------------------------------------------------------------
        appender.callUpdateMimeMsg(mimeMsg, buffer, ev2);

        // -----------------------------------------------------------------
        // 6. Verify that the MimeMessage has been populated correctly.
        // -----------------------------------------------------------------
        // Subject must be the one we set.
        assertEquals("Test‑Subject", mimeMsg.getSubject());

        // The content should be a multipart containing one part per event.
        Object contentObj = mimeMsg.getContent();
        assertTrue(contentObj instanceof MimeMultipart);
        MimeMultipart multipart = (MimeMultipart) contentObj;

        // Expect exactly two parts (one for each event in the buffer).
        assertThat(multipart.getCount(), is(2));

        // Verify the body of each part matches the layout output.
        String part0 = (String) multipart.getBodyPart(0).getContent();
        String part1 = (String) multipart.getBodyPart(1).getContent();

        assertThat(part0, is("formatted‑event‑1"));
        assertThat(part1, is("formatted‑event‑2"));
    }
}
