package ch.qos.logback.core.net.server;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.net.InetAddress;
import java.net.UnknownHostException;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import java.net.ServerSocket;
import java.util.concurrent.Executor;
import javax.net.ServerSocketFactory;

class AbstractServerSocketAppender_getInetAddress_Test {

    private TestableAppender appender;

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that exposes the protected {@code getInetAddress()} method for testing.
     */
    private static class TestableAppender extends AbstractServerSocketAppender<String> {

        // -----------------------------------------------------------------
        // Boiler‑plate implementations of abstract members – they are not
        // used by the tests for {@code getInetAddress()}.
        // -----------------------------------------------------------------
        @Override
        protected PreSerializationTransformer<String> getPST() {
            return null;
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            return null;
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener, java.util.concurrent.Executor executor) {
            return null;
        }

        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            return ServerSocketFactory.getDefault();
        }

        @Override
        protected void postProcessEvent(String event) {
            // no‑op
        }

        // -----------------------------------------------------------------
        // Helper to expose the protected method under test.
        // -----------------------------------------------------------------
        InetAddress exposeGetInetAddress() throws UnknownHostException {
            return super.getInetAddress();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestableAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // No resources to clean up for these tests.
        appender = null;
    }

    @Test
    void getInetAddress_returnsNullWhenAddressNotSet() throws UnknownHostException {
        // GIVEN – no address is configured (default is null)
        // WHEN
        InetAddress result = appender.exposeGetInetAddress();
        // THEN
        assertNull(result, "Expected null when address property is not set");
    }

    @Test
    void getInetAddress_returnsInetAddressWhenValidAddressSet() throws UnknownHostException {
        // GIVEN a resolvable host name
        String host = "localhost";
        appender.setAddress(host);
        // WHEN
        InetAddress result = appender.exposeGetInetAddress();
        // THEN
        assertNotNull(result, "InetAddress should not be null for a valid host");
        assertEquals(InetAddress.getByName(host), result, "Returned InetAddress should match the one resolved from the configured host");
    }

    @Test
    void getInetAddress_throwsUnknownHostExceptionWhenInvalidAddress() {
        // GIVEN an unresolvable host name
        String bogusHost = "nonexistent.invalid.host.example";
        appender.setAddress(bogusHost);
        // WHEN / THEN
        assertThrows(UnknownHostException.class, () -> appender.exposeGetInetAddress(), "Expected UnknownHostException for an unresolvable host name");
    }
}