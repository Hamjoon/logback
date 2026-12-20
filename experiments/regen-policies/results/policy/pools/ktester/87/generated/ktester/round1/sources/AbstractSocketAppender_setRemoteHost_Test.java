package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_setRemoteHost_Test {

    private TestAppender appender;

    /**
     * Concrete test implementation of {@link AbstractSocketAppender}.
     */
    private static class TestAppender extends AbstractSocketAppender<String> {

        TestAppender(QueueFactory queueFactory, ObjectWriterFactory objectWriterFactory) {
            super(queueFactory, objectWriterFactory);
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // Not needed for the setRemoteHost tests.
            return null;
        }

        @Override
        protected void postProcessEvent(String event) {
            // No‑op for this test.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // QueueFactory and ObjectWriterFactory have public no‑arg constructors.
        QueueFactory queueFactory = new QueueFactory();
        ObjectWriterFactory writerFactory = new ObjectWriterFactory();
        appender = new TestAppender(queueFactory, writerFactory);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped and dereferenced after each test.
        if (appender != null) {
            appender.stop();
            appender = null;
        }
    }

    /**
     * Supplies the arguments for {@link #setRemoteHostVariousInputs(String, String)}.
     */
    private static Stream<Arguments> provideHostValues() {
        return Stream.of(// normal non‑empty host
        Arguments.of("localhost", "localhost"), // empty string host
        Arguments.of("", ""), // null host
        Arguments.of(null, null));
    }

    @Test
    void remoteHostIsNullBeforeSetting() {
        assertNull(appender.getRemoteHost(), "Remote host should be null before any call to setRemoteHost");
    }

    @Test
    void setRemoteHostAssignsValue() {
        String expectedHost = "logback.example.org";
        // given – the appender is freshly created (handled in @BeforeEach)
        // when
        appender.setRemoteHost(expectedHost);
        // then
        assertEquals(expectedHost, appender.getRemoteHost(), "Remote host should match the value supplied to setRemoteHost");
    }

    @Test
    void setRemoteHostAcceptsNull() {
        // when
        appender.setRemoteHost(null);
        // then
        assertNull(appender.getRemoteHost(), "Remote host should be null after setting it to null");
    }

    /**
     * Parameterized test that covers the first three JSON cases:
     * <ul>
     *   <li>normal host name ("localhost")</li>
     *   <li>empty string ("")</li>
     *   <li>null value</li>
     * </ul>
     * The expected value is exactly what was supplied to the setter.
     */
    @ParameterizedTest(name = "[{index}] setRemoteHost({0}) → expected getRemoteHost() = {1}")
    @MethodSource("provideHostValues")
    void setRemoteHostVariousInputs(String host, String expected) {
        // when
        appender.setRemoteHost(host);
        // then
        assertEquals(expected, appender.getRemoteHost(), "Remote host should match the value supplied to setRemoteHost");
    }

    /**
     * Verify that a second call to {@code setRemoteHost} overwrites the previous value.
     * This corresponds to the fourth JSON case.
     */
    @Test
    void setRemoteHostOverwritesPreviousValue() {
        // first call
        appender.setRemoteHost("firstHost");
        assertEquals("firstHost", appender.getRemoteHost(), "After first setRemoteHost call the value should be 'firstHost'");
        // second call – should replace the earlier value
        appender.setRemoteHost("secondHost");
        assertEquals("secondHost", appender.getRemoteHost(), "After second setRemoteHost call the value should be overwritten to 'secondHost'");
    }
}
