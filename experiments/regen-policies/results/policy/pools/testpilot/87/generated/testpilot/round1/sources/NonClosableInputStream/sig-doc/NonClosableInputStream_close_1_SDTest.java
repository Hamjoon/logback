package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.NonClosableInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.io.InputStream;
import java.io.IOException;

public class NonClosableInputStream_close_1_SDTest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a mock InputStream that returns a known byte on read()
        InputStream mockInput = Mockito.mock(InputStream.class);
        Mockito.when(mockInput.read()).thenReturn(42); // ASCII '*'

        // Wrap the mock with NonClosableInputStream
        NonClosableInputStream nonClosable = new NonClosableInputStream(mockInput);

        // Act: read a byte to ensure the wrapper forwards calls correctly
        int firstRead = nonClosable.read();

        // Assert: the read value is the one supplied by the mock
        assertEquals(42, firstRead);

        // Act: invoke close on the NonClosableInputStream
        nonClosable.close();

        // Assert: the underlying mock's close() method was never called
        Mockito.verify(mockInput, Mockito.never()).close();

        // Additional check: after "close", the stream should still be usable
        // (i.e., read should still be delegated to the underlying mock)
        int secondRead = nonClosable.read();
        assertEquals(42, secondRead);
        // Verify that read() was called twice on the underlying stream
        Mockito.verify(mockInput, Mockito.times(2)).read();
    }
}
