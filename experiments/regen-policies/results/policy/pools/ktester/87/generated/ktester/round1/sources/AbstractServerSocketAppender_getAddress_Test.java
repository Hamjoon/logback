package ch.qos.logback.core.net.server;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import javax.net.ServerSocketFactory;
import java.net.ServerSocket;

@ExtendWith(MockitoExtension.class)
class AbstractServerSocketAppender_getAddress_Test {

    /**
     * A tiny concrete subclass that satisfies the abstract contract of
     * {@link AbstractServerSocketAppender}.  It does not perform any real
     * networking – the only purpose is to allow us to instantiate the class
     * and exercise {@code getAddress()} / {@code setAddress()}.
     *
     * @param <E> the type of the logging event (Object is sufficient for these tests)
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Not needed for the getAddress() tests.
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // No post‑processing required for the tests.
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            // Not used in these tests.
            return null;
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener, java.util.concurrent.Executor executor) {
            // Not used in these tests.
            return null;
        }

        @Override
        protected ServerSocketFactory getServerSocketFactory() throws Exception {
            // Not used in these tests.
            return null;
        }
    }

    /**
     * Supplies the arguments for {@link #addressSetViaSetter(String, String)}.
     */
    private static Stream<Arguments> addressProvider() {
        return Stream.of(Arguments.of("127.0.0.1", "127.0.0.1"), Arguments.of("", ""), Arguments.of(null, null), Arguments.of("   ", "   "));
    }

    @Test
    void addressIsNullByDefault() {
        TestAppender appender = new TestAppender();
        assertNull(appender.getAddress(), "Address should be null when the appender is freshly instantiated.");
    }

    @Test
    void addressReturnsValueSetViaSetter() {
        TestAppender appender = new TestAppender();
        String expected = "192.168.1.100";
        appender.setAddress(expected);
        assertEquals(expected, appender.getAddress(), "Address returned by getAddress() must match the value supplied to setAddress().");
    }

    /**
     * Parameterized test covering the remaining scenarios from the JSON test
     * specification:
     * <ul>
     *   <li>empty string</li>
     *   <li>null value</li>
     *   <li>whitespace‑only string</li>
     *   <li>a typical IPv4 address</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: setAddress({0}) → getAddress() = {1}")
    @MethodSource("addressProvider")
    void addressSetViaSetter(String input, String expected) {
        TestAppender appender = new TestAppender();
        // The setter accepts null, empty or any arbitrary string – no validation.
        appender.setAddress(input);
        assertEquals(expected, appender.getAddress(), () -> "After setAddress(" + String.valueOf(input) + "), getAddress() should return " + String.valueOf(expected));
    }
}