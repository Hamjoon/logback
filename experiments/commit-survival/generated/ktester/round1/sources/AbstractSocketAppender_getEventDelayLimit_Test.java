package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_getEventDelayLimit_Test {

    private TestSocketAppender appender;

    /**
     * Simple concrete implementation of the abstract class for testing purposes.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        TestSocketAppender(QueueFactory qf, ObjectWriterFactory owf) {
            super(qf, owf);
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Not needed for these tests
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // No post‑processing required for the test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // QueueFactory and ObjectWriterFactory have public no‑arg constructors,
        // they do not require any special configuration for this test.
        QueueFactory queueFactory = new QueueFactory();
        ObjectWriterFactory writerFactory = new ObjectWriterFactory();
        appender = new TestSocketAppender(queueFactory, writerFactory);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the instance; stop() is safe to call but not required for this test.
        if (appender != null) {
            appender.stop();
            appender = null;
        }
    }

    /**
     * Helper that obtains the value of the private static constant
     * {@code DEFAULT_EVENT_DELAY_TIMEOUT} from {@link AbstractSocketAppender}
     * using reflection. The constant is defined in the original source code
     * but is not public, therefore we need reflection to assert the exact default.
     */
    private static long getDefaultEventDelayTimeout() throws Exception {
        Field field = AbstractSocketAppender.class.getDeclaredField("DEFAULT_EVENT_DELAY_TIMEOUT");
        field.setAccessible(true);
        return field.getLong(null);
    }

    @Test
    void defaultEventDelayLimitShouldBeNonNull() {
        // The appender is freshly constructed; the default Duration should be present.
        Duration delay = appender.getEventDelayLimit();
        assertNotNull(delay, "Default eventDelayLimit must not be null");
    }

    @Test
    void setEventDelayLimitShouldReturnConfiguredValue() {
        // Arrange: create a custom Duration (e.g., 5 seconds)
        // milliseconds
        Duration customDelay = new Duration(5000L);
        // Act: set the new limit
        appender.setEventDelayLimit(customDelay);
        // Assert: getter returns the same instance/value
        assertEquals(customDelay, appender.getEventDelayLimit(), "Getter should return the Duration that was set via setEventDelayLimit");
    }

    @Test
    void defaultEventDelayLimitShouldMatchConstant() throws Exception {
        // The appender is freshly constructed; the default Duration should be based on the constant.
        Duration actual = appender.getEventDelayLimit();
        assertNotNull(actual, "Default eventDelayLimit must not be null");
        long expectedMillis = getDefaultEventDelayTimeout();
        assertEquals(expectedMillis, actual.getMilliseconds(), "Default eventDelayLimit must equal DEFAULT_EVENT_DELAY_TIMEOUT milliseconds");
    }

    @Test
    void setEventDelayLimitToNullShouldResultInNullGetter() {
        // Act: explicitly clear the limit
        appender.setEventDelayLimit(null);
        // Assert: the getter now returns null
        assertNull(appender.getEventDelayLimit(), "When setEventDelayLimit(null) is called, getEventDelayLimit() should return null");
    }
}
