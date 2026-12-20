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
        // create the client instance
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient();

        // mock the resources that RemoteReceiverStreamClient is supposed to close
        Socket mockSocket = Mockito.mock(Socket.class);
        InputStream mockIn = Mockito.mock(InputStream.class);
        OutputStream mockOut = Mockito.mock(OutputStream.class);

        // inject the mocks into the private fields of the client via reflection
        setPrivateField(client, "socket", mockSocket);
        setPrivateField(client, "inputStream", mockIn);
        setPrivateField(client, "outputStream", mockOut);

        // invoke the method under test
        client.close();

        // verify that each resource was asked to close exactly once
        Mockito.verify(mockSocket, Mockito.times(1)).close();
        Mockito.verify(mockIn, Mockito.times(1)).close();
        Mockito.verify(mockOut, Mockito.times(1)).close();

        // also verify that the internal closed flag is set to true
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
