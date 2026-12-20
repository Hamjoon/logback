package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.NonClosableInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.InputStream;
import java.io.IOException;

public class NonClosableInputStream_close_1_STest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a mock InputStream that returns a known byte value
        InputStream mockInput = Mockito.mock(InputStream.class);
        Mockito.when(mockInput.read()).thenReturn(0x5A); // 'Z' = 90 decimal

        // Wrap the mock with NonClosableInputStream
        NonClosableInputStream nonClosable = new NonClosableInputStream(mockInput);

        // Act & Assert: reading before close works as expected
        int firstRead = nonClosable.read();
        assertEquals(0x5A, firstRead);

        // Call close on the wrapper
        nonClosable.close();

        // Verify that the underlying stream's close() was never invoked
        Mockito.verify(mockInput, Mockito.never()).close();

        // Reading after close should still delegate to the underlying stream
        int secondRead = nonClosable.read();
        assertEquals(0x5A, secondRead);
    }
}
