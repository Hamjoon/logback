package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RemoteReceiverStreamClient_run_4_SBDTest {

    @Test
    public void testRun() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a mock ObjectOutputStream that we can verify interactions on
        ObjectOutputStream mockOos = mock(ObjectOutputStream.class);

        // a simple serializable payload
        Serializable payload = "test-event";

        // a real queue that the client will poll from
        LinkedBlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        queue.add(payload); // one event to be processed

        // a concrete client instance – we use a spy so we can stub/verify protected methods
        RemoteReceiverStreamClient client = Mockito.spy(new RemoteReceiverStreamClient());

        // inject the queue and a clientId via reflection (they are package‑private in the real class)
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        queueField.set(client, queue);

        Field clientIdField = RemoteReceiverStreamClient.class.getDeclaredField("clientId");
        clientIdField.setAccessible(true);
        clientIdField.set(client, "testClient-");

        // stub the creation of the ObjectOutputStream so the client uses our mock
        doReturn(mockOos).when(client).createObjectOutputStream();

        // capture the messages passed to addInfo / addError (they are defined in ContextAwareBase)
        List<String> infoMessages = new ArrayList<>();
        List<String> errorMessages = new ArrayList<>();

        doAnswer(invocation -> {
            infoMessages.add((String) invocation.getArgument(0));
            return null;
        }).when(client).addInfo(anyString());

        doAnswer(invocation -> {
            errorMessages.add((String) invocation.getArgument(0));
            return null;
        }).when(client).addError(anyString(), any(Throwable.class));

        // ----- act -----------------------------------------------------------
        Thread t = new Thread(() -> client.run());
        t.start();

        // give the client a little time to process the single event
        Thread.sleep(200);

        // interrupt the thread to break the while‑loop
        t.interrupt();
        t.join(1000); // wait for clean termination

        // ----- assert --------------------------------------------------------
        // the payload must have been written and flushed
        verify(mockOos, times(1)).writeObject(payload);
        verify(mockOos, times(1)).flush();

        // because the reset‑frequency constant is large, reset() must not be called
        verify(mockOos, never()).reset();

        // the stream must be closed in the finally block (CloseUtil delegates to close())
        verify(mockOos, times(1)).close();

        // the client’s own close() method must have been invoked
        verify(client, times(1)).close();

        // at least two info messages: one for connection, one for closure
        assertTrue("expected at least two info messages", infoMessages.size() >= 2);
        assertTrue(infoMessages.get(0).contains("connected"));
        assertTrue(infoMessages.get(infoMessages.size() - 1).contains("connection closed"));

        // no error messages should have been recorded for this happy path
        assertTrue("no errors expected", errorMessages.isEmpty());
    }
}
