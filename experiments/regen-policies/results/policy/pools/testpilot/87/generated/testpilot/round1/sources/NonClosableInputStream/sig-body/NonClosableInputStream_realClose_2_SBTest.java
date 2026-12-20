package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.NonClosableInputStream;
import org.junit.Test;
import java.io.InputStream;
import java.io.IOException;
import static org.mockito.Mockito.*;

public class NonClosableInputStream_realClose_2_SBTest {

    @Test
    public void testRealClose() throws IOException {
        // Arrange: create a mock InputStream and wrap it
        InputStream mockDelegate = mock(InputStream.class);
        NonClosableInputStream nci = new NonClosableInputStream(mockDelegate);

        // Act & Assert 1: calling close() on the wrapper must NOT close the delegate
        nci.close();
        verify(mockDelegate, never()).close();

        // Act & Assert 2: calling realClose() must close the delegate exactly once
        nci.realClose();
        verify(mockDelegate, times(1)).close();
    }
}
