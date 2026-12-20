package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.NonClosableInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.InputStream;

/**
 * Tests that {@link NonClosableInputStream#close()} does not close the wrapped
 * {@link InputStream} and that the stream remains usable after the call.
 */
public class NonClosableInputStream_close_1_SDTest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a mock InputStream that returns a known byte value.
        InputStream delegate = Mockito.mock(InputStream.class);
        Mockito.when(delegate.read()).thenReturn(0x5A); // arbitrary byte value

        NonClosableInputStream nonClosable = new NonClosableInputStream(delegate);

        // Act: invoke close on the wrapper.
        nonClosable.close();

        // Assert: the underlying stream's close() must never have been called.
        Mockito.verify(delegate, Mockito.never()).close();

        // Additionally, the stream should still be readable after the close call.
        int readByte = nonClosable.read();
        assertEquals("Stream should still return data after close()", 0x5A, readByte);
    }
}
