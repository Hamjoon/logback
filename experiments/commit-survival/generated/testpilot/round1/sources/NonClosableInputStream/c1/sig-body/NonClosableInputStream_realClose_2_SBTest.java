package ch.qos.logback.core.encoder;

import java.io.InputStream;
import java.io.IOException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NonClosableInputStream_realClose_2_SBTest {

    @Test
    public void testRealClose() throws IOException {
        // Arrange: create a mock InputStream and wrap it
        InputStream mockStream = Mockito.mock(InputStream.class);
        NonClosableInputStream nci = new NonClosableInputStream(mockStream);

        // Act & Assert: calling close() should NOT close the underlying stream
        nci.close();
        Mockito.verify(mockStream, Mockito.never()).close();

        // Act: call realClose(), which should close the underlying stream
        nci.realClose();

        // Assert: the underlying stream's close() was invoked exactly once
        Mockito.verify(mockStream, Mockito.times(1)).close();
    }
}
