package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_getMaxSize_7_SBDTest {

    @Test
    public void testGetMaxSize() {
        // Create a CyclicBufferAppender for a generic DeferredProcessingAware type
        CyclicBufferAppender<DeferredProcessingAware> appender = new CyclicBufferAppender<>();

        // Verify the default max size (Logback defaults to 0, meaning "unbounded")
        int defaultMaxSize = appender.getMaxSize();
        assertEquals(0, defaultMaxSize);

        // Change the max size using the public setter
        int newSize = 256;
        appender.setMaxSize(newSize);

        // The getter should now return the value we set
        assertEquals(newSize, appender.getMaxSize());
    }
}
