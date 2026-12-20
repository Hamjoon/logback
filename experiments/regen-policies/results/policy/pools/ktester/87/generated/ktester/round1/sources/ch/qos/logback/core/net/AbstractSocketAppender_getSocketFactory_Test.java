import static org.junit.jupiter.api.Assertions.*;
import java.net.Socket;
import java.security.Permission;
import javax.net.SocketFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_getSocketFactory_Test {

//     private TestAppender<Object> appender;

    class LocalDenySocketFactorySecurityManager extends SecurityManager {

        @Override
        public void checkPermission(Permission perm) {
            if (perm.getName().toLowerCase().contains("socketfactory")) {
                throw new SecurityException("Access to SocketFactory denied by test SecurityManager");
            }
        }

        @Override
        public void checkPermission(Permission perm, Object context) {
            checkPermission(perm);
        }
    }

    /**
     * SecurityManager that denies any permission whose name mentions
     * "socketFactory". Used to verify that the appender propagates the
     * resulting {@link SecurityException}.
     */
    class DenySocketFactorySecurityManager extends SecurityManager {

        @Override
        public void checkPermission(Permission perm) {
            if (perm.getName().toLowerCase().contains("socketfactory")) {
                throw new SecurityException("Access to SocketFactory denied by test SecurityManager");
            }
        }

        @Override
        public void checkPermission(Permission perm, Object context) {
            checkPermission(perm);
        }
    }

//     class LocalDenySocketFactorySecurityManager extends SecurityManager {

        @Override
        public void checkPermission(Permission perm) {
            if (perm.getName().toLowerCase().contains("socketfactory")) {
                throw new SecurityException("Access to SocketFactory denied by test SecurityManager");
            }
        }

        @Override
        public void checkPermission(Permission perm, Object context) {
            checkPermission(perm);
        }
    }

    /**
     * Concrete implementation of the abstract class for testing purposes.
     */
//     private static class TestAppender<E> extends AbstractSocketAppender<E> {

//         @Override
//         protected PreSerializationTransformer<E> getPST() {
//             // No transformation needed for this test
//             return null;
//         }

//         @Override
//         protected void postProcessEvent(E event) {
//             // No post‑processing needed for this test
//         }

//         @Override
//         protected void append(E event) {
//             // No actual appending needed for this test
//         }
    }

    /**
     * Subclass that overrides {@code getSocketFactory()} to return a mock.
     */
    private static class OverridingAppender<E> extends TestAppender<E> {

        private final SocketFactory customFactory;

        OverridingAppender(SocketFactory customFactory) {
            this.customFactory = customFactory;
        }

//         @Override
//         protected SocketFactory getSocketFactory() {
//             return customFactory;
//         }

        /**
         * Helper that explicitly calls the super implementation.
         */
//         SocketFactory callSuperGetSocketFactory() {
//             return super.getSocketFactory();
//         }
    }

//     class LocalDenySocketFactorySecurityManager extends SecurityManager {

        @Override
        public void checkPermission(Permission perm) {
            if (perm.getName().toLowerCase().contains("socketfactory")) {
                throw new SecurityException("Access to SocketFactory denied by test SecurityManager");
            }
        }

        @Override
        public void checkPermission(Permission perm, Object context) {
            checkPermission(perm);
        }
    }

    /**
     * SecurityManager that denies any permission whose name mentions
     * "socketFactory". Used to verify that the appender propagates the
     * resulting {@link SecurityException}.
     */
    @BeforeEach
    void setupBeforeEach() {
        // The abstract class has a protected no‑arg constructor that creates default
        // QueueFactory and ObjectWriterFactory instances, so we can simply instantiate
        // the concrete subclass.
        appender = new TestAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    void getSocketFactoryReturnsDefaultFactory() {
        // When
        SocketFactory socketFactory = appender.getSocketFactory();
        // Then
        assertNotNull(socketFactory, "SocketFactory should not be null");
        assertSame(SocketFactory.getDefault(), socketFactory, "SocketFactory should be the default instance returned by SocketFactory.getDefault()");
    }

    @Test
    void getSocketFactoryReturnsSameInstanceOnRepeatedCalls() {
        SocketFactory first = appender.getSocketFactory();
        SocketFactory second = appender.getSocketFactory();
        assertSame(first, second, "Repeated invocations on the same appender must return the identical SocketFactory instance");
    }

//     @Test
//     void getSocketFactoryReturnsSameInstanceAcrossDifferentAppenderInstances() {
//         TestAppender<Object> anotherAppender = new TestAppender<>();
//         SocketFactory factoryFromFirst = appender.getSocketFactory();
//         SocketFactory factoryFromSecond = anotherAppender.getSocketFactory();
//         assertSame(factoryFromFirst, factoryFromSecond, "Different appender instances should share the same default SocketFactory");
//         anotherAppender.stop();
//     }

    @Test
    void getSocketFactoryReturnsInstanceOfSocketFactory() {
        SocketFactory factory = appender.getSocketFactory();
        assertTrue(factory.getClass().getSimpleName().endsWith("SocketFactory"), "Returned object's class name should end with 'SocketFactory'");
    }

    @Test
    void defaultSocketFactoryCanCreateUnconnectedSocket() throws Exception {
        SocketFactory factory = appender.getSocketFactory();
        // The default factory must be able to create a socket without throwing.
        Socket socket = factory.createSocket();
        assertNotNull(socket, "Factory should create a non‑null Socket instance");
        // The socket is expected to be unconnected at this point.
        assertFalse(socket.isConnected(), "Newly created socket should not be connected");
        // clean up
        socket.close();
    }

//     @Test
//     void superGetSocketFactoryIgnoresSubclassOverride(@Mock SocketFactory mockFactory) {
//         // Arrange: subclass overrides getSocketFactory() to return a mock.
//         OverridingAppender<Object> overridingAppender = new OverridingAppender<>(mockFactory);
//         // Act: call both the overridden method and the super implementation.
//         // overridden
//         SocketFactory fromOverride = overridingAppender.getSocketFactory();
//         // super
//         SocketFactory fromSuper = overridingAppender.callSuperGetSocketFactory();
//         // Assert
//         assertSame(mockFactory, fromOverride, "Overridden getSocketFactory() must return the custom mock instance");
//         assertSame(SocketFactory.getDefault(), fromSuper, "Super implementation must return the platform default SocketFactory");
//         overridingAppender.stop();
//     }

    @Test
    void getSocketFactoryPropagatesSecurityExceptionWhenAccessDenied() {
        // Preserve the original security manager so we can restore it after the test.
        SecurityManager originalSecurityManager = System.getSecurityManager();
        // A minimal SecurityManager that denies any permission whose name contains "socketFactory".
        class LocalDenySocketFactorySecurityManager extends SecurityManager {

            @Override
            public void checkPermission(Permission perm) {
                if (perm.getName().toLowerCase().contains("socketfactory")) {
                    throw new SecurityException("Access to SocketFactory denied by test SecurityManager");
                }
            }

            @Override
            public void checkPermission(Permission perm, Object context) {
                checkPermission(perm);
            }
        }
        try {
            System.setSecurityManager(new LocalDenySocketFactorySecurityManager());
            // The call should now throw SecurityException.
            assertThrows(SecurityException.class, () -> appender.getSocketFactory(), "Expected SecurityException when SecurityManager denies access to SocketFactory");
        } finally {
            // Restore the original security manager to avoid side‑effects on other tests.
            System.setSecurityManager(originalSecurityManager);
        }
    }
}