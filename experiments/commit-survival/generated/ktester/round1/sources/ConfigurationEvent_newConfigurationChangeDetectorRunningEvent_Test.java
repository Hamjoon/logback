package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Date;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigurationEvent_newConfigurationChangeDetectorRunningEvent_Test {

    private static final String SAMPLE_DATA = "sample-data";

    /**
     * Supplies the test data for {@link #shouldCreateChangeDetectorRunningEvent(Object, ConfigurationEvent.EventType, Object)}.
     *
     * @return a stream of arguments representing each test case
     */
    static Stream<Arguments> provideChangeDetectorRunningEventData() {
        return Stream.of(// case: null data
        Arguments.of(null, ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING, null), // case: simple non‑empty string
        Arguments.of("simpleString", ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING, "simpleString"), // case: empty string
        Arguments.of("", ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING, ""), // case: Integer wrapper
        Arguments.of(Integer.valueOf(123), ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING, Integer.valueOf(123)), // case: java.util.Date representing the epoch (0L)
        Arguments.of(new Date(0L), ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING, new Date(0L)));
    }

    @Test
    void shouldCreateEventWithCorrectTypeAndData() {
        // given
        Object data = SAMPLE_DATA;
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(data);
        // then
        assertNotNull(event, "The created ConfigurationEvent should not be null");
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING, event.getEventType(), "Event type should be CHANGE_DETECTOR_RUNNING");
        assertEquals(data, event.getData(), "Event data should be the same object that was passed in");
    }

    @Test
    void shouldHandleNullDataGracefully() {
        // given
        Object data = null;
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(data);
        // then
        assertNotNull(event, "The created ConfigurationEvent should not be null even when data is null");
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING, event.getEventType(), "Event type should still be CHANGE_DETECTOR_RUNNING");
        assertNull(event.getData(), "Event data should be null when null was passed in");
    }

    /**
     * Parameterised test that iterates over all JSON‑defined cases for the
     * {@code newConfigurationChangeDetectorRunningEvent} factory method.
     *
     * @param inputData      the payload passed to the factory method
     * @param expectedType   the expected {@link ConfigurationEvent.EventType}
     * @param expectedData   the expected data stored inside the event
     */
    @ParameterizedTest(name = "[{index}] data={0}")
    @MethodSource("provideChangeDetectorRunningEventData")
    void shouldCreateChangeDetectorRunningEvent(Object inputData, ConfigurationEvent.EventType expectedType, Object expectedData) {
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(inputData);
        // then
        assertNotNull(event, "The created ConfigurationEvent should not be null");
        assertInstanceOf(ConfigurationEvent.class, event, "The returned object must be an instance of ConfigurationEvent");
        assertEquals(expectedType, event.getEventType(), "Event type should be CHANGE_DETECTOR_RUNNING");
        assertEquals(expectedData, event.getData(), "Event data should match the supplied payload");
    }
}
