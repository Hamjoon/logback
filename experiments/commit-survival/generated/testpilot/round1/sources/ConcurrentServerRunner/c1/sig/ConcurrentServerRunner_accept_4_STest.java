package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConcurrentServerRunner_accept_4_STest {

    @Test
    public void testAccept() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the low‑level networking objects
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        Mockito.when(mockServerSocket.accept()).thenReturn(mockSocket);

        // mock the visitor that will be passed to accept(...)
        @SuppressWarnings("unchecked")
        ConcurrentServerRunner.ClientVisitor<Object> mockVisitor =
                (ConcurrentServerRunner.ClientVisitor<Object>) Mockito.mock(ConcurrentServerRunner.ClientVisitor.class);

        // a latch so we can wait for the (potential) background thread to invoke the visitor
        CountDownLatch latch = new CountDownLatch(1);
        Mockito.doAnswer(invocation -> {
            latch.countDown();               // signal that visit(...) was called
            return null;
        }).when(mockVisitor).visit(Mockito.any());

        // create a concrete instance of the class under test
        ConcurrentServerRunner<Object> runner = new ConcurrentServerRunner<Object>() {
            // no additional behaviour needed for this test
        };

        // inject the mocked ServerSocket via reflection (field is package‑private)
        Field ssField = ConcurrentServerRunner.class.getDeclaredField("serverSocket");
        ssField.setAccessible(true);
        ssField.set(runner, mockServerSocket);

        // ----- act -----------------------------------------------------------
        runner.accept(mockVisitor);

        // ----- assert --------------------------------------------------------
        // wait for the visitor to be invoked (max 2 seconds – should be immediate)
        assertTrue("Visitor was not invoked within timeout", latch.await(2, TimeUnit.SECONDS));

        // capture the client object passed to the visitor
        ArgumentCaptor<ConcurrentServerRunner.Client> clientCaptor =
                ArgumentCaptor.forClass(ConcurrentServerRunner.Client.class);
        Mockito.verify(mockVisitor, Mockito.times(1)).visit(clientCaptor.capture());

        // the client should wrap the socket we supplied
        ConcurrentServerRunner.Client capturedClient = clientCaptor.getValue();
        assertNotNull("Captured client is null", capturedClient);
        assertThat("Client should contain the mocked socket",
                capturedClient.getSocket(), is(sameInstance(mockSocket)));
    }
}
