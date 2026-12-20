package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.Serializable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class AbstractSocketAppender_setRemoteHost_Test {

    /**
     * Concrete instance of the abstract class under test.
     */
    private AbstractSocketAppender<Serializable> appender;

    @BeforeEach
    void setupBeforeEach() {
        /*
         * The protected constructor of {@link AbstractSocketAppender} is accessible
         * because this test resides in the same package. The concrete subclass
         * supplies trivial implementations for the abstract methods.
         */
        appender = new AbstractSocketAppender<Serializable>(new QueueFactory(), new ObjectWriterFactory()) {

            @Override
            protected PreSerializationTransformer<Serializable> getPST() {
                // Identity transformer – sufficient for the test.
                return event -> event;
            }

            @Override
            protected void postProcessEvent(Serializable event) {
                // No post‑processing required for this test.
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to release any resources.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Supplies test arguments for {@link #setRemoteHost_assignsValueCorrectly(String, String)}.
     *
     * @return a stream of {@link Arguments} containing the host to set and the expected
     *         value returned by {@code getRemoteHost}
     */
    static Stream<Arguments> remoteHostProvider() {
        return Stream.of(// Typical non‑empty hostname
        Arguments.of("logback.example.com", "logback.example.com"), // Empty string – should be stored unchanged
        Arguments.of("", ""), // Null – the field is allowed to be null
        Arguments.of(null, null));
    }

    @ParameterizedTest
    @MethodSource("remoteHostProvider")
    void setRemoteHost_assignsValueCorrectly(String host, String expected) {
        // WHEN
        appender.setRemoteHost(host);
        // THEN
        if (expected == null) {
            assertNull(appender.getRemoteHost(), "When null is set, getRemoteHost() should return null");
        } else {
            assertEquals(expected, appender.getRemoteHost(), "The remote host set via setRemoteHost should be returned unchanged by getRemoteHost");
        }
    }
}
