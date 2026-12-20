package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_getRemoteHost_Test {

    private TestSocketAppender appender;

    /**
     * Concrete subclass used only for testing the non‑abstract behaviour.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<String> {

        TestSocketAppender() {
            // The real AbstractSocketAppender has a constructor that expects factories.
            // The test harness supplies dummy factories that are sufficient for the
            // non‑network related tests.
            super(new QueueFactory(), new ObjectWriterFactory());
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // No transformation needed for the test
            return event -> event;
        }

        @Override
        protected void postProcessEvent(String event) {
            // No post‑processing needed for the test
        }

        @Override
        protected void append(String event) {
            // Not used in these tests
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage
        appender = new TestSocketAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to release any resources
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    void remoteHostIsNullByDefault() {
        // Given – a newly created appender (handled in @BeforeEach)
        // When
        String host = appender.getRemoteHost();
        // Then
        assertNull(host, "Remote host should be null before it is set");
    }

    @Test
    void setRemoteHost_thenGetRemoteHostReturnsSameValue() {
        // Given
        String expectedHost = "example.com";
        // When
        appender.setRemoteHost(expectedHost);
        String actualHost = appender.getRemoteHost();
        // Then
        assertEquals(expectedHost, actualHost, "getRemoteHost() should return the value previously set via setRemoteHost()");
    }

    /**
     * Verify that {@code getRemoteHost()} returns exactly the value supplied to
     * {@code setRemoteHost()}, even when the value is {@code null}, empty or only whitespace.
     */
    @ParameterizedTest
    @NullSource
    @EmptySource
    @ValueSource(strings = { "   ", "localhost", "192.168.1.1" })
    void setVariousRemoteHostValues_thenGetRemoteHostReturnsSame(String input) {
        // When
        appender.setRemoteHost(input);
        String result = appender.getRemoteHost();
        // Then
        assertEquals(input, result, "getRemoteHost() should echo the value set via setRemoteHost(), even for null/empty/whitespace");
    }

    /**
     * Ensure that starting the appender does not alter the stored remote host.
     */
    @Test
    void start_thenGetRemoteHostReturnsPreviouslySetValue() {
        // Given
        String host = "myserver.test";
        appender.setRemoteHost(host);
        // When
        // start may perform internal initialisation
        appender.start();
        String afterStart = appender.getRemoteHost();
        // Then
        assertEquals(host, afterStart, "Remote host must remain unchanged after start() is invoked");
    }

    /**
     * After the appender is stopped, the remote host value should still be accessible.
     */
    @Test
    void stop_thenGetRemoteHostReturnsPreviouslySetValue() {
        // Given
        String host = "stopped.host";
        appender.setRemoteHost(host);
        // ensure it is started before stopping
        appender.start();
        appender.stop();
        // When
        String afterStop = appender.getRemoteHost();
        // Then
        assertEquals(host, afterStop, "Remote host should still be readable after the appender has been stopped");
    }
}