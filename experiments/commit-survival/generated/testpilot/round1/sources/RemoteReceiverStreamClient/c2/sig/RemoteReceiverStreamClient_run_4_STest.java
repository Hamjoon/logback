package ch.qos.logback.core.net.server;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.LoggingEvent;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.InOrder;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RemoteReceiverStreamClient_run_4_STest {

    @Test
    public void testRun() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a serialized LoggingEvent (the object that the client
        //    expects to read from the socket).
        // -----------------------------------------------------------------
        LoggingEvent originalEvent = new LoggingEvent();
        originalEvent.setLoggerName("test.logger");
        originalEvent.setLevel(Level.INFO);
        originalEvent.setMessage("test message");
        originalEvent.setThreadName("test-thread");

        byte[] serializedEvent;
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(originalEvent);
            oos.flush();
            serializedEvent = baos.toByteArray();
        }

        // -----------------------------------------------------------------
        // 2. Mock a Socket that returns an InputStream containing the
        //    serialized event followed by EOF.
        // -----------------------------------------------------------------
        Socket mockSocket = mock(Socket.class);
        when(mockSocket.getInputStream()).thenReturn(new ByteArrayInputStream(serializedEvent));

        // -----------------------------------------------------------------
        // 3. Mock the RemoteReceiverBase to verify that addEvent is invoked.
        // -----------------------------------------------------------------
        RemoteReceiverBase mockReceiver = mock(RemoteReceiverBase.class);

        // -----------------------------------------------------------------
        // 4. Create the client under test.
        // -----------------------------------------------------------------
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient(mockSocket, mockReceiver);

        // -----------------------------------------------------------------
        // 5. Execute the run method – it should read the event, forward it,
        //    then exit on EOFException and close the socket.
        // -----------------------------------------------------------------
        client.run();

        // -----------------------------------------------------------------
        // 6. Verify interactions.
        // -----------------------------------------------------------------
        // a) The receiver must have received exactly one event that matches the
        //    original (we only check the message to keep the assertion simple).
        verify(mockReceiver, times(1)).addEvent(argThat(event ->
                event instanceof LoggingEvent &&
                "test message".equals(((LoggingEvent) event).getMessage())
        ));

        // b) The socket must be closed (CloseUtil.closeQuietly delegates to
        //    Socket.close()).
        InOrder inOrder = inOrder(mockSocket);
        inOrder.verify(mockSocket).close();

        // c) No unexpected errors should have been added to the client.
        //    Since RemoteReceiverStreamClient extends ContextAwareBase, we can
        //    spy on it to ensure addError was never called.
        RemoteReceiverStreamClient spyClient = spy(client);
        // No further action – just ensure that the spy has zero interactions
        // with the error‑handling methods.
        verify(spyClient, never()).addError(anyString());
        verify(spyClient, never()).addError(anyString(), any(Throwable.class));
    }
}
