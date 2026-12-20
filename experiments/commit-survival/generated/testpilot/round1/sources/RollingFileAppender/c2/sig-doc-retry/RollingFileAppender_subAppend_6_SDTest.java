package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class RollingFileAppender_subAppend_6_SDTest {

    @Test
    public void testSubAppend() throws IOException {
        // ----- arrange -------------------------------------------------------
        // temporary file for the appender to write into
        File tempFile = File.createTempFile("rollingTest", ".log");
        tempFile.deleteOnExit();

        // create the appender instance
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        // ContextUtil#getContext() is an instance method, not static
        appender.setContext(new ContextUtil().getContext());
        appender.setFile(tempFile.getAbsolutePath());

        // mock encoder – simply returns a constant byte array for any event
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        when(mockEncoder.encode(any())).thenReturn("dummy".getBytes());
        when(mockEncoder.headerBytes()).thenReturn(null);
        when(mockEncoder.footerBytes()).thenReturn(null);
        appender.setEncoder(mockEncoder);
        appender.setImmediateFlush(true);
        appender.setAppend(false);

        // mock rolling policy – we only care that rollover() is invoked
        RollingPolicy mockRollingPolicy = Mockito.mock(RollingPolicy.class);
        // start() is called by appender.start(); make it a no‑op
        doNothing().when(mockRollingPolicy).start();
        appender.setRollingPolicy(mockRollingPolicy);

        // mock triggering policy – force a rollover
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> mockTriggeringPolicy = (TriggeringPolicy<Object>) Mockito.mock(TriggeringPolicy.class);
        // TriggeringPolicy.isTriggeringEvent(File, E) – we return true for any args
        when(mockTriggeringPolicy.isTriggeringEvent(any(File.class), any())).thenReturn(true);
        // start() is also called by appender.start()
        doNothing().when(mockTriggeringPolicy).start();
        appender.setTriggeringPolicy(mockTriggeringPolicy);

        // initialise the appender (calls start on policies, opens the file, etc.)
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        // ----- act -----------------------------------------------------------
        Object dummyEvent = new Object(); // the actual content is irrelevant
        appender.subAppend(dummyEvent);

        // ----- assert ---------------------------------------------------------
        // verify that the triggering policy was consulted
        verify(mockTriggeringPolicy, times(1)).isTriggeringEvent(any(File.class), eq(dummyEvent));
        // verify that a rollover was requested
        verify(mockRollingPolicy, times(1)).rollover();
        // verify that the encoder was used to turn the event into bytes
        verify(mockEncoder, times(1)).encode(dummyEvent);
        // finally, ensure something was written to the file
        assertTrue("Log file should contain data", tempFile.length() > 0);
    }
}
