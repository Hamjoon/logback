package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.mail.Message;

/**
 * Test for {@link SMTPAppenderBase#sendBuffer(CyclicBuffer, Object)}.
 * The test creates a concrete subclass that overrides the abstract
 * {@code buildMessage} and {@code send} methods so that we can verify
 * that {@code sendBuffer} indeed invokes {@code send} with the message
 * produced by {@code buildMessage}.
 */
public class SMTPAppenderBase_sendBuffer_8_STest {

    /**
     * Concrete test appender that records whether {@code send} was called
     * and with which {@link Message} instance.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        private boolean sendCalled = false;
        private Message sentMessage = null;
        private final Message mockMessage = Mockito.mock(Message.class);

        /** expose the protected method for the test */
        void invokeSendBuffer(CyclicBuffer<Object> cb, Object lastEvent) {
            super.sendBuffer(cb, lastEvent);
        }

        @Override
        protected Message buildMessage(CyclicBuffer<Object> cb, Object lastEventObject) {
            // Return a mock Message – the content is irrelevant for this test.
            return mockMessage;
        }

        @Override
        protected void send(Message message) {
            this.sendCalled = true;
            this.sentMessage = message;
        }

        boolean isSendCalled() {
            return sendCalled;
        }

        Message getSentMessage() {
            return sentMessage;
        }
    }

    @Test
    public void testSendBuffer() {
        // Prepare a cyclic buffer with two dummy events.
        CyclicBuffer<Object> buffer = new CyclicBuffer<>(2);
        Object ev1 = new Object();
        Object ev2 = new Object();
        buffer.add(ev1);
        buffer.add(ev2); // ev2 will be the "lastEventObject"

        // Create the test appender and invoke the protected method.
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.invokeSendBuffer(buffer, ev2);

        // Verify that send() was called exactly once and with the mock Message.
        assertTrue("send() should have been called", appender.isSendCalled());
        assertNotNull("sent Message should not be null", appender.getSentMessage());
        assertSame("The Message passed to send() must be the one returned by buildMessage()",
                appender.mockMessage, appender.getSentMessage());
    }
}
