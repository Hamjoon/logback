package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.Socket;

public class CloseUtil_closeQuietly_2_STest {

    @Test
    public void testCloseQuietly() throws Exception {
        // Mock a Socket that throws IOException on close()
        Socket mockSocket = Mockito.mock(Socket.class);
        Mockito.doThrow(new IOException("simulated close failure"))
               .when(mockSocket).close();

        // The method should swallow the exception and not re‑throw it
        try {
            CloseUtil.closeQuietly(mockSocket);
        } catch (Exception e) {
            fail("closeQuietly should not propagate exceptions, but got: " + e);
        }

        // Verify that close() was indeed invoked once
        Mockito.verify(mockSocket, Mockito.times(1)).close();

        // Also verify that passing a null reference does not cause any exception.
        // Cast null to Socket to disambiguate the overloaded method.
        try {
            CloseUtil.closeQuietly((Socket) null);
        } catch (Exception e) {
            fail("closeQuietly should handle null without throwing, but got: " + e);
        }
    }
}
