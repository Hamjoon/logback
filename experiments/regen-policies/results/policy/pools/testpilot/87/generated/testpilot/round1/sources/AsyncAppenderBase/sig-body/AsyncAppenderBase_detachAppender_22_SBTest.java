package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AsyncAppenderBase_detachAppender_22_SBTest {

    @Test
    public void testDetachAppender() throws Exception {
        // Create a mock appender that will be passed to detachAppender
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = (Appender<String>) Mockito.mock(Appender.class);

        // Mock the AppenderAttachableImpl that AsyncAppenderBase delegates to
        @SuppressWarnings("unchecked")
        AppenderAttachableImpl<String> mockAai = (AppenderAttachableImpl<String>) Mockito.mock(AppenderAttachableImpl.class);
        Mockito.when(mockAai.detachAppender(mockAppender)).thenReturn(true);

        // Create a concrete AsyncAppenderBase instance (anonymous subclass) for testing
        AsyncAppenderBase<String> asyncAppender = new AsyncAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No-op for test
            }
        };

        // Replace the internal aai field with our mock using reflection
        Field aaiField = AsyncAppenderBase.class.getDeclaredField("aai");
        aaiField.setAccessible(true);
        aaiField.set(asyncAppender, mockAai);

        // Invoke the method under test
        boolean result = asyncAppender.detachAppender(mockAppender);

        // Verify the result is the value returned by the mocked aai
        assertTrue("detachAppender should return true as delegated by aai", result);

        // Verify that the delegate was called exactly once with the same appender
        Mockito.verify(mockAai, Mockito.times(1)).detachAppender(mockAppender);
    }
}
