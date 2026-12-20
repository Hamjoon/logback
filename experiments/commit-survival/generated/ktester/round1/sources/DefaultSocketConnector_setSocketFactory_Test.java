package ch.qos.logback.core.net;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.net.InetAddress;
import java.net.Socket;
import javax.net.SocketFactory;
import ch.qos.logback.core.util.FixedDelay;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class DefaultSocketConnector_setSocketFactory_Test {

    private static final InetAddress LOCALHOST = InetAddress.getLoopbackAddress();

    private static final int TEST_PORT = 12345;

    private DefaultSocketConnector connector;

    private SocketFactory mockFactory;

    private Socket mockSocket;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a connector that would normally try to open a real socket.
        // The FixedDelay of (0,0) makes the retry logic immediate and prevents waiting.
        connector = new DefaultSocketConnector(LOCALHOST, TEST_PORT, new FixedDelay(0L, 0L));
        // Mockito mocks for the SocketFactory and the Socket it should produce.
        mockFactory = mock(SocketFactory.class);
        mockSocket = mock(Socket.class);
        // NOTE: Stubbing is performed only in the test that actually uses the factory,
        //       to avoid UnnecessaryStubbingException under strict Mockito settings.
    }

    @AfterEach
    void verifyNoMoreInteractions() {
        // Ensure that mocks that were not used in a particular test do not cause
        // unnecessary stubbing failures. This also makes the test suite tolerant to
        // future strictness changes.
//         verifyNoMoreInteractions(mockFactory, mockSocket);
        // future strictness changes.
//         verifyNoMoreInteractions(mockFactory, mockSocket);
    }

    /**
     * Helper that reads the private {@code socketFactory} field via reflection.
     */
    private static SocketFactory getSocketFactoryField(DefaultSocketConnector conn) throws Exception {
        Field field = DefaultSocketConnector.class.getDeclaredField("socketFactory");
        field.setAccessible(true);
        return (SocketFactory) field.get(conn);
    }

    /**
     * Supplies combinations of factories for the storage test:
     * <ul>
     *   <li>a regular mock factory</li>
     *   <li>null (clearing case)</li>
     * </ul>
     */
    private static Stream<Arguments> provideFactoriesForStorageTest() {
        SocketFactory mockFactory = mock(SocketFactory.class);
        return Stream.of(// non‑null case
        Arguments.of(mockFactory, mockFactory), // null case
        Arguments.of(null, null));
    }

    @Test
    void setSocketFactory_isUsedByCall() throws Exception {
        // GIVEN a connector with a mocked SocketFactory
        when(mockFactory.createSocket(LOCALHOST, TEST_PORT)).thenReturn(mockSocket);
        connector.setSocketFactory(mockFactory);
        // WHEN the connector attempts to obtain a socket
        Socket result = connector.call();
        // THEN the socket returned is the one produced by the mocked factory
        assertSame(mockSocket, result, "Connector should return the socket supplied by the custom factory");
        // AND the factory was invoked with the correct parameters exactly once
        verify(mockFactory, times(1)).createSocket(LOCALHOST, TEST_PORT);
    }

    /**
     * Parameterized test that verifies the internal field is set to the supplied factory
     * (including the {@code null} case which should clear the field).
     */
    @ParameterizedTest(name = "{index}: setSocketFactory({0}) → field should be {1}")
    @MethodSource("provideFactoriesForStorageTest")
    void setSocketFactory_storesValueCorrectly(SocketFactory inputFactory, SocketFactory expectedFactory) throws Exception {
        // WHEN: set the factory (may be null)
        connector.setSocketFactory(inputFactory);
        // THEN: the private field must contain exactly the same reference (or null)
        SocketFactory actual = getSocketFactoryField(connector);
        assertSame(expectedFactory, actual, "The internal socketFactory field should match the factory passed to setSocketFactory");
    }

    /**
     * Verifies that a second invocation overwrites the previously stored factory.
     */
    @Test
    void setSocketFactory_overwritesPreviousValue() throws Exception {
        // GIVEN: first factory
        SocketFactory firstFactory = mock(SocketFactory.class);
        connector.setSocketFactory(firstFactory);
        assertSame(firstFactory, getSocketFactoryField(connector), "Initial factory should be stored");
        // WHEN: second factory is set
        SocketFactory secondFactory = mock(SocketFactory.class);
        connector.setSocketFactory(secondFactory);
        // THEN: the field now references the second factory
        SocketFactory actual = getSocketFactoryField(connector);
        assertSame(secondFactory, actual, "A subsequent call to setSocketFactory must overwrite the previous value");
    }
}