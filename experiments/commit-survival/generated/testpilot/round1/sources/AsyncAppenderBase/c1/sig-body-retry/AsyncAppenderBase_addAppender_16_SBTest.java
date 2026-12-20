package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AsyncAppenderBase_addAppender_16_SBTest {

    /**
     * Verify that {@link AsyncAppenderBase#addAppender(ch.qos.logback.core.Appender)} attaches the
     * first appender and ignores any subsequent ones, emitting a warning.
     */
    @Test
    public void testAddAppender() {
        // --------------------------------------------------------------------
        // 1. Create a concrete AsyncAppenderBase instance (the abstract method
        //    `append` is a no‑op for the purpose of this test) and give it a
        //    Context so that a StatusManager is available.
        // --------------------------------------------------------------------
        class TestAsyncAppender extends AsyncAppenderBase<Object> {
            @Override
            protected void append(Object eventObject) {
                // no‑op – we are only interested in addAppender behaviour
            }
        }
        TestAsyncAppender async = new TestAsyncAppender();

        // Provide a Context (which supplies a StatusManager) and start the appender.
        ContextBase context = new ContextBase();
        async.setContext(context);
        async.start();

        // --------------------------------------------------------------------
        // 2. Prepare two mock appenders with distinct names.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(appender1.getName()).thenReturn("first");

        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(appender2.getName()).thenReturn("second");

        // --------------------------------------------------------------------
        // 3. Add the first appender – it should be attached.
        // --------------------------------------------------------------------
        async.addAppender(appender1);
        assertSame("first appender should be attached", appender1, async.getAppender("first"));
        assertNull("second appender must not be present yet", async.getAppender("second"));

        // --------------------------------------------------------------------
        // 4. Attempt to add a second appender – it must be ignored.
        // --------------------------------------------------------------------
        async.addAppender(appender2);
        // second appender is still not attached
        assertNull("second appender must be ignored", async.getAppender("second"));
        // first appender remains attached
        assertSame("first appender must still be attached", appender1, async.getAppender("first"));

        // --------------------------------------------------------------------
        // 5. Verify that a warning was recorded in the status manager.
        // --------------------------------------------------------------------
        StatusManager sm = async.getStatusManager();
        assertNotNull("status manager should be present", sm);
        boolean warningFound = sm.getCopyOfStatusList().stream()
                .anyMatch(s -> s.getLevel() == Status.WARN &&
                        s.getMessage().contains("One and only one appender may be attached"));
        assertTrue("A warning about multiple appenders should have been logged", warningFound);

        // Clean up
        async.stop();
    }
}
