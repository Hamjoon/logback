package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import jakarta.mail.Message;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code updateMimeMsg} method of {@link SMTPAppenderBase}.
 */
public class SMTPAppenderBase_updateMimeMsg_7_SBDTest {

    /**
     * Concrete subclass that exposes the protected {@code updateMimeMsg} method.
     * It also provides a minimal implementation of the abstract {@code makeNewToPatternLayout}
     * method required by {@link SMTPAppenderBase}.
     */
    private static class TestAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – we never actually append anything in this test.
        }

        /**
         * The real {@code SMTPAppenderBase} requires a {@code Layout} for the "To" field.
         * For the purpose of this test a very simple layout that just returns the pattern
         * string is sufficient.
         */
        @Override
        protected LayoutBase<Object> makeNewToPatternLayout(String pattern) {
            return new LayoutBase<Object>() {
                @Override
                public String doLayout(Object event) {
                    return pattern;
                }
            };
        }

        /**
         * Helper that forwards the call to the protected method we want to test.
         */
        void callUpdate(MimeMessage mimeMsg,
                        CyclicBuffer<Object> cb,
                        Object lastEventObject) {
            super.updateMimeMsg(mimeMsg, cb, lastEventObject);
        }
    }

    @Test
    public void testUpdateMimeMsg() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – configure a concrete appender and a mocked MimeMessage
        // -----------------------------------------------------------------
        TestAppender appender = new TestAppender();
        appender.setSubject("Test Subject");
        appender.setFrom("sender@example.com");
        appender.addTo("receiver@example.com");   // SMTPAppenderBase uses addTo()
        // start() initialises internal state that updateMimeMsg relies on
        appender.start();

        MimeMessage mimeMsg = Mockito.mock(MimeMessage.class);
        CyclicBuffer<Object> cb = new CyclicBuffer<>(0); // empty buffer – not used by the method

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        appender.callUpdate(mimeMsg, cb, null);

        // -----------------------------------------------------------------
        // Assert – verify that the MimeMessage was populated correctly
        // -----------------------------------------------------------------
        // subject
        Mockito.verify(mimeMsg).setSubject("Test Subject");

        // from address
        ArgumentCaptor<InternetAddress> fromCaptor = ArgumentCaptor.forClass(InternetAddress.class);
        Mockito.verify(mimeMsg).setFrom(fromCaptor.capture());
        assertEquals("sender@example.com", fromCaptor.getValue().getAddress());

        // TO recipient
        ArgumentCaptor<InternetAddress> toCaptor = ArgumentCaptor.forClass(InternetAddress.class);
        Mockito.verify(mimeMsg).addRecipient(Mockito.eq(Message.RecipientType.TO), toCaptor.capture());
        assertEquals("receiver@example.com", toCaptor.getValue().getAddress());
    }
}
