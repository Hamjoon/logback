package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverStreamClient;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.Socket;

import static org.junit.Assert.*;

public class RemoteReceiverStreamClient_close_3_SDTest {

    @Test
    public void testClose() throws Exception {
        // -----------------------------------------------------------------
        // Prepare mocks for the resources that RemoteReceiverStreamClient will
        // close.  The class does not have a no‑arg constructor, so we use the
        // (String, Socket) constructor that exists in the production code.
        // -----------------------------------------------------------------
        Socket mockSocket = Mockito.mock(Socket.class);
        InputStream mockIn = Mockito.mock(InputStream.class);
        OutputStream mockOut = Mockito.mock(OutputStream.class);

        // The first argument (a name/identifier) is not used by the test, so a
        // simple constant is sufficient.
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("test-client", mockSocket);

        // Inject the remaining mocks via reflection (the constructor already set
        // the socket field, but we replace it with the same mock to keep the
        // reflection logic uniform).
        setPrivateField(client, "socket", mockSocket);
        setPrivateField(client, "inputStream", mockIn);
        setPrivateField(client, "outputStream", mockOut);

        // -----------------------------------------------------------------
        // Execute the method under test.
        // -----------------------------------------------------------------
        client.close();

        // -----------------------------------------------------------------
        // Verify that each resource was closed exactly once.
        // -----------------------------------------------------------------
        Mockito.verify(mockSocket, Mockito.times(1)).close();
        Mockito.verify(mockIn, Mockito.times(1)).close();
        Mockito.verify(mockOut, Mockito.times(1)).close();

        // -----------------------------------------------------------------
        // Verify that the internal 'closed' flag is set to true.
        // -----------------------------------------------------------------
        Boolean closedFlag = (Boolean) getPrivateField(client, "closed");
        assertTrue("Client should be marked as closed", closedFlag);
    }

    // -------------------------------------------------------------------------
    // Helper methods for reflective field access
    // -------------------------------------------------------------------------

    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = findField(target.getClass(), fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = findField(target.getClass(), fieldName);
        field.setAccessible(true);
        return field.get(target);
    }

    private static Field findField(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy of " + clazz);
    }
}
