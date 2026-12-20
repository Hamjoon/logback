package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import java.io.IOException;
import java.net.Socket;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CloseUtil#closeQuietly(Socket)}.
 */
public class CloseUtil_closeQuietly_2_SDTest {

    @Test
    public void testCloseQuietly() throws IOException {
        // ----- Normal case: socket closes without exception -----
        Socket normalSocket = Mockito.mock(Socket.class);
        // invoke the method under test
        CloseUtil.closeQuietly(normalSocket);
        // verify that close() was indeed called once
        Mockito.verify(normalSocket, Mockito.times(1)).close();

        // ----- Exceptional case: socket throws IOException on close -----
        Socket badSocket = Mockito.mock(Socket.class);
        // make close() throw an IOException
        Mockito.doThrow(new IOException("simulated IO failure")).when(badSocket).close();

        // The method should swallow the exception, i.e., not propagate it
        try {
            CloseUtil.closeQuietly(badSocket);
        } catch (Exception e) {
            fail("closeQuietly should suppress IOException, but it propagated: " + e);
        }

        // verify that close() was still called exactly once
        Mockito.verify(badSocket, Mockito.times(1)).close();
    }
}
