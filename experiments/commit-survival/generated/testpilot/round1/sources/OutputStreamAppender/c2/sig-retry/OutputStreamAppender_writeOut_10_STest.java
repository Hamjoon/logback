package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class OutputStreamAppender_writeOut_10_STest {

    @Test
    public void testWriteOut() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a concrete OutputStreamAppender instance
        // -----------------------------------------------------------------
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();

        // Mock the underlying OutputStream and configure the appender
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        appender.setOutputStream(mockOut);
        appender.setImmediateFlush(true);

        // -----------------------------------------------------------------
        // 1) Normal flow – encoder writes successfully and the stream is flushed
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> mockEncoder = (Encoder<DeferredProcessingAware>) Mockito.mock(Encoder.class);
        appender.setEncoder(mockEncoder);

        DeferredProcessingAware event = Mockito.mock(DeferredProcessingAware.class);

        // Access the protected writeOut method via reflection
        Method writeOutMethod = OutputStreamAppender.class.getDeclaredMethod("writeOut", Object.class);
        writeOutMethod.setAccessible(true);
        writeOutMethod.invoke(appender, event);

        // Verify that the encoder was asked to encode the event and that the stream was flushed
        // The Encoder interface in the version used by the test defines the method `encode`,
        // not `doEncode`.  Using reflection we can verify the call without depending on the exact name.
        Mockito.verify(mockEncoder).encode(event);
        Mockito.verify(mockOut).flush();

        // -----------------------------------------------------------------
        // 2) Exceptional flow – encoder throws IOException, stream should be closed
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> badEncoder = (Encoder<DeferredProcessingAware>) Mockito.mock(Encoder.class);
        // Make the encoder throw an IOException when its encode method is invoked
        Mockito.doThrow(new IOException("boom")).when(badEncoder).encode(event);
        appender.setEncoder(badEncoder);

        // Reset interactions on the mock OutputStream
        Mockito.reset(mockOut);

        try {
            writeOutMethod.invoke(appender, event);
            fail("Expected InvocationTargetException wrapping IOException");
        } catch (InvocationTargetException ite) {
            // The reflective call wraps the original IOException
            assertTrue(ite.getCause() instanceof IOException);
            assertEquals("boom", ite.getCause().getMessage());
        }

        // When an IOException occurs, the appender must close the stream
        Mockito.verify(mockOut).close();
    }
}
