package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractServerSocketAppender_setPort_Test {

    /**
     * Minimal concrete subclass of {@link AbstractServerSocketAppender}
     * used only for exercising the {@code setPort} / {@code getPort}
     * methods.
     */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        // No‑arg constructor – the superclass has an implicit default constructor.
        TestAppender() {
            super();
        }

        // -----------------------------------------------------------------
        // Abstract / required members – provide simple stub implementations.
        // -----------------------------------------------------------------
        @Override
        protected PreSerializationTransformer<String> getPST() {
            // Not needed for this test.
            return null;
        }

        @Override
        protected void postProcessEvent(String event) {
            // No‑op – not relevant for the setPort test.
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(java.net.ServerSocket socket) {
            // Stub – not exercised in this test.
            return null;
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener, java.util.concurrent.Executor executor) {
            // Stub – not exercised in this test.
            return null;
        }

        @Override
        protected java.net.InetAddress getInetAddress() throws java.net.UnknownHostException {
            // Stub – not exercised in this test.
            return null;
        }

        @Override
        protected javax.net.ServerSocketFactory getServerSocketFactory() throws Exception {
            // Stub – not exercised in this test.
            return null;
        }
    }

    /**
     * Provides a stream of arguments: the port value to set and the
     * expected value returned by {@code getPort()}.
     *
     * Covers typical, boundary and extreme integer values.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> singlePortProvider() {
        return Stream.of(// Typical valid port
        org.junit.jupiter.params.provider.Arguments.of(8080, 8080, "Typical valid port within 0‑65535."), // Lowest possible port (0)
        org.junit.jupiter.params.provider.Arguments.of(0, 0, "Boundary case: the lowest port number."), // Negative port (no validation in setter)
        org.junit.jupiter.params.provider.Arguments.of(-1, -1, "Negative value – setter stores it unchanged."), // Just above the max valid TCP/UDP port
        org.junit.jupiter.params.provider.Arguments.of(65536, 65536, "Value above 65535 – no range check performed."), // Integer.MAX_VALUE
        org.junit.jupiter.params.provider.Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, "Extreme int value to ensure no overflow."));
    }

    /**
     * Provides arguments for the scenario where {@code setPort} is invoked
     * twice. The expectation is that the second call overwrites the first.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> doublePortProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(1234, 5678, 5678, "Two sequential calls – the last value should win."));
    }

    @Test
    void setPortShouldStoreProvidedValue() {
        // GIVEN
        TestAppender appender = new TestAppender();
        int expectedPort = 12345;
        // WHEN
        appender.setPort(expectedPort);
        // THEN
        assertEquals(expectedPort, appender.getPort(), "The port retrieved via getPort() should match the value supplied to setPort(int)");
    }

    @ParameterizedTest(name = "[{index}] setPort({0}) → getPort() = {1} : {2}")
    @MethodSource("singlePortProvider")
    void setPortStoresProvidedValue(int portToSet, int expectedPort, String description) {
        // GIVEN
        TestAppender appender = new TestAppender();
        // WHEN
        appender.setPort(portToSet);
        // THEN
        assertEquals(expectedPort, appender.getPort(), "Getter should return the value supplied to setPort. " + description);
    }

    @ParameterizedTest(name = "[{index}] setPort({0}) then setPort({1}) → getPort() = {2} : {3}")
    @MethodSource("doublePortProvider")
    void setPortOverwritesPreviousValue(int firstPort, int secondPort, int expectedPort, String description) {
        // GIVEN
        TestAppender appender = new TestAppender();
        // WHEN – first call
        appender.setPort(firstPort);
        // WHEN – second call, should overwrite
        appender.setPort(secondPort);
        // THEN
        assertEquals(expectedPort, appender.getPort(), "After two setPort calls, getter should reflect the last value. " + description);
    }
}
