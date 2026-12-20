package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Iterator;

/**
 * Tests for {@link AsyncAppenderBase#addAppender(Appender)}.
 */
public class AsyncAppenderBase_addAppender_17_SBTest {

    /**
     * Concrete AsyncAppenderBase used for testing. It exposes the internal
     * {@code aai} (AppenderAttachableImpl) so we can inspect attached appenders.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in addAppender behaviour.
        }

        /** Returns the number of appenders currently attached. */
        int getAttachedAppenderCount() {
            int cnt = 0;
            Iterator<Appender<Object>> it = aai.iteratorForAppenders();
            while (it.hasNext()) {
                it.next();
                cnt++;
            }
            return cnt;
        }

        /** Returns the first (and only) attached appender, or {@code null}. */
        Appender<Object> getFirstAppender() {
            Iterator<Appender<Object>> it = aai.iteratorForAppenders();
            return it.hasNext() ? it.next() : null;
        }
    }

    @Test
    public void testAddAppender() {
        // ----- arrange -------------------------------------------------------
        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = Mockito.mock(Appender.class);
        Mockito.when(appender1.getName()).thenReturn("app1");

        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = Mockito.mock(Appender.class);
        Mockito.when(appender2.getName()).thenReturn("app2");

        // Spy the concrete async appender so we can verify protected logging calls.
        TestAsyncAppender async = Mockito.spy(new TestAsyncAppender());

        // ----- act & assert – first appender ---------------------------------
        async.addAppender(appender1);

        // The first appender should be attached and an INFO message logged.
        Mockito.verify(async).addInfo(Mockito.contains("Attaching appender named [app1]"));
        Mockito.verify(async, Mockito.never()).addWarn(Mockito.anyString());

        assertEquals("Exactly one appender should be attached after first add.",
                1, async.getAttachedAppenderCount());
        assertSame("The attached appender must be the first one supplied.",
                appender1, async.getFirstAppender());

        // ----- act & assert – second appender --------------------------------
        async.addAppender(appender2);

        // One WARN message is expected for the second (rejected) appender.
        Mockito.verify(async, Mockito.times(1)).addWarn(Mockito.anyString());

        // No additional appender must have been attached.
        assertEquals("Only the first appender should remain attached after second add.",
                1, async.getAttachedAppenderCount());
        assertSame("The attached appender must still be the first one.",
                appender1, async.getFirstAppender());
    }
}
