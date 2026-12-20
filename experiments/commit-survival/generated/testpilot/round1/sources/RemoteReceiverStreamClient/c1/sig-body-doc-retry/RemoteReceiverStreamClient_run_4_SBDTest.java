package ch.qos.logback.core.net.server;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RemoteReceiverStreamClient_run_4_SBDTest {

    @Test
    public void testRun() throws Exception {
        // ---------- arrange ----------
        // a mock ObjectOutputStream that records interactions
        ObjectOutputStream mockOos = mock(ObjectOutputStream.class);

        // a dummy OutputStream – it will never be used because we override
        // createObjectOutputStream() to return the mock above
        OutputStream dummyOut = new ByteArrayOutputStream();

        // a client that returns the mock OOS and suppresses the real close()
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("client-1", dummyOut) {
            @Override
            protected ObjectOutputStream createObjectOutputStream() throws IOException {
                return mockOos;
            }

            // make the method public to correctly override the one declared in Client
            @Override
            public void close() {
                // no‑op – we only want to verify that the OOS is closed by the run() method
            }
        };

        // prepare a queue with enough events to trigger at least one reset
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        int events = CoreConstants.OOS_RESET_FREQUENCY + 2; // exceed the reset threshold
        for (int i = 0; i < events; i++) {
            queue.add("msg-" + i);
        }

        // inject the queue into the client via reflection
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        queueField.set(client, queue);

        // spy on the client to capture addInfo / addError calls
        RemoteReceiverStreamClient spyClient = Mockito.spy(client);

        // ---------- act ----------
        Thread t = new Thread(spyClient::run);
        t.start();

        // give the client a little time to process the queue
        TimeUnit.MILLISECONDS.sleep(200);

        // interrupt the thread to make the run‑loop exit
        t.interrupt();
        t.join(1000); // wait for termination

        // ---------- assert ----------
        // verify that each queued object was written and flushed
        for (int i = 0; i < events; i++) {
            verify(mockOos).writeObject("msg-" + i);
            verify(mockOos).flush();
        }

        // verify that reset was called at least once (after OOS_RESET_FREQUENCY objects)
        verify(mockOos, atLeastOnce()).reset();

        // verify that the OOS was closed in the finally block
        verify(mockOos).close();

        // verify the lifecycle info messages
        InOrder inOrder = inOrder(spyClient);
        inOrder.verify(spyClient).addInfo("client-1connected");
        inOrder.verify(spyClient).addInfo("client-1connection closed");
        // no error should have been logged
        verify(spyClient, never()).addError(anyString(), any(Throwable.class));
        verify(spyClient, never()).addError(anyString());
    }
}
