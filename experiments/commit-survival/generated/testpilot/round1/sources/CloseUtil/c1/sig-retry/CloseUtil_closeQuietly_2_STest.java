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
public class CloseUtil_closeQuietly_2_STest {

    @Test
    public void testCloseQuietly() {
        // 1. Verify that a non‑null socket is closed and that any IOException is swallowed.
        Socket mockSocket = Mockito.mock(Socket.class);
        // Configure the mock to throw an IOException when close() is called.
        Mockito.doThrow(new IOException("forced")).when(mockSocket).close();

        // The method should not propagate the IOException.
        CloseUtil.closeQuietly(mockSocket);

        // Ensure close() was indeed invoked exactly once.
        Mockito.verify(mockSocket, Mockito.times(1)).close();

        // 2. Verify that passing a null reference does not cause a NullPointerException.
        // Cast null to Socket to disambiguate the overloaded closeQuietly methods.
        CloseUtil.closeQuietly((Socket) null);
        // No exception means the test passes for the null case.
    }
}
