package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.NonClosableInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.io.InputStream;
import java.io.IOException;

public class NonClosableInputStream_realClose_2_SBTest {

    @Test
    public void testRealClose() throws IOException {
        // Arrange: create a mock InputStream
        InputStream mockInput = Mockito.mock(InputStream.class);
        NonClosableInputStream nis = new NonClosableInputStream(mockInput);

        // Act & Assert: calling close on NonClosableInputStream should NOT close the underlying stream
        nis.close();
        Mockito.verify(mockInput, Mockito.never()).close();

        // Act: call realClose which should delegate to super.close()
        nis.realClose();

        // Assert: underlying InputStream's close should have been called exactly once
        Mockito.verify(mockInput, Mockito.times(1)).close();
    }
}
