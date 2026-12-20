package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.read.CyclicBufferAppender;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link CyclicBufferAppender#setMaxSize(int)}.
 */
public class CyclicBufferAppender_setMaxSize_8_SBTest {

    @Test
    public void testSetMaxSize() throws Exception {
        // Arrange: create the appender and configure a small max size
        CyclicBufferAppender<DeferredProcessingAware> appender = new CyclicBufferAppender<>();
        int configuredSize = 5;
        appender.setMaxSize(configuredSize);

        // Act: start the appender (which creates the internal CyclicBuffer) and log more events than the size
        appender.start();
        for (int i = 0; i < configuredSize + 1; i++) {
            DeferredProcessingAware mockEvent = Mockito.mock(DeferredProcessingAware.class);
            appender.doAppend(mockEvent);
        }

        // Use reflection to obtain the private CyclicBuffer field
        Field bufferField = CyclicBufferAppender.class.getDeclaredField("cyclicBuffer");
        bufferField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<DeferredProcessingAware> buffer =
                (CyclicBuffer<DeferredProcessingAware>) bufferField.get(appender);

        // Assert: the buffer should contain exactly 'configuredSize' events (the oldest one is discarded)
        assertThat(buffer.length(), Matchers.is(configuredSize));

        // Additionally, verify that the internal CyclicBuffer's maxSize matches the value set via setMaxSize
        Field maxSizeField = CyclicBuffer.class.getDeclaredField("maxSize");
        maxSizeField.setAccessible(true);
        int actualMaxSize = (int) maxSizeField.get(buffer);
        assertThat(actualMaxSize, Matchers.is(configuredSize));
    }
}
