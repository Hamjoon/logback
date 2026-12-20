package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.ServerSocket;

/**
 * Tests for {@link CloseUtil#closeQuietly(ServerSocket)}.
 */
public class CloseUtil_closeQuietly_3_SDTest {

    @Test
    public void testCloseQuietly() throws Exception {
        // ---- Normal case: close succeeds without exception ----
        ServerSocket normalSocket = Mockito.mock(ServerSocket.class);
        // By default, mock's close() does nothing, but we verify the interaction.
        CloseUtil.closeQuietly(normalSocket);
        Mockito.verify(normalSocket, Mockito.times(1)).close();

        // ---- Exceptional case: close throws IOException ----
        ServerSocket failingSocket = Mockito.mock(ServerSocket.class);
        Mockito.doThrow(new IOException("simulated failure")).when(failingSocket).close();

        // The method should swallow the IOException and not propagate it.
        try {
            CloseUtil.closeQuietly(failingSocket);
        } catch (Exception e) {
            fail("closeQuietly should suppress IOException, but it threw: " + e);
        }

        // Verify that close() was still invoked exactly once.
        Mockito.verify(failingSocket, Mockito.times(1)).close();
    }
}
