package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_getEventDelayLimit_Test {

    private TestSocketAppender appender;

    /**
     * Concrete subclass used only for testing the protected functionality.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // No transformation needed for these tests
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // No post‑processing needed for these tests
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the default (no‑arg) constructor which creates its own
        // QueueFactory and ObjectWriterFactory instances.
        appender = new TestSocketAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to release any
        // resources it might have allocated.
        if (appender != null) {
            appender.stop();
        }
    }

    private static Stream<Duration> multipleSetProvider() {
        return Stream.of(// 100 ms
        new Duration(100L), // 2 seconds
        new Duration(2_000L));
    }

    private static Stream<Duration> boundaryValuesProvider() {
        return Stream.of(// zero duration
        new Duration(0L), // negative duration
        new Duration(-1L));
    }

    @Test
    void defaultEventDelayLimitShouldBeInitialized() {
        // The default is set in the AbstractSocketAppender constructor.
        Duration delay = appender.getEventDelayLimit();
        assertNotNull(delay, "Default eventDelayLimit must not be null");
        // The exact default value is defined by DEFAULT_EVENT_DELAY_TIMEOUT.
        // We only verify that it is a positive duration.
        assertTrue(delay.getMilliseconds() > 0, "Default eventDelayLimit should be a positive duration");
    }

    @Test
    void setEventDelayLimitShouldUpdateGetter() {
        // Arrange
        // 12.345 seconds
        Duration newDelay = new Duration(12_345L);
        // Act
        appender.setEventDelayLimit(newDelay);
        Duration retrieved = appender.getEventDelayLimit();
        // Assert
        assertSame(newDelay, retrieved, "Getter should return the same Duration instance that was set");
    }

    @Test
    void defaultEventDelayLimitMatchesConstant() throws Exception {
        // Verify that the default duration equals the constant DEFAULT_EVENT_DELAY_TIMEOUT.
        Field constField = AbstractSocketAppender.class.getDeclaredField("DEFAULT_EVENT_DELAY_TIMEOUT");
        constField.setAccessible(true);
        int expectedMs = (int) constField.get(null);
        Duration actual = appender.getEventDelayLimit();
        assertEquals(expectedMs, actual.getMilliseconds(), "Default eventDelayLimit must match DEFAULT_EVENT_DELAY_TIMEOUT");
    }

    @Test
    void setEventDelayLimitNullShouldResultInNullGetter() {
        // Act
        appender.setEventDelayLimit(null);
        // Assert
        assertNull(appender.getEventDelayLimit(), "Getter must return null after setting null");
    }

    @ParameterizedTest(name = "{index}: set {0} ms → expect same instance")
    @MethodSource("multipleSetProvider")
    void multipleSetEventDelayLimit(Duration toSet) {
        // Act
        appender.setEventDelayLimit(toSet);
        Duration retrieved = appender.getEventDelayLimit();
        // Assert
        assertSame(toSet, retrieved, "After setting, getter must return the exact same Duration instance");
    }

    @Test
    void eventDelayLimitShouldSurviveStartStopLifecycle() {
        // Arrange
        // 3 seconds
        Duration limit = new Duration(3_000L);
        appender.setEventDelayLimit(limit);
        // Act
        // start may allocate resources
        appender.start();
        // stop should clean up but not modify the field
        appender.stop();
        // Assert
        assertSame(limit, appender.getEventDelayLimit(), "Lifecycle methods must not alter the eventDelayLimit field");
    }

    @ParameterizedTest(name = "{index}: set {0} ms → expect same")
    @MethodSource("boundaryValuesProvider")
    void zeroAndNegativeEventDelayLimit(Duration boundary) {
        // Act
        appender.setEventDelayLimit(boundary);
        Duration retrieved = appender.getEventDelayLimit();
        // Assert
        assertSame(boundary, retrieved, "Getter must return the exact Duration that was set, even for boundary values");
    }

    @Test
    void eventDelayLimitIdentityPreservation() {
        // Arrange
        // 5 seconds
        Duration limit = new Duration(5_000L);
        // Act
        appender.setEventDelayLimit(limit);
        Duration retrieved = appender.getEventDelayLimit();
        // Assert
        assertSame(limit, retrieved, "Getter must return the same object reference that was set");
    }
}
