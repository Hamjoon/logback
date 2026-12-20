package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_getRemoteHost_Test {

    /**
     * The concrete appender used in the tests.
     */
    private TestAppender appender;

    /**
     * Simple concrete subclass that satisfies the abstract contract.
     */
    private static class TestAppender extends AbstractSocketAppender<String> {

        TestAppender() {
            // The real AbstractSocketAppender has a constructor that expects
            // factories; the test harness supplies dummy ones.
            super(new QueueFactory(), new ObjectWriterFactory());
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // Not needed for the getRemoteHost test
            return null;
        }

        @Override
        protected void postProcessEvent(String event) {
            // No post‑processing required for the test
        }

        @Override
        protected void append(String event) {
            // No actual appending logic needed for this test
        }

        @Override
        public void connectionFailed(SocketConnector connector, Exception ex) {
            // No‑op for testing getRemoteHost()
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
        // The appender must be started before it can be used according to
        // Logback's lifecycle, but starting is harmless for this test.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Provides a stream of {@link Arguments} where each argument consists of:
     * <ul>
     *   <li>the value passed to {@code setRemoteHost}</li>
     *   <li>the expected value returned by {@code getRemoteHost}</li>
     * </ul>
     */
    private static Stream<Arguments> remoteHostProvider() {
        return Stream.of(// Empty string is a legal value
        Arguments.of("", ""), // IPv4 address string
        Arguments.of("192.168.1.100", "192.168.1.100"), // Very long hostname
        Arguments.of("very.long.hostname.example.org", "very.long.hostname.example.org"));
    }

    @Test
    void remoteHostIsNullByDefault() {
        // GIVEN – a freshly created appender (handled in @BeforeEach)
        // WHEN
        String remoteHost = appender.getRemoteHost();
        // THEN
        assertNull(remoteHost, "Remote host should be null before it is set");
    }

    @Test
    void setRemoteHostThenGetRemoteHostReturnsSameValue() {
        // GIVEN
        String expectedHost = "example.com";
        // WHEN
        appender.setRemoteHost(expectedHost);
        String actualHost = appender.getRemoteHost();
        // THEN
        assertEquals(expectedHost, actualHost, "getRemoteHost() should return the value previously set via setRemoteHost()");
    }

    @ParameterizedTest(name = "setRemoteHost(\"{0}\") → getRemoteHost() == \"{1}\"")
    @MethodSource("remoteHostProvider")
    void setRemoteHostReturnsExpected(String inputHost, String expectedHost) {
        // GIVEN – inputHost supplied by the method source
        // WHEN
        appender.setRemoteHost(inputHost);
        String actual = appender.getRemoteHost();
        // THEN
        assertEquals(expectedHost, actual, () -> "After setting remote host to \"" + inputHost + "\" getRemoteHost() should return the same value");
    }

    @Test
    void lastSetRemoteHostWinsWhenCalledMultipleTimes() {
        // GIVEN
        String firstHost = "first.host.com";
        String secondHost = "second.host.com";
        // WHEN – call setRemoteHost twice
        appender.setRemoteHost(firstHost);
        appender.setRemoteHost(secondHost);
        String actual = appender.getRemoteHost();
        // THEN – the second value overwrites the first one
        assertEquals(secondHost, actual, "The most recent call to setRemoteHost should overwrite any previous value");
    }
}