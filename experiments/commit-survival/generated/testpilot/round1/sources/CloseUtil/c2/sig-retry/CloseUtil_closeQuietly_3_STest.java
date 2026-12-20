package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.net.ServerSocket;

/**
 * Tests for {@link CloseUtil#closeQuietly(ServerSocket)}.
 */
public class CloseUtil_closeQuietly_3_STest {

    @Test
    public void testCloseQuietly() throws IOException {
        // 1. Passing a null ServerSocket must not throw any exception.
        // Cast null to ServerSocket to avoid ambiguity with the Socket overload.
        CloseUtil.closeQuietly((ServerSocket) null);

        // 2. A ServerSocket whose close() throws an IOException must be
        //    swallowed by closeQuietly (i.e., no exception propagates).
        final boolean[] closeInvoked = {false};

        ServerSocket faultySocket = new ServerSocket() {
            @Override
            public void close() throws IOException {
                closeInvoked[0] = true;
                throw new IOException("forced for test");
            }
        };

        try {
            CloseUtil.closeQuietly(faultySocket);
        } catch (Exception e) {
            fail("closeQuietly should swallow IOException, but threw: " + e);
        }

        // Verify that close() was indeed called.
        assertTrue("ServerSocket.close() should have been invoked", closeInvoked[0]);
    }
}
