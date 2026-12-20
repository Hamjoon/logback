package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.NonClosableInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.io.InputStream;
import java.io.IOException;

public class NonClosableInputStream_close_1_STest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a mock InputStream that returns a known byte and does not close
        InputStream mockInput = Mockito.mock(InputStream.class);
        Mockito.when(mockInput.read()).thenReturn(0x5A); // return 'Z' (90) on first read

        NonClosableInputStream nonClosable = new NonClosableInputStream(mockInput);

        // Act: invoke close on the wrapper
        nonClosable.close();

        // Assert: the underlying stream's close() must never have been called
        Mockito.verify(mockInput, Mockito.never()).close();

        // Also verify that the stream is still usable after the wrapper's close()
        int readByte = nonClosable.read();
        assertEquals("Stream should still be readable after wrapper close()", 0x5A, readByte);
    }
}
