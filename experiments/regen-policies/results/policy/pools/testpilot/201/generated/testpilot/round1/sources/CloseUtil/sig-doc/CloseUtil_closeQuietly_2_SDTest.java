package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.Socket;

/**
 * Tests for {@link CloseUtil#closeQuietly(Socket)}.
 */
public class CloseUtil_closeQuietly_2_SDTest {

    @Test
    public void testCloseQuietly() throws Exception {
        // 1. Normal case – socket closes without exception
        Socket normalSocket = Mockito.mock(Socket.class);
        // invoke the method under test
        CloseUtil.closeQuietly(normalSocket);
        // verify that close() was called exactly once
        Mockito.verify(normalSocket, Mockito.times(1)).close();

        // 2. Exceptional case – socket throws IOException on close
        Socket exceptionSocket = Mockito.mock(Socket.class);
        Mockito.doThrow(new IOException("simulated IO failure"))
               .when(exceptionSocket).close();

        // The method should swallow the IOException and not re‑throw it
        try {
            CloseUtil.closeQuietly(exceptionSocket);
        } catch (Exception e) {
            fail("closeQuietly should not propagate IOException, but threw: " + e);
        }

        // verify that close() was still called exactly once
        Mockito.verify(exceptionSocket, Mockito.times(1)).close();

        // Additional sanity check using Hamcrest (optional)
        assertThat("Method completed without propagating exception", true, is(true));
    }
}
