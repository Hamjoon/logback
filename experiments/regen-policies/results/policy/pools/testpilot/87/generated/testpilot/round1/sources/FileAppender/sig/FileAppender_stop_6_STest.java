package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@code stop()} method of {@link FileAppender}.
 */
public class FileAppender_stop_6_STest {

    @Test
    public void testStop() throws Exception {
        // Create a real FileAppender instance (type parameter is irrelevant for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // Mock the ResilientFileOutputStream that the appender would normally manage
        ResilientFileOutputStream mockStream = mock(ResilientFileOutputStream.class);

        // Use reflection to inject the mock stream into the private 'outputStream' field
        Field outputStreamField = FileAppender.class.getDeclaredField("outputStream");
        outputStreamField.setAccessible(true);
        outputStreamField.set(appender, mockStream);

        // Also force the appender into a "started" state so that stop() performs its work
        Field startedField = FileAppender.class.getSuperclass().getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(appender, true);

        // Invoke the method under test
        appender.stop();

        // Verify that the mock stream's close() method was called exactly once
        verify(mockStream, times(1)).close();

        // After stop() the appender should no longer be started
        assertFalse("Appender should be stopped", appender.isStarted());
    }
}
