package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the behaviour of {@link CyclicBufferAppender#stop()}.
 * After {@code stop()} the internal cyclic buffer must be cleared (set to {@code null})
 * and the appender must be reported as not started.
 */
public class CyclicBufferAppender_stop_2_SBTest {

    @Test
    public void testStop() throws Exception {
        // create a concrete instance (type parameter is irrelevant for this test)
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();

        // a Context is required for start/stop lifecycle handling
        appender.setContext(new ContextBase());

        // start the appender – this should allocate the internal CyclicBuffer
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // obtain the protected field 'cb' via reflection and verify it is non‑null
        Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        Object cbBefore = cbField.get(appender);
        assertNotNull("CyclicBuffer should be created after start()", cbBefore);
        assertTrue("Field 'cb' must be an instance of CyclicBuffer",
                cbBefore instanceof CyclicBuffer);

        // now stop the appender
        appender.stop();

        // after stop the appender must report not started
        assertFalse("Appender should not be started after stop()", appender.isStarted());

        // the internal buffer must have been cleared (set to null)
        Object cbAfter = cbField.get(appender);
        assertNull("CyclicBuffer must be null after stop()", cbAfter);
    }
}
