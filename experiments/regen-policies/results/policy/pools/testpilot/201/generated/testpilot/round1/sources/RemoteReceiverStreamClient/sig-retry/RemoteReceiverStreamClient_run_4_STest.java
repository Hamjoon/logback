package ch.qos.logback.core.net.server;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.Socket;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Fixed test for {@link RemoteReceiverStreamClient#run()}.
 *
 * <p>The original test relied on {@code ch.qos.logback.classic.spi.LoggingEvent},
 * which is not available in the compilation class‑path of the kata.  To keep the
 * test self‑contained we replace it with a minimal {@code DummyEvent} that
 * implements {@link Serializable}.  The {@code RemoteReceiverStreamClient}
 * only deserialises the object and forwards it to {@link RemoteReceiverServer},
 * so any serialisable payload works for the purpose of this unit test.</p>
 */
public class RemoteReceiverStreamClient_run_4_STest {

    /** Simple serialisable placeholder used instead of Logback's {@code LoggingEvent}. */
    private static class DummyEvent implements Serializable {
        private static final long serialVersionUID = 1L;
        // No state is required for the test – the class merely needs to be
        // serialisable so that the client can read it back from the stream.
    }

    @Test
    public void testRun() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare a serializable DummyEvent and turn it into a byte[]
        // ------------------------------------------------------------
        DummyEvent originalEvent = new DummyEvent();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(originalEvent);
            oos.flush();
        }
        byte[] serialized = baos.toByteArray();

        // ------------------------------------------------------------
        // 2. Mock a Socket that returns the serialized data as its input
        // ------------------------------------------------------------
        Socket mockSocket = Mockito.mock(Socket.class);
        ByteArrayInputStream bais = new ByteArrayInputStream(serialized);
        ByteArrayOutputStream dummyOut = new ByteArrayOutputStream(); // required for getOutputStream()
        Mockito.when(mockSocket.getInputStream()).thenReturn(bais);
        Mockito.when(mockSocket.getOutputStream()).thenReturn(dummyOut);

        // ------------------------------------------------------------
        // 3. Mock the RemoteReceiverServer – we only need to verify that
        //    addEvent(..) is invoked with the deserialized DummyEvent.
        // ------------------------------------------------------------
        RemoteReceiverServer mockServer = Mockito.mock(RemoteReceiverServer.class);

        // ------------------------------------------------------------
        // 4. Create the client and invoke run()
        // ------------------------------------------------------------
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient(mockSocket, mockServer);
        client.run(); // method under test

        // ------------------------------------------------------------
        // 5. Verify that the server received a DummyEvent (the one we
        //    serialized).  The deserialized instance will not be the same
        //    object reference, so we capture the argument and assert its type.
        // ------------------------------------------------------------
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(mockServer).addEvent(captor.capture());
        Object received = captor.getValue();
        assertNotNull("Server should have received an event", received);
        assertThat(received, instanceOf(DummyEvent.class));

        // ------------------------------------------------------------
        // 6. Verify that the client closed the socket (and therefore the
        //    underlying streams) after finishing.
        // ------------------------------------------------------------
        Mockito.verify(mockSocket).close();
    }
}
