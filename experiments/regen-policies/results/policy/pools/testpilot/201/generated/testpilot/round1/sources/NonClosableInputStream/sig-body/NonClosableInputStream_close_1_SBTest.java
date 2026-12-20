package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.NonClosableInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class NonClosableInputStream_close_1_SBTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock InputStream that returns a known byte on read()
        java.io.InputStream delegate = Mockito.mock(java.io.InputStream.class);
        Mockito.when(delegate.read()).thenReturn(42); // arbitrary byte value

        // Wrap the mock with NonClosableInputStream
        NonClosableInputStream nonClosable = new NonClosableInputStream(delegate);

        // Act: invoke close() on the wrapper
        nonClosable.close();

        // Assert: the underlying stream's close() must NOT have been called
        Mockito.verify(delegate, Mockito.never()).close();

        // Additionally, the stream should still be usable after the wrapper's close()
        int readResult = nonClosable.read();
        assertEquals("Read should return the stubbed value after close()", 42, readResult);
        Mockito.verify(delegate, Mockito.times(1)).read();
    }
}
