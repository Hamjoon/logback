package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.NonClosableInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.InputStream;

public class NonClosableInputStream_close_1_SBTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock InputStream that returns a known byte on read()
        InputStream delegate = Mockito.mock(InputStream.class);
        Mockito.when(delegate.read()).thenReturn(42); // arbitrary byte value

        NonClosableInputStream nonClosable = new NonClosableInputStream(delegate);

        // Act: invoke close on the wrapper
        nonClosable.close();

        // Assert: the underlying stream's close() must NOT have been called
        Mockito.verify(delegate, Mockito.never()).close();

        // Additionally, ensure the stream is still functional after the close call
        int readByte = nonClosable.read();
        assertEquals("Read byte should be the stubbed value", 42, readByte);
    }
}
