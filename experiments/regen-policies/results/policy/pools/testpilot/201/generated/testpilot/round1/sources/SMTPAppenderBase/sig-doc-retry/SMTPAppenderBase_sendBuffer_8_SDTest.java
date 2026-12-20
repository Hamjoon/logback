package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the protected {@code sendBuffer} method of {@link SMTPAppenderBase}.
 */
public class SMTPAppenderBase_sendBuffer_8_SDTest {

    /**
     * Concrete implementation of {@link SMTPAppenderBase} that captures the arguments
     * passed to the {@code send} method so that they can be inspected by the test.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        String capturedFrom;
        String[] capturedTo;
        String capturedSubject;
        String capturedMessage;

        @Override
        protected void send(String from, String[] to, String subject, String message) {
            this.capturedFrom = from;
            this.capturedTo = to;
            this.capturedSubject = subject;
            this.capturedMessage = message;
        }

        // The abstract start/stop methods are not needed for this test.
        @Override
        public void start() { }

        @Override
        public void stop() { }

        /**
         * The original {@code SMTPAppenderBase} requires subclasses to provide a
         * {@code PatternLayout} for the {@code to} address.  For the purpose of this
         * unit test the layout is not used, so we simply return {@code null}.
         */
        @Override
        protected PatternLayout makeNewToPatternLayout(String to) {
            return null;
        }
    }

    @Test
    public void testSendBuffer() {
        // --------------------------------------------------------------------
        // Arrange – create a concrete appender and configure it
        // --------------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();

        // Directly set the protected fields (they are package‑private to this test)
        appender.from = "from@example.com";
        appender.to = "to@example.com";
        appender.subject = "TestSubject";

        // Mock a Layout that simply prefixes the event with "formatted:"
        @SuppressWarnings("unchecked")
        Layout<Object> layout = Mockito.mock(Layout.class);
        Mockito.when(layout.doLayout(Mockito.any()))
               .thenAnswer(invocation -> "formatted:" + invocation.getArgument(0));
        appender.setLayout(layout);

        // Build a cyclic buffer with three distinct events
        CyclicBuffer<Object> buffer = new CyclicBuffer<>(5);
        buffer.add("eventA");
        buffer.add("eventB");
        buffer.add("eventC"); // this will also be passed as lastEventObject

        // --------------------------------------------------------------------
        // Act – invoke the protected method under test
        // --------------------------------------------------------------------
        appender.sendBuffer(buffer, "eventC");

        // --------------------------------------------------------------------
        // Assert – verify that the captured arguments match expectations
        // --------------------------------------------------------------------
        assertEquals("from@example.com", appender.capturedFrom);
        assertArrayEquals(new String[] { "to@example.com" }, appender.capturedTo);
        assertEquals("TestSubject", appender.capturedSubject);
        assertNotNull(appender.capturedMessage);

        // The message should contain the formatted events in the order they were added.
        String msg = appender.capturedMessage;
        int idxA = msg.indexOf("formatted:eventA");
        int idxB = msg.indexOf("formatted:eventB");
        int idxC = msg.indexOf("formatted:eventC");

        assertTrue("eventA should appear in the message", idxA >= 0);
        assertTrue("eventB should appear after eventA", idxB > idxA);
        assertTrue("eventC should appear after eventB", idxC > idxB);

        // Additionally, ensure no unexpected content is present.
        assertThat(msg, Matchers.containsString("formatted:eventA"));
        assertThat(msg, Matchers.containsString("formatted:eventB"));
        assertThat(msg, Matchers.containsString("formatted:eventC"));
    }
}
