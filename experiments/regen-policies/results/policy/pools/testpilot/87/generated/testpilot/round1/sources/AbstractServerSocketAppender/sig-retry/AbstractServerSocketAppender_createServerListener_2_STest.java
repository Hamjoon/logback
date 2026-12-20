package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.ServerSocket;
import java.net.Socket;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_createServerListener_2_STest {

    @Test
    public void testCreateServerListener() throws Exception {
        // ----- arrange -------------------------------------------------------
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        Socket mockClientSocket = Mockito.mock(Socket.class);
        // RemoteReceiverBase extends Thread and therefore has a start() method
        RemoteReceiverBase mockClient = Mockito.mock(RemoteReceiverBase.class);

        // concrete appender that returns the mocked client from buildReceiver(...)
        TestAppender appender = new TestAppender(mockClient);

        // ----- act -----------------------------------------------------------
        Object listener = appender.exposeCreateServerListener(mockServerSocket);

        // ----- assert --------------------------------------------------------
        assertNotNull("createServerListener must not return null", listener);

        // verify that the listener keeps a reference to the supplied ServerSocket
        Field socketField = listener.getClass().getDeclaredField("socket");
        socketField.setAccessible(true);
        Object socketFieldValue = socketField.get(listener);
        assertSame("Listener should hold the supplied ServerSocket", mockServerSocket, socketFieldValue);

        // invoke the protected onAccept(Socket) method to simulate an incoming connection
        Method onAccept = listener.getClass().getDeclaredMethod("onAccept", Socket.class);
        onAccept.setAccessible(true);
        onAccept.invoke(listener, mockClientSocket);

        // the client returned by buildReceiver should have been started
        Mockito.verify(mockClient).start();
    }

    /**
     * Minimal concrete subclass of {@link AbstractServerSocketAppender} that
     * supplies a deterministic {@code buildReceiver} implementation.
     */
    static class TestAppender extends AbstractServerSocketAppender<Object> {

        private final RemoteReceiverBase clientToReturn;

        TestAppender(RemoteReceiverBase clientToReturn) {
            this.clientToReturn = clientToReturn;
        }

        @Override
        protected RemoteReceiverBase buildReceiver(Socket socket) {
            // ignore the socket – always return the pre‑configured mock
            return clientToReturn;
        }

        /**
         * Exposes the protected {@code createServerListener} method for testing.
         */
        public Object exposeCreateServerListener(ServerSocket socket) {
            return super.createServerListener(socket);
        }

        // -----------------------------------------------------------------
        // Abstract methods required by the superclass – not used in this test
        // -----------------------------------------------------------------
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public PreSerializationTransformer<Object> getPST() {
            // not needed for this test
            return null;
        }
    }
}
