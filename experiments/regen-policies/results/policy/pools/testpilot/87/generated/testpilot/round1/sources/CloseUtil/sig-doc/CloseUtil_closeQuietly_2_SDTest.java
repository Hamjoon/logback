package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.Socket;

/**
 * Tests for {@link CloseUtil#closeQuietly(Socket)}.
 */
public class CloseUtil_closeQuietly_2_SDTest {

    @Test
    public void testCloseQuietly() throws Exception {
        // 1. Normal case – socket closes without exception.
        Socket normalSocket = Mockito.mock(Socket.class);
        CloseUtil.closeQuietly(normalSocket);
        Mockito.verify(normalSocket, Mockito.times(1)).close();

        // 2. Exceptional case – socket.close() throws IOException,
        //    which must be suppressed by closeQuietly.
        Socket exceptionSocket = Mockito.mock(Socket.class);
        Mockito.doThrow(new IOException("simulated IO error"))
               .when(exceptionSocket).close();

        // The method should swallow the IOException and not propagate it.
        CloseUtil.closeQuietly(exceptionSocket);
        Mockito.verify(exceptionSocket, Mockito.times(1)).close();
    }
}
