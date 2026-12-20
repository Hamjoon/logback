package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.util.ContentTypeUtil;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.boolex.EvaluationException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.mail.Message;
import javax.mail.Session;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

/**
 * Test for the protected {@code updateMimeMsg} hook in {@link SMTPAppenderBase}.
 * The default implementation does nothing, therefore the MimeMessage should remain
 * unchanged after the call.
 */
public class SMTPAppenderBase_updateMimeMsg_7_SDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} that simply
     * returns dummy values for the abstract configuration methods.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<ch.qos.logback.classic.spi.ILoggingEvent> {

        @Override
        public String getSubject() {
            return "DummySubject";
        }

        @Override
        public String getFrom() {
            return "dummy-from@example.com";
        }

        @Override
        public String getTo() {
            return "dummy-to@example.com";
        }

        @Override
        public String getSMTPHost() {
            return "localhost";
        }

        // expose the protected method for testing
        public void callUpdateMimeMsg(MimeMessage mimeMsg,
                                      CyclicBuffer<ch.qos.logback.classic.spi.ILoggingEvent> cb,
                                      ch.qos.logback.classic.spi.ILoggingEvent lastEvent) {
            super.updateMimeMsg(mimeMsg, cb, lastEvent);
        }
    }

    @Test
    public void testUpdateMimeMsg() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a MimeMessage with known headers/fields
        // --------------------------------------------------------------------
        Session session = Session.getInstance(new Properties());
        MimeMessage mimeMsg = new MimeMessage(session);
        mimeMsg.setSubject("original-subject");
        mimeMsg.setFrom(new InternetAddress("original-from@example.com"));
        mimeMsg.addRecipient(Message.RecipientType.TO,
                new InternetAddress("original-to@example.com"));

        // --------------------------------------------------------------------
        // Prepare a CyclicBuffer containing a single mock logging event
        // --------------------------------------------------------------------
        CyclicBuffer<ch.qos.logback.classic.spi.ILoggingEvent> buffer =
                new CyclicBuffer<>(2);
        ch.qos.logback.classic.spi.ILoggingEvent mockEvent =
                Mockito.mock(ch.qos.logback.classic.spi.ILoggingEvent.class);
        Mockito.when(mockEvent.getFormattedMessage()).thenReturn("test log line");
        buffer.add(mockEvent);

        // --------------------------------------------------------------------
        // Create the concrete appender and invoke the protected hook
        // --------------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();
        // a layout is required for the appender to be in a usable state,
        // but the default implementation of updateMimeMsg does not use it.
        Layout<ch.qos.logback.classic.spi.ILoggingEvent> layout = new PatternLayoutBase<ch.qos.logback.classic.spi.ILoggingEvent>() {
            @Override
            public String doLayout(ch.qos.logback.classic.spi.ILoggingEvent event) {
                return event.getFormattedMessage();
            }
        };
        layout.start();
        appender.setLayout(layout);
        appender.start(); // start to satisfy internal checks

        // invoke the method under test
        appender.callUpdateMimeMsg(mimeMsg, buffer, mockEvent);

        // --------------------------------------------------------------------
        // Verify that the MimeMessage has not been altered by the default hook
        // --------------------------------------------------------------------
        assertEquals("original-subject", mimeMsg.getSubject());
        assertEquals("original-from@example.com",
                ((InternetAddress) mimeMsg.getFrom()[0]).getAddress());
        assertEquals("original-to@example.com",
                ((InternetAddress) mimeMsg.getRecipients(Message.RecipientType.TO)[0]).getAddress());

        // No custom header should have been added by the base implementation
        assertNull("No custom header should be present",
                mimeMsg.getHeader("X-Logback-Added"));
    }
}
