package ch.qos.logback.core.net.server;

import ch.qos.logback.classic.spi.LoggingEvent;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class RemoteReceiverStreamClient_run_4_STest {

    @Test
    public void testRun() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare a serializable LoggingEvent and turn it into a byte[]
        // ------------------------------------------------------------
        LoggingEvent originalEvent = new LoggingEvent(); // default ctor is sufficient for the test
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(originalEvent);
        oos.flush();
        byte[] serialized = baos.toByteArray();

        // ------------------------------------------------------------
        // 2. Mock a Socket that returns the serialized data as its input
        // ------------------------------------------------------------
        Socket mockSocket = Mockito.mock(Socket.class);
        ByteArrayInputStream bais = new ByteArrayInputStream(serialized);
        ByteArrayOutputStream dummyOut = new ByteArrayOutputStream(); // not used, just needed for getOutputStream()
        Mockito.when(mockSocket.getInputStream()).thenReturn(bais);
        Mockito.when(mockSocket.getOutputStream()).thenReturn(dummyOut);

        // ------------------------------------------------------------
        // 3. Mock the RemoteReceiverServer – we only need to verify that
        //    addEvent(..) is invoked with the deserialized LoggingEvent.
        // ------------------------------------------------------------
        RemoteReceiverServer mockServer = Mockito.mock(RemoteReceiverServer.class);

        // ------------------------------------------------------------
        // 4. Create the client and invoke run()
        // ------------------------------------------------------------
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient(mockSocket, mockServer);
        client.run(); // the method under test

        // ------------------------------------------------------------
        // 5. Verify that the server received a LoggingEvent (the one we
        //    serialized).  The deserialized instance will not be the same
        //    object reference, so we capture the argument and assert its type.
        // ------------------------------------------------------------
        ArgumentCaptor<LoggingEvent> captor = ArgumentCaptor.forClass(LoggingEvent.class);
        Mockito.verify(mockServer).addEvent(captor.capture());
        LoggingEvent received = captor.getValue();
        assertNotNull("Server should have received a LoggingEvent", received);
        assertThat(received, instanceOf(LoggingEvent.class));

        // ------------------------------------------------------------
        // 6. Verify that the client closed the socket (and therefore the
        //    underlying streams) after finishing.
        // ------------------------------------------------------------
        Mockito.verify(mockSocket).close();
    }
}
