package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.*;

public class OutputStreamAppender_setEncoder_14_STest {

    @Test
    public void testSetEncoder() {
        // Create a concrete OutputStreamAppender by providing an OutputStream implementation
        OutputStreamAppender<Object> appender = new OutputStreamAppender<Object>() {
            @Override
            protected OutputStream getOutputStream() {
                return new ByteArrayOutputStream();
            }
        };

        // --------------------------------------------------------------------
        // 1) When the appender is NOT started, setEncoder should only store the
        //    encoder and must NOT start it.
        // --------------------------------------------------------------------
        Encoder<Object> encoderBeforeStart = mock(Encoder.class);
        appender.setEncoder(encoderBeforeStart);

        // the encoder is stored
        assertSame(encoderBeforeStart, appender.getEncoder());

        // but it has not been started yet
        verify(encoderBeforeStart, never()).start();

        // --------------------------------------------------------------------
        // 2) When the appender IS started, setEncoder must start the supplied
        //    encoder immediately.
        // --------------------------------------------------------------------
        // start the appender (this will also start any encoder that is already set)
        appender.start();

        // reset interactions on the first mock to isolate the next verification
        reset(encoderBeforeStart);

        // create a fresh mock for the second part of the test
        Encoder<Object> encoderAfterStart = mock(Encoder.class);
        appender.setEncoder(encoderAfterStart);

        // the new encoder is stored
        assertSame(encoderAfterStart, appender.getEncoder());

        // and it must have been started exactly once
        verify(encoderAfterStart, times(1)).start();

        // the previously set encoder must not have been started again
        verify(encoderBeforeStart, never()).start();

        // clean up
        appender.stop();
    }
}
