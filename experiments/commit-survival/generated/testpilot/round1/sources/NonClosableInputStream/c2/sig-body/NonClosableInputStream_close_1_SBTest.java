package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.NonClosableInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.io.InputStream;

public class NonClosableInputStream_close_1_SBTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock InputStream that returns a known byte and tracks close()
        InputStream delegate = Mockito.mock(InputStream.class);
        Mockito.when(delegate.read()).thenReturn(42); // arbitrary byte value

        NonClosableInputStream nonClosable = new NonClosableInputStream(delegate);

        // Act: invoke close on the wrapper
        nonClosable.close();

        // Assert: the underlying stream's close() must NOT have been called
        Mockito.verify(delegate, Mockito.never()).close();

        // Additionally, the wrapper should still be functional after close()
        int readByte = nonClosable.read();
        assertEquals("Wrapper should still read after close()", 42, readByte);
        Mockito.verify(delegate, Mockito.times(1)).read();
    }
}
