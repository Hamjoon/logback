package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_setPort_Test {

    private TestSocketAppender appender;

    /**
     * Concrete implementation of the abstract class for testing purposes.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<String> {

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // Simple identity transformer – not used in the setPort tests.
            return event -> event;
        }

        @Override
        protected void postProcessEvent(String event) {
            // No‑op – not needed for these tests.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The protected no‑arg constructor delegates to the package‑private one,
        // which in turn creates the default QueueFactory and ObjectWriterFactory.
        appender = new TestSocketAppender();
        // Starting the appender is not required for testing setPort, but we
        // ensure a clean lifecycle.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to release any
        // background threads or resources it may have allocated.
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    void setPortShouldUpdatePortField() {
        // given
        int expectedPort = 12345;
        // when
        appender.setPort(expectedPort);
        // then
        assertEquals(expectedPort, appender.getPort(), "The port set via setPort(int) should be returned by getPort()");
    }

    @Test
    void setPortWithDefaultConstantShouldWork() {
        // given
        int expectedPort = AbstractSocketAppender.DEFAULT_PORT;
        // when
        appender.setPort(expectedPort);
        // then
        assertEquals(expectedPort, appender.getPort(), "Setting the port to the default constant should be reflected by getPort()");
    }

    @ParameterizedTest(name = "[{index}] setPort({0}) → getPort() = {0}")
    @CsvSource({ // edge case: zero
    "0", // negative value, no validation expected
    "-1", // Integer.MAX_VALUE
    "2147483647", // Integer.MIN_VALUE
    "-2147483648", // highest valid TCP/UDP port
    "65535", // just above the valid range
    "65536", // lowest positive non‑zero value
    "1", // large out‑of‑range number
    "999999" })
    void setPortShouldStoreVariousValues(int port) {
        // when
        appender.setPort(port);
        // then
        assertEquals(port, appender.getPort(), "setPort(" + port + ") should be reflected by getPort()");
    }

    @Test
    void setPortBeforeStartThenLifecycleCallsPersistValue() {
        // Stop the appender that was started in @BeforeEach
        appender.stop();
        // setPort before start
        int port = 123;
        appender.setPort(port);
        // start and then stop again
        appender.start();
        appender.stop();
        // verify the value persisted through the whole lifecycle
        assertEquals(port, appender.getPort(), "Port set before start should persist after start() and stop()");
    }

    @Test
    void setPortAfterStartIsImmediatelyVisible() {
        // appender is already started by @BeforeEach
        int port = 4000;
        appender.setPort(port);
        // no further actions – just verify getter
        assertEquals(port, appender.getPort(), "Port set after start() should be immediately visible");
    }

    @Test
    void setPortAfterStopPersists() {
        // stop the appender first
        appender.stop();
        int port = 5000;
        appender.setPort(port);
        // getter should return the newly set value even though the appender is stopped
        assertEquals(port, appender.getPort(), "Port set after stop() should persist and be retrievable");
    }

    @Test
    void setPortTwiceWithDifferentValues_LastOneWins() {
        appender.setPort(1111);
        // overwrite
        appender.setPort(2222);
        assertEquals(2222, appender.getPort(), "The last call to setPort should overwrite the previous value");
    }

    @Test
    void setPortTwiceWithSameValue_NoSideEffect() {
        appender.setPort(3333);
        // same value again
        appender.setPort(3333);
        assertEquals(3333, appender.getPort(), "Setting the same port value twice should leave the stored value unchanged");
    }
}