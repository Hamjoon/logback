package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.NonClosableInputStream;
import org.junit.Test;
import java.io.InputStream;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NonClosableInputStream_realClose_2_SBTest {

    @Test
    public void testRealClose() throws Exception {
        // Arrange: create a mock InputStream and wrap it
        InputStream mockInput = Mockito.mock(InputStream.class);
        NonClosableInputStream nonClosable = new NonClosableInputStream(mockInput);

        // Act & Assert: calling close() on NonClosableInputStream should NOT close the underlying stream
        nonClosable.close();
        Mockito.verify(mockInput, Mockito.never()).close();

        // Act: call realClose(), which should delegate to the underlying stream's close()
        nonClosable.realClose();

        // Assert: the underlying stream's close() must have been invoked exactly once
        Mockito.verify(mockInput, Mockito.times(1)).close();
    }
}
