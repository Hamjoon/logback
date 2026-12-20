package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.net.Socket;
import java.io.IOException;

public class CloseUtil_closeQuietly_2_STest {

    @Test
    public void testCloseQuietly() throws Exception {
        // ---- Normal socket: close() succeeds ----
        Socket normalSocket = Mockito.mock(Socket.class);
        // invoke the method under test
        CloseUtil.closeQuietly(normalSocket);
        // verify that close() was called exactly once
        Mockito.verify(normalSocket, Mockito.times(1)).close();

        // ---- Faulty socket: close() throws IOException ----
        Socket faultySocket = Mockito.mock(Socket.class);
        // make close() throw an IOException
        Mockito.doThrow(new IOException("simulated failure")).when(faultySocket).close();

        // invoke the method – it must swallow the exception, not re‑throw
        CloseUtil.closeQuietly(faultySocket);

        // verify that close() was still called exactly once
        Mockito.verify(faultySocket, Mockito.times(1)).close();
    }
}
