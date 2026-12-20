package ch.qos.logback.core.net;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.net.InetAddress;
import java.net.Socket;
import javax.net.SocketFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.util.FixedDelay;
import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;

@ExtendWith(MockitoExtension.class)
class DefaultSocketConnector_setSocketFactory_Test {

    private static final long ZERO_DELAY = 0L;

    private DefaultSocketConnector connector;

    @Mock
    private SocketFactory mockSocketFactory;

    @Mock
    private Socket mockSocket;

    @Mock
    private SocketConnector.ExceptionHandler mockExceptionHandler;

    /**
     * Simple concrete implementation of {@link SocketFactory}.
     */
    static class MockSocketFactory extends SocketFactory {

        @Override
        public Socket createSocket() {
            return null;
        }

        @Override
        public Socket createSocket(String host, int port) {
            return null;
        }

        @Override
        public Socket createSocket(InetAddress host, int port) {
            return null;
        }

        @Override
        public Socket createSocket(String host, int port, InetAddress localHost, int localPort) {
            return null;
        }

        @Override
        public Socket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort) {
            return null;
        }
    }

    /**
     * Different concrete implementation used for replacement tests.
     */
    static class DifferentMockSocketFactory extends MockSocketFactory {
    }

    /**
     * Subclass of {@link SocketFactory} to test type preservation.
     */
    static class SubclassSocketFactory extends SocketFactory {

        @Override
        public Socket createSocket() {
            return null;
        }

        @Override
        public Socket createSocket(String host, int port) {
            return null;
        }

        @Override
        public Socket createSocket(InetAddress host, int port) {
            return null;
        }

        @Override
        public Socket createSocket(String host, int port, InetAddress localHost, int localPort) {
            return null;
        }

        @Override
        public Socket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort) {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Use the loopback address and an arbitrary port (0 means any free port).
        InetAddress address = InetAddress.getLoopbackAddress();
        int port = 0;
        // Use a FixedDelay with zero initial and retry delays to make the connector
        // attempt the connection immediately.
        connector = new DefaultSocketConnector(address, port, new FixedDelay(ZERO_DELAY, ZERO_DELAY));
        // Install a mock exception handler so that any unexpected exception handling
        // does not interfere with the test.
        connector.setExceptionHandler(mockExceptionHandler);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release references; the connector does not hold external resources
        // that need closing for this particular test.
        connector = null;
    }

    /* --------------------------------------------------------------------- */
    private SocketFactory getSocketFactoryViaReflection() throws Exception {
        Field f = DefaultSocketConnector.class.getDeclaredField("socketFactory");
        f.setAccessible(true);
        return (SocketFactory) f.get(connector);
    }

    /**
     * Verifies that after invoking {@code setSocketFactory} the connector delegates
     * socket creation to the supplied factory.
     */
    @Test
    void setSocketFactory_isUsedByCall() throws Exception {
        // Arrange: only stub the overload that DefaultSocketConnector actually uses.
        when(mockSocketFactory.createSocket(any(InetAddress.class), anyInt())).thenReturn(mockSocket);
        // Act: inject the factory and request a socket.
        connector.setSocketFactory(mockSocketFactory);
        Socket result = connector.call();
        // Assert: the socket returned by the connector is the one produced by the factory.
        assertNotNull(result, "Connector should return a non‑null socket");
        assertSame(mockSocket, result, "Connector should return the socket created by the injected factory");
        // Verify that the factory was indeed consulted.
        verify(mockSocketFactory, atLeastOnce()).createSocket(any(InetAddress.class), anyInt());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setSocketFactory_nullIsAccepted() throws Exception {
        // Act
        connector.setSocketFactory(null);
        // Assert
        assertNull(getSocketFactoryViaReflection(), "The private field `socketFactory` should become null after setting null");
    }

    @Test
    void setSocketFactory_sameInstanceIsStoredUnchanged() throws Exception {
        // Arrange
        MockSocketFactory factory = new MockSocketFactory();
        // first set
        connector.setSocketFactory(factory);
        // Act
        // set the same instance again
        connector.setSocketFactory(factory);
        // Assert
        SocketFactory stored = getSocketFactoryViaReflection();
        assertSame(factory, stored, "The same factory instance should be stored without change");
    }

    @Test
    void setSocketFactory_differentInstanceReplacesPrevious() throws Exception {
        // Arrange
        MockSocketFactory first = new MockSocketFactory();
        DifferentMockSocketFactory second = new DifferentMockSocketFactory();
        connector.setSocketFactory(first);
        // Act
        connector.setSocketFactory(second);
        // Assert
        SocketFactory stored = getSocketFactoryViaReflection();
        assertSame(second, stored, "The field should be updated to the newly supplied factory");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setSocketFactory_subclassIsPreserved() throws Exception {
        SubclassSocketFactory subclassFactory = new SubclassSocketFactory();
        connector.setSocketFactory(subclassFactory);
        SocketFactory stored = getSocketFactoryViaReflection();
        assertTrue(stored instanceof SubclassSocketFactory, "Stored factory should retain its subclass type");
    }

    @Test
    void setSocketFactory_anonymousImplementationIsPreserved() throws Exception {
        SocketFactory anonymousFactory = new SocketFactory() {

            @Override
            public Socket createSocket() {
                return null;
            }

            @Override
            public Socket createSocket(String host, int port) {
                return null;
            }

            @Override
            public Socket createSocket(InetAddress host, int port) {
                return null;
            }

            @Override
            public Socket createSocket(String host, int port, InetAddress localHost, int localPort) {
                return null;
            }

            @Override
            public Socket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort) {
                return null;
            }
        };
        connector.setSocketFactory(anonymousFactory);
        SocketFactory stored = getSocketFactoryViaReflection();
        assertTrue(stored.getClass().isAnonymousClass(), "Stored factory should be the anonymous class instance");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setSocketFactory_mockIsStoredWithoutInteraction() throws Exception {
        // Mockito mock is already injected via @Mock
        connector.setSocketFactory(mockSocketFactory);
        // No method on the mock should have been called during the setter.
        verifyNoInteractions(mockSocketFactory);
        SocketFactory stored = getSocketFactoryViaReflection();
        assertSame(mockSocketFactory, stored, "The mock instance should be stored as‑is");
    }

    @Test
    void setSocketFactory_spyReflectsLaterStateChanges() throws Exception {
        MockSocketFactory realFactory = new MockSocketFactory();
        MockSocketFactory spyFactory = spy(realFactory);
        connector.setSocketFactory(spyFactory);
        // Mutate the spy: for demonstration, we stub one method after the setter.
        when(spyFactory.createSocket()).thenReturn(new Socket());
        // Retrieve via reflection and invoke the stubbed method.
        SocketFactory stored = getSocketFactoryViaReflection();
        assertSame(spyFactory, stored, "Stored reference should be the spy instance");
        // The stub should be effective, proving that later changes are visible.
        Socket created = stored.createSocket();
        assertNotNull(created, "Stubbed method on spy should return a non‑null socket");
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void setSocketFactory_dynamicProxyIsStored() throws Exception {
//         // Use a Mockito mock (which is a dynamic proxy under the hood) to emulate a proxy instance.
//         SocketFactory proxyFactory = mock(SocketFactory.class, invocation -> {
//             if ("createSocket".equals(invocation.getMethod().getName())) {
//                 return new Socket();
//             }
//             return null;
//         });
//         connector.setSocketFactory(proxyFactory);
//         SocketFactory stored = getSocketFactoryViaReflection();
//         assertTrue(Mockito.mockingDetails(stored).isMock(), "Stored factory should be a mock (proxy) instance");
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void setSocketFactory_concurrentUpdatesDoNotCorruptState() throws Exception {
        final int THREAD_COUNT = 2;
        final CountDownLatch ready = new CountDownLatch(THREAD_COUNT);
        final CountDownLatch start = new CountDownLatch(1);
        final CountDownLatch done = new CountDownLatch(THREAD_COUNT);
        final SocketFactory factoryA = new MockSocketFactory();
        final SocketFactory factoryB = new DifferentMockSocketFactory();
        Runnable taskA = () -> {
            ready.countDown();
            try {
                start.await();
            } catch (InterruptedException ignored) {
            }
            connector.setSocketFactory(factoryA);
            done.countDown();
        };
        Runnable taskB = () -> {
            ready.countDown();
            try {
                start.await();
            } catch (InterruptedException ignored) {
            }
            connector.setSocketFactory(factoryB);
            done.countDown();
        };
        new Thread(taskA).start();
        new Thread(taskB).start();
        // Wait until both threads are ready, then fire them simultaneously.
        ready.await();
        start.countDown();
        done.await();
        // After both have finished, the field must contain either factoryA or factoryB.
        SocketFactory stored = getSocketFactoryViaReflection();
        assertTrue(stored == factoryA || stored == factoryB, "After concurrent sets, the field should hold one of the supplied factories");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setSocketFactory_sequentialNullThenNonNull() throws Exception {
        // First set to null
        connector.setSocketFactory(null);
        assertNull(getSocketFactoryViaReflection(), "Field should be null after first assignment");
        // Then set a concrete factory
        MockSocketFactory factory = new MockSocketFactory();
        connector.setSocketFactory(factory);
        assertSame(factory, getSocketFactoryViaReflection(), "Field should hold the newly set non‑null factory");
    }
}