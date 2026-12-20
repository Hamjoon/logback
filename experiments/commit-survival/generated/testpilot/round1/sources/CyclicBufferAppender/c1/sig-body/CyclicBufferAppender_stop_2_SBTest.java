package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the behaviour of {@link CyclicBufferAppender#stop()}.
 *
 * The method is expected to:
 * <ul>
 *   <li>null‑out the internal {@code CyclicBuffer} instance</li>
 *   <li>invoke {@code super.stop()}, which clears the {@code started} flag</li>
 * </ul>
 */
public class CyclicBufferAppender_stop_2_SBTest {

    @Test
    public void testStop() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a real CyclicBufferAppender, configure it and start it
        // -----------------------------------------------------------------
        CyclicBufferAppender<ILoggingEvent> appender = new CyclicBufferAppender<>();
        appender.setBufferSize(5);          // any positive size
        appender.start();

        // Verify that the buffer has been created (non‑null) after start()
        Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        Object cbBefore = cbField.get(appender);
        assertNotNull("CyclicBuffer should be initialised after start()", cbBefore);
        assertTrue("CyclicBuffer should be of type CyclicBuffer", cbBefore instanceof CyclicBuffer);

        // -----------------------------------------------------------------
        // Act – stop the appender
        // -----------------------------------------------------------------
        appender.stop();

        // -----------------------------------------------------------------
        // Assert – the internal buffer must be null and the appender must be stopped
        // -----------------------------------------------------------------
        Object cbAfter = cbField.get(appender);
        assertNull("CyclicBuffer must be cleared (null) after stop()", cbAfter);
        assertFalse("Appender must report not started after stop()", appender.isStarted());
    }
}
