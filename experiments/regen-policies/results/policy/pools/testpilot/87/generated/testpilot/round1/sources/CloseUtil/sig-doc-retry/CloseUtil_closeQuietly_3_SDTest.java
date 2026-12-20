package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import java.io.IOException;
import java.net.ServerSocket;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CloseUtil#closeQuietly(ServerSocket)}.
 */
public class CloseUtil_closeQuietly_3_SDTest {

    @Test
    public void testCloseQuietly() throws Exception {
        // Arrange: a mock ServerSocket whose close() throws an IOException
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);
        IOException expected = new IOException("simulated failure");
        Mockito.doThrow(expected).when(mockSocket).close();

        // Act: invoke the method under test – it must NOT propagate the exception
        try {
            CloseUtil.closeQuietly(mockSocket);
        } catch (Throwable t) {
            fail("closeQuietly should suppress IOException, but threw: " + t);
        }

        // Assert: verify that close() was indeed called exactly once
        Mockito.verify(mockSocket, Mockito.times(1)).close();

        // Additionally, verify that calling the method with a null argument is a no‑op
        // (no exception should be thrown and no interaction occurs)
        try {
            CloseUtil.closeQuietly((ServerSocket) null); // cast to disambiguate overload
        } catch (Throwable t) {
            fail("closeQuietly should handle null without throwing, but threw: " + t);
        }
    }
}
