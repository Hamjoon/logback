package ch.qos.logback.core.net.server;

// imports required for the test
import ch.qos.logback.classic.spi.ILoggingEvent;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link RemoteReceiverStreamClient#run()} method.
 */
public class RemoteReceiverStreamClient_run_4_SDTest {

    @Test
    public void testRun() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare a serialized object that will be read by the client.
        //    The object is a simple String – it is *not* an ILoggingEvent,
        //    therefore the client must ignore it and not forward it to the
        //    receiver.
        // ------------------------------------------------------------
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject("test");          // write a non‑event object
        oos.flush();
        byte[] serializedData = baos.toByteArray();

        // ------------------------------------------------------------
        // 2. Mock a Socket so that it returns the prepared InputStream
        //    and a dummy OutputStream.  The socket is also a Mockito spy
        //    so that we can verify that it gets closed after run() ends.
        // ------------------------------------------------------------
        Socket mockSocket = Mockito.mock(Socket.class);
        Mockito.when(mockSocket.getInputStream())
               .thenReturn(new ByteArrayInputStream(serializedData));
        Mockito.when(mockSocket.getOutputStream())
               .thenReturn(new ByteArrayOutputStream());

        // ------------------------------------------------------------
        // 3. Mock the RemoteReceiverBase – we only need to verify that it
        //    never receives an event because the object read is not an
        //    ILoggingEvent.
        // ------------------------------------------------------------
        RemoteReceiverBase mockReceiver = Mockito.mock(RemoteReceiverBase.class);

        // ------------------------------------------------------------
        // 4. Create the client under test.
        // ------------------------------------------------------------
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient(mockSocket, mockReceiver);

        // ------------------------------------------------------------
        // 5. Execute the method under test.
        // ------------------------------------------------------------
        client.run();

        // ------------------------------------------------------------
        // 6. Verify expectations:
        //    * The socket must be closed (run() always closes it in a finally block).
        //    * No event must be forwarded to the receiver.
        // ------------------------------------------------------------
        Mockito.verify(mockSocket, Mockito.times(1)).close();
        Mockito.verify(mockReceiver, Mockito.never())
               .addEvent(Mockito.<ILoggingEvent>any());
    }
}
