package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.TriggeringPolicy;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.File;
import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RollingFileAppender_subAppend_6_SBTest {

    @Test
    public void testSubAppend() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a temporary file – the appender will try to write to it
        File tempFile = File.createTempFile("rfatest", ".log");
        tempFile.deleteOnExit();

        // create a real RollingFileAppender instance (type Object is sufficient)
        RollingFileAppender<Object> realAppender = new RollingFileAppender<>();
        realAppender.setContext(new ContextBase());
        realAppender.setFile(tempFile.getAbsolutePath());

        // mock a TriggeringPolicy that always triggers a rollover
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> mockPolicy = mock(TriggeringPolicy.class);
        when(mockPolicy.isTriggeringEvent(anyString(), any()))
                .thenReturn(true);
        realAppender.setTriggeringPolicy(mockPolicy);

        // start the appender so that internal structures (e.g. lock) are ready
        realAppender.start();

        // spy the appender to be able to verify that rollover() is invoked
        @SuppressWarnings("unchecked")
        RollingFileAppender<Object> appenderSpy = spy(realAppender);

        // ----- act -----------------------------------------------------------
        // invoke the protected subAppend method via reflection
        Method subAppend = RollingFileAppender.class
                .getDeclaredMethod("subAppend", Object.class);
        subAppend.setAccessible(true);
        Object dummyEvent = new Object(); // the actual content is irrelevant
        subAppend.invoke(appenderSpy, dummyEvent);

        // ----- assert ---------------------------------------------------------
        // 1. the triggering policy must have been consulted with the current file name
        ArgumentCaptor<String> fileCaptor = ArgumentCaptor.forClass(String.class);
        verify(mockPolicy, times(1))
                .isTriggeringEvent(fileCaptor.capture(), eq(dummyEvent));
        assertEquals(tempFile.getAbsolutePath(), fileCaptor.getValue());

        // 2. because the policy returned true, rollover() must have been called exactly once
        verify(appenderSpy, times(1)).rollover();

        // 3. after subAppend the underlying FileAppender should have attempted to write.
        //    We can check that the output stream is non‑null (it is created lazily on first write).
        //    Use reflection to read the private 'outputStream' field from FileAppender.
        Method getOutputStream = FileAppender.class
                .getDeclaredMethod("getOutputStream");
        getOutputStream.setAccessible(true);
        Object outStream = getOutputStream.invoke(appenderSpy);
        assertNotNull("FileAppender should have opened an output stream", outStream);
    }
}
