package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.NonClosableInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.io.InputStream;

public class NonClosableInputStream_close_1_SBDTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock InputStream that returns a known byte on read()
        InputStream mockInput = Mockito.mock(InputStream.class);
        Mockito.when(mockInput.read()).thenReturn(42);

        // Wrap the mock with NonClosableInputStream
        NonClosableInputStream nonClosable = new NonClosableInputStream(mockInput);

        // Act: read a byte to ensure the stream is functional before close
        int firstRead = nonClosable.read();
        assertEquals("Underlying stream should return the stubbed byte", 42, firstRead);

        // Call close on the wrapper
        nonClosable.close();

        // Assert: verify that the underlying stream's close() was never invoked
        Mockito.verify(mockInput, Mockito.never()).close();

        // Additionally, ensure the stream is still usable after the close call
        // Stub a second read value
        Mockito.when(mockInput.read()).thenReturn(84);
        int secondRead = nonClosable.read();
        assertEquals("Stream should remain usable after close()", 84, secondRead);
    }
}
