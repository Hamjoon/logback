package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class RemoteReceiverStreamClient_run_4_SBDTest {

    @Test
    public void testRun() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a mock OutputStream that the client will write to (via ObjectOutputStream)
        OutputStream mockOut = mock(OutputStream.class);

        // a mock Socket that returns the mock OutputStream
        Socket mockSocket = mock(Socket.class);
        when(mockSocket.getOutputStream()).thenReturn(mockOut);

        // a simple serializable payload
        Serializable payload = "test-event";

        // a real queue that the client will poll from
        LinkedBlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        queue.add(payload); // one event to be processed

        // create a concrete client instance using the (String,Socket) constructor
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("testClient-", mockSocket);

        // inject the queue via reflection (it is package‑private in the real class)
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        queueField.set(client, queue);

        // capture the messages passed to addInfo / addError (they are defined in ContextAwareBase)
        List<String> infoMessages = new ArrayList<>();
        List<String> errorMessages = new ArrayList<>();

        RemoteReceiverStreamClient spyClient = Mockito.spy(client);

        doAnswer(invocation -> {
            infoMessages.add((String) invocation.getArgument(0));
            return null;
        }).when(spyClient).addInfo(anyString());

        doAnswer(invocation -> {
            errorMessages.add((String) invocation.getArgument(0));
            return null;
        }).when(spyClient).addError(anyString(), any(Throwable.class));

        // ----- act -----------------------------------------------------------
        Thread t = new Thread(spyClient::run);
        t.start();

        // give the client a little time to process the single event
        Thread.sleep(200);

        // interrupt the thread to break the while‑loop
        t.interrupt();
        t.join(1000); // wait for clean termination

        // ----- assert --------------------------------------------------------
        // the payload must have been written to the underlying OutputStream
        verify(mockOut, atLeastOnce()).write(any(byte[].class), anyInt(), anyInt());

        // the stream must be flushed (ObjectOutputStream.flush() eventually calls OutputStream.flush())
        verify(mockOut, atLeastOnce()).flush();

        // the socket (and thus the underlying stream) must be closed in the finally block
        verify(mockSocket, times(1)).close();

        // the client’s own close() method must have been invoked
        verify(spyClient, times(1)).close();

        // at least two info messages: one for connection, one for closure
        assertTrue("expected at least two info messages", infoMessages.size() >= 2);
        assertTrue(infoMessages.get(0).toLowerCase().contains("connected"));
        assertTrue(infoMessages.get(infoMessages.size() - 1).toLowerCase().contains("connection closed"));

        // no error messages should have been recorded for this happy path
        assertTrue("no errors expected", errorMessages.isEmpty());
    }
}
