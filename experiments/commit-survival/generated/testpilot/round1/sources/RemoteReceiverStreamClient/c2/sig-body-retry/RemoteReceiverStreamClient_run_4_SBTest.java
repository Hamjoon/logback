package ch.qos.logback.core.net.server;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RemoteReceiverStreamClient_run_4_SBTest {

    @Test
    public void testRun() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a queue with exactly OOS_RESET_FREQUENCY events.
        // -----------------------------------------------------------------
        final int resetFreq = CoreConstants.OOS_RESET_FREQUENCY; // usually 16
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        List<Serializable> payload = new ArrayList<>();
        for (int i = 0; i < resetFreq; i++) {
            Serializable obj = mock(Serializable.class);
            payload.add(obj);
            queue.add(obj);
        }

        // -----------------------------------------------------------------
        // 2. Create a mock ObjectOutputStream that records interactions.
        // -----------------------------------------------------------------
        ObjectOutputStream mockOos = mock(ObjectOutputStream.class);

        // -----------------------------------------------------------------
        // 3. Build a RemoteReceiverStreamClient instance using a suitable ctor.
        // -----------------------------------------------------------------
        // The class only offers constructors that require a clientId and either
        // a Socket or an OutputStream.  We can pass a mocked Socket – the real
        // socket will never be used because we inject our mock OOS directly.
        Socket mockSocket = mock(Socket.class);
        // stub getOutputStream() just in case the constructor accesses it
        when(mockSocket.getOutputStream()).thenReturn(mock(OutputStream.class));

        RemoteReceiverStreamClient client = Mockito.spy(
                new RemoteReceiverStreamClient("testClient", mockSocket));

        // -----------------------------------------------------------------
        // 4. Inject the prepared queue and the mocked ObjectOutputStream.
        // -----------------------------------------------------------------
        // queue field (protected in the original class)
        Field queueField = RemoteReceiverStreamClient.class.getDeclaredField("queue");
        queueField.setAccessible(true);
        queueField.set(client, queue);

        // oos field (private in the original class)
        Field oosField = RemoteReceiverStreamClient.class.getDeclaredField("oos");
        oosField.setAccessible(true);
        oosField.set(client, mockOos);

        // -----------------------------------------------------------------
        // 5. Run the client in its own thread.
        // -----------------------------------------------------------------
        Thread t = new Thread(client::run, "RemoteReceiverStreamClient-test-thread");
        t.start();

        // Give the thread a moment to process all queued events.
        // The loop will block on queue.take() after the last element,
        // so we interrupt it shortly afterwards.
        Thread.sleep(200);
        t.interrupt();
        t.join(2000); // wait for graceful termination

        // -----------------------------------------------------------------
        // 6. Verify interactions with the mock ObjectOutputStream.
        // -----------------------------------------------------------------
        // a) writeObject and flush must be called once per payload element.
        for (Serializable obj : payload) {
            verify(mockOos, times(1)).writeObject(obj);
            verify(mockOos, times(1)).flush();
        }

        // b) reset must be called exactly once after resetFreq events.
        verify(mockOos, times(1)).reset();

        // c) the stream must be closed quietly in the finally block.
        verify(mockOos, atLeastOnce()).close();

        // -----------------------------------------------------------------
        // 7. Ensure the thread has indeed terminated.
        // -----------------------------------------------------------------
        assertFalse("Thread should have terminated after interruption", t.isAlive());
    }
}
