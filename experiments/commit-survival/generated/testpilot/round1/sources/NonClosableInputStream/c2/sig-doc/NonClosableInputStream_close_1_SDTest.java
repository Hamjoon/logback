package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.NonClosableInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.InputStream;

/**
 * Tests that {@link NonClosableInputStream#close()} does not close the wrapped
 * {@link InputStream}.
 */
public class NonClosableInputStream_close_1_SDTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock InputStream and wrap it
        InputStream delegate = Mockito.mock(InputStream.class);
        NonClosableInputStream nonClosable = new NonClosableInputStream(delegate);

        // Act: invoke close on the wrapper
        nonClosable.close();

        // Assert: the underlying stream's close() must never have been called
        Mockito.verify(delegate, Mockito.never()).close();

        // Additional sanity check: other methods should still delegate correctly
        Mockito.when(delegate.read()).thenReturn(42);
        int readResult = nonClosable.read();
        assertEquals(42, readResult);
    }
}
