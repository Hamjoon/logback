package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AsyncAppenderBase_detachAndStopAllAppenders_21_SBTest {

    @Test
    public void testDetachAndStopAllAppenders() throws Exception {
        // Create a concrete AsyncAppenderBase instance (append is a no‑op)
        AsyncAppenderBase<String> appender = new AsyncAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for testing
            }
        };

        // Replace the private 'aai' field with a Mockito mock
        Field aaiField = AsyncAppenderBase.class.getDeclaredField("aai");
        aaiField.setAccessible(true);
        @SuppressWarnings("unchecked")
        AppenderAttachableImpl<String> mockAai = mock(AppenderAttachableImpl.class);
        aaiField.set(appender, mockAai);

        // Invoke the method under test
        appender.detachAndStopAllAppenders();

        // Verify that the delegate method was called exactly once
        verify(mockAai, times(1)).detachAndStopAllAppenders();

        // Additionally, assert that the field still references the mock (sanity check)
        assertSame("The internal aai should still be the mock after invocation",
                mockAai, aaiField.get(appender));
    }
}
