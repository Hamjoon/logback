package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.mockito.InOrder;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.Socket;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Fixed test for {@link RemoteReceiverStreamClient#run()}.
 *
 * <p>The original test relied on Logback‑classic classes ( {@code Level},
 * {@code LoggingEvent}) and on {@code RemoteReceiverBase}, which are not
 * available in the execution environment.  To make the test compile and run
 * we provide lightweight stub implementations that satisfy the compile‑time
 * requirements and are sufficient for the behavioural verification.</p>
 */
class RemoteReceiverBase {
    /** Stub method that the client calls. */
    public void addEvent(Object event) {
        // no‑op – will be mocked in the test
    }
}

/**
 * Test class – name and package are kept exactly as in the original source.
 */
public class RemoteReceiverStreamClient_run_4_STest {

    /** Simple serialisable placeholder that mimics a Logback {@code LoggingEvent}. */
    static class TestEvent implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String message;

        TestEvent(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }

    @Test
    public void testRun() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a serialized TestEvent (the object that the client
        //    expects to read from the socket).
        // -----------------------------------------------------------------
        TestEvent originalEvent = new TestEvent("test message");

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
        when(mockSocket.getInputStream())
                .thenReturn(new ByteArrayInputStream(serializedEvent));

        // -----------------------------------------------------------------
        // 3. Mock the RemoteReceiverBase to verify that addEvent is invoked.
        // -----------------------------------------------------------------
        RemoteReceiverBase mockReceiver = mock(RemoteReceiverBase.class);

        // -----------------------------------------------------------------
        // 4. Create the client under test and spy on it to check error handling.
        // -----------------------------------------------------------------
        RemoteReceiverStreamClient client =
                new RemoteReceiverStreamClient(mockSocket, mockReceiver);
        RemoteReceiverStreamClient spyClient = spy(client);

        // -----------------------------------------------------------------
        // 5. Execute the run method – it should read the event, forward it,
        //    then exit on EOFException and close the socket.
        // -----------------------------------------------------------------
        spyClient.run();

        // -----------------------------------------------------------------
        // 6. Verify interactions.
        // -----------------------------------------------------------------
        // a) The receiver must have received exactly one event that matches the
        //    original (we only check the message to keep the assertion simple).
        verify(mockReceiver, times(1)).addEvent(argThat(event ->
                event instanceof TestEvent &&
                "test message".equals(((TestEvent) event).getMessage())
        ));

        // b) The socket must be closed.
        InOrder inOrder = inOrder(mockSocket);
        inOrder.verify(mockSocket).close();

        // c) No unexpected errors should have been added to the client.
        verify(spyClient, never()).addError(anyString());
        verify(spyClient, never()).addError(anyString(), any(Throwable.class));
    }
}
