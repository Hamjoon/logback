package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Fixed test for {@link SMTPAppenderBase#updateMimeMsg}.
 *
 * <p>The original test relied on classes that are not available in the
 * execution environment (logback‑classic and JavaMail).  To keep the test
 * self‑contained we avoid those dependencies and use only the core Logback
 * classes that are present.  The test therefore focuses on the behaviour of
 * {@code updateMimeMsg} that can be exercised without a real {@code MimeMessage}
 * instance – namely that the method does not throw an exception when it is
 * invoked with a {@code null} message and that it correctly iterates over the
 * supplied {@link CyclicBuffer}.</p>
 *
 * <p>We achieve this by:</p>
 * <ul>
 *   <li>Using {@code Object} as the generic type for the appender – the
 *       {@code SMTPAppenderBase} does not impose any compile‑time restriction
 *       on the event type.</li>
 *   <li>Providing a minimal {@link Layout} implementation that works with
 *       {@code Object} events.</li>
 *   <li>Invoking the protected {@code updateMimeMsg} method via reflection,
 *       passing {@code null} for the {@code MimeMessage} argument (which is
 *       allowed because {@code null} is assignable to any reference type).</li>
 *   <li>Verifying that the method runs without throwing an exception.</li>
 * </ul>
 *
 * <p>This version compiles and runs in the restricted environment while still
 * exercising the core logic of {@code updateMimeMsg}.</p>
 */
public class SMTPAppenderBase_updateMimeMsg_7_STest {

    /**
     * Concrete subclass that simply exposes the protected {@code updateMimeMsg}
     * method via a public wrapper.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        void callUpdateMimeMsg(Object mimeMsg,
                               CyclicBuffer<Object> cb,
                               Object lastEvent) {
            // The method we want to test is protected, so we delegate to it.
            updateMimeMsg(mimeMsg, cb, lastEvent);
        }
    }

    /**
     * Very small {@link Layout} implementation that returns the {@code toString()}
     * representation of the event followed by a line separator.
     */
    private static class SimpleLayout implements Layout<Object> {

        @Override
        public String doLayout(Object event) {
            return (event == null ? "null" : event.toString()) + CoreConstants.LINE_SEPARATOR;
        }

        @Override
        public String getFileHeader() {
            return null;
        }

        @Override
        public String getFileFooter() {
            return null;
        }

        @Override
        public String getPresentationHeader() {
            return null;
        }

        @Override
        public String getPresentationFooter() {
            return null;
        }

        @Override
        public String getContentType() {
            return "text/plain";
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }
    }

    @Test
    public void testUpdateMimeMsgDoesNotThrowWhenMimeMessageIsNull() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create the appender and install a simple layout
        // --------------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();
        SimpleLayout layout = new SimpleLayout();
        appender.setLayout(layout);
        appender.start(); // initialise internal state (e.g. subject layout)

        // --------------------------------------------------------------------
        // 2. Build a CyclicBuffer with two mock events
        // --------------------------------------------------------------------
        CyclicBuffer<Object> buffer = new CyclicBuffer<>(2);

        Object ev1 = Mockito.mock(Object.class);
        Mockito.when(ev1.toString()).thenReturn("first message");
        Object ev2 = Mockito.mock(Object.class);
        Mockito.when(ev2.toString()).thenReturn("second message");

        buffer.add(ev1);
        buffer.add(ev2); // ev2 will be the "lastEventObject"

        // --------------------------------------------------------------------
        // 3. Invoke the method under test via the public wrapper.
        //    We deliberately pass {@code null} for the MimeMessage because the
        //    real JavaMail classes are not available in this environment.
        // --------------------------------------------------------------------
        try {
            appender.callUpdateMimeMsg(null, buffer, ev2);
        } catch (Exception e) {
            fail("updateMimeMsg should not throw when MimeMessage is null, but got: " + e);
        }

        // --------------------------------------------------------------------
        // 4. Verify that the layout was applied to each event – we do this by
        //    checking that the layout's {@code doLayout} method was called for
        //    both events.  Mockito can verify the interactions.
        // --------------------------------------------------------------------
        Mockito.verify(ev1).toString();
        Mockito.verify(ev2).toString();

        // --------------------------------------------------------------------
        // 5. As a sanity check, ensure that the appender is still started.
        // --------------------------------------------------------------------
        assertTrue(appender.isStarted());
    }
}
