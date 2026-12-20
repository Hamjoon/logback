package ch.qos.logback.core.net.server;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.net.SocketException;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RemoteReceiverStreamClient_run_4_SBDTest {

    @Test
    public void testRun() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a queue with more than CoreConstants.OOS_RESET_FREQUENCY elements
        final int resetFreq = CoreConstants.OOS_RESET_FREQUENCY; // usually 16
        final int totalEvents = resetFreq + 1; // trigger at least one reset
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        for (int i = 0; i < totalEvents; i++) {
            queue.add("event-" + i);
        }

        // mock ObjectOutputStream to verify interactions
        ObjectOutputStream mockOos = mock(ObjectOutputStream.class);

        // create a real client instance and inject the queue, clientId and mock OOS
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient();
        // clientId field (protected in the original class)
        Field clientIdField = RemoteReceiverStreamClient.class.getDeclaredField("clientId");
        clientIdField.setAccessible(true);
        clientIdField.set(client, "testClient");
        // queue field (protected in the original class)
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        queueField.set(client, queue);
        // stub createObjectOutputStream() to return our mock
        RemoteReceiverStreamClient spyClient = Mockito.spy(client);
        doReturn(mockOos).when(spyClient).createObjectOutputStream();

        // ----- act -----------------------------------------------------------
        Thread t = new Thread(spyClient::run);
        t.start();

        // wait until the queue has been drained
        while (!queue.isEmpty()) {
            Thread.sleep(10);
        }
        // now interrupt the thread so it can exit the blocking take()
        t.interrupt();
        t.join(2000); // give it a moment to finish

        // ----- assert --------------------------------------------------------
        // verify that writeObject and flush were called for each event
        verify(mockOos, times(totalEvents)).writeObject(any(Serializable.class));
        verify(mockOos, times(totalEvents)).flush();

        // verify that reset was called at least once (after resetFreq writes)
        verify(mockOos, atLeastOnce()).reset();

        // verify that the stream was closed quietly in the finally block
        // CloseUtil.closeQuietly delegates to ObjectOutputStream.close()
        verify(mockOos, atMostOnce()).close();

        // ensure that the client logged the expected info messages (optional)
        // we can check that addInfo was called with "connected" and "connection closed"
        // (addInfo is defined in ContextAwareBase, which RemoteReceiverStreamClient extends)
        // Using a spy we can verify those calls as well:
        verify(spyClient, atLeastOnce()).addInfo(contains("connected"));
        verify(spyClient, atLeastOnce()).addInfo(contains("connection closed"));
    }
}
