package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.Socket;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.fail;

/**
 * Tests the {@link RemoteReceiverStreamClient#close()} method.
 */
public class RemoteReceiverStreamClient_close_3_SDTest {

    @Test
    public void testClose() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create mocks for the resources that RemoteReceiverStreamClient
        //           is expected to close.
        // ------------------------------------------------------------
        Socket mockSocket = Mockito.mock(Socket.class);
        InputStream mockIn = Mockito.mock(InputStream.class);
        OutputStream mockOut = Mockito.mock(OutputStream.class);

        // RemoteReceiverStreamClient does not expose a public no‑arg constructor,
        // but it does have a constructor that accepts a Socket and a ContextAwareBase.
        // Use that constructor to obtain an instance.
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient(mockSocket, new ContextAwareBase());

        // The constructor only stores the socket; the streams are created lazily.
        // Force the client to hold our mocked streams via reflection.
        setPrivateField(client, "inputStream", mockIn);
        setPrivateField(client, "outputStream", mockOut);
        // Also force the internal "closed" flag to false (the default is false,
        // but we set it explicitly for clarity).
        setPrivateField(client, "closed", false);

        // ------------------------------------------------------------
        // Act – invoke the method under test.
        // ------------------------------------------------------------
        client.close();

        // ------------------------------------------------------------
        // Assert – verify that each resource was closed exactly once.
        // ------------------------------------------------------------
        Mockito.verify(mockIn, Mockito.times(1)).close();
        Mockito.verify(mockOut, Mockito.times(1)).close();
        Mockito.verify(mockSocket, Mockito.times(1)).close();

        // Additionally, the internal "closed" flag should now be true.
        Boolean closedFlag = (Boolean) getPrivateField(client, "closed");
        assertThat("client should be marked as closed", closedFlag, is(true));
    }

    /**
     * Helper that sets a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            fail("Unable to set private field '" + fieldName + "': " + e);
        }
    }

    /**
     * Helper that reads a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            fail("Unable to get private field '" + fieldName + "': " + e);
            return null; // unreachable
        }
    }
}
