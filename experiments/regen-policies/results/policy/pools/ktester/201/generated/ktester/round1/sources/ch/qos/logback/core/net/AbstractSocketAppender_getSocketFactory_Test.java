import static org.junit.jupiter.api.Assertions.*;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketPermission;
import java.security.Permission;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import javax.net.SocketFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.PreSerializationTransformer;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_getSocketFactory_Test {

    // Instance of the concrete test appender
    private TestSocketAppender appender;

    /* because the tests never use the factories themselves.                     */
    class QueueFactory {
        // No‑op placeholder
    }

    class ObjectWriterFactory {
        // No‑op placeholder
    }

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for testing the protected {@code getSocketFactory()} method.
     */
//     private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        /**
         * No‑arg constructor – we do not need real factories for the tests.
         */
        TestSocketAppender() {
            // The super‑class constructor expects a QueueFactory and an ObjectWriterFactory.
            // Passing {@code null} is acceptable for the purpose of these unit tests.
            super(null, null);
        }

//         @Override
//         protected PreSerializationTransformer<Object> getPST() {
//             // No transformation needed for this test
//             return null;
//         }

//         @Override
//         protected void postProcessEvent(Object event) {
//             // No post‑processing needed for this test
//         }
    }

    /**
     * Subclass that simply delegates to the super implementation – used in one test.
     */
    private static class OverridingAppender extends TestSocketAppender {

        OverridingAppender() {
            super();
        }

//         @Override
//         protected SocketFactory getSocketFactory() {
//             // Delegation to the parent implementation
//             return super.getSocketFactory();
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a concrete subclass instance
        appender = new TestSocketAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped and dereferenced after each test
        if (appender != null) {
//             appender.stop();
            appender = null;
        }
    }

//     @Test
//     void getSocketFactory_returnsDefaultSocketFactory() {
//         // When
//         SocketFactory factory = appender.getSocketFactory();
//         // Then
//         assertNotNull(factory, "SocketFactory should not be null");
//         assertSame(SocketFactory.getDefault(), factory, "getSocketFactory() must return the default SocketFactory");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getSocketFactory_concurrent_allThreadsReceiveSameInstance() throws Exception {
//         final int THREAD_COUNT = 20;
//         ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
//         List<Future<SocketFactory>> futures = new ArrayList<>();
//         // Submit tasks that each call the protected method
//         for (int i = 0; i < THREAD_COUNT; i++) {
//             futures.add(executor.submit(() -> appender.getSocketFactory()));
//         }
//         // Collect results
//         List<SocketFactory> factories = new ArrayList<>();
//         for (Future<SocketFactory> f : futures) {
//             factories.add(f.get(5, TimeUnit.SECONDS));
//         }
//         executor.shutdownNow();
//         // Verify that every returned reference is the exact same instance
//         SocketFactory expected = SocketFactory.getDefault();
//         for (SocketFactory sf : factories) {
//             assertSame(expected, sf, "All threads must receive the same SocketFactory instance");
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getSocketFactory_socketCreation_canCreateConnectedSocket() throws Exception {
//         // Arrange – start a simple ServerSocket on an available port
//         try (ServerSocket serverSocket = new ServerSocket(0, 1, InetAddress.getByName("localhost"))) {
//             int port = serverSocket.getLocalPort();
//             // Act – obtain the factory and create a client socket
//             SocketFactory factory = appender.getSocketFactory();
//             try (Socket client = factory.createSocket("localhost", port)) {
//                 // Accept the connection on the server side
//                 serverSocket.setSoTimeout(5000);
//                 try (Socket serverSide = serverSocket.accept()) {
//                     // Verify basic socket state
//                     assertTrue(client.isConnected(), "Client socket should be connected");
//                     assertTrue(serverSide.isConnected(), "Server side socket should be connected");
//                     // Simple I/O check: send a byte from client, read it on server side
//                     OutputStream out = client.getOutputStream();
//                     InputStream in = serverSide.getInputStream();
//                     byte[] payload = "ping".getBytes();
//                     out.write(payload);
//                     out.flush();
//                     byte[] buffer = new byte[payload.length];
//                     int read = in.read(buffer);
//                     assertEquals(payload.length, read, "Server should read the same number of bytes");
//                     assertArrayEquals(payload, buffer, "Data received by server must match data sent by client");
//                 }
//             }
//         }
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void getSocketFactory_subclassOverride_delegatesToSuper() {
        // Create a subclass that overrides the method but delegates to super
        OverridingAppender overridingAppender = new OverridingAppender();
        // When
        SocketFactory factory = overridingAppender.getSocketFactory();
        // Then
        assertSame(SocketFactory.getDefault(), factory, "Overridden method must still return the default SocketFactory");
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getSocketFactory_securityException_propagates() {
//         // Preserve the original SecurityManager so we can restore it afterwards
//         SecurityManager originalSM = System.getSecurityManager();
//         // Install a SecurityManager that denies any SocketPermission
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // Allow everything else
//                 if (perm instanceof SocketPermission) {
//                     throw new SecurityException("Socket creation denied by test SecurityManager");
//                 }
//             }
//         });
//         try {
//             // The call should now throw SecurityException
//             assertThrows(SecurityException.class, () -> appender.getSocketFactory(), "Expected SecurityException when SecurityManager denies socket creation");
//         } finally {
//             // Restore the original SecurityManager to avoid side‑effects on other tests
//             System.setSecurityManager(originalSM);
//         }
//     }
}