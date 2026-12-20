package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.NonClosableInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.io.InputStream;
import java.io.IOException;

// ch.qos.logback.core.encoder.NonClosableInputStream
// public void realClose() throws IOException
public class NonClosableInputStream_realClose_2_STest {

    @Test
    public void testRealClose() throws IOException {
        // Arrange: create a mock InputStream to observe close interactions
        InputStream underlying = Mockito.mock(InputStream.class);
        NonClosableInputStream wrapper = new NonClosableInputStream(underlying);

        // Act: invoke the wrapper's close (which should be a no‑op)
        wrapper.close();

        // Assert: the underlying stream must not have been closed
        Mockito.verify(underlying, Mockito.never()).close();

        // Act: invoke realClose – this should delegate to the underlying close()
        wrapper.realClose();

        // Assert: underlying close() should have been called exactly once so far
        Mockito.verify(underlying, Mockito.times(1)).close();

        // Act: invoke realClose again to ensure repeat calls behave consistently
        wrapper.realClose();

        // Assert: underlying close() should now have been called twice in total
        Mockito.verify(underlying, Mockito.times(2)).close();
    }
}
