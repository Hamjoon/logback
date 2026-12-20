package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.Date;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigurationEvent_newConfigurationChangeDetectorRunningEvent_Test {

    private static Stream<Arguments> nonNullDataProvider() {
        return Stream.of(// String case
        Arguments.of("sampleString"), // Integer case
        Arguments.of(Integer.valueOf(42)), // Date case (epoch)
        Arguments.of(new Date(0L)));
    }

    private static Stream<Arguments> objectIdentityProvider() {
        return Stream.of(// mutable collection case
        Arguments.of(new ArrayList<>()));
    }

    @Test
    void shouldCreateEventWithRunningTypeAndProvidedData() {
        // given
        String expectedData = "sample data";
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(expectedData);
        // then
        assertNotNull(event, "The factory method should never return null");
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING, event.getEventType(), "Event type must be CHANGE_DETECTOR_RUNNING");
        assertEquals(expectedData, event.getData(), "Event data must be the object passed to the factory method");
    }

    @Test
    void shouldHandleNullDataGracefully() {
        // given
        Object expectedData = null;
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(expectedData);
        // then
        assertNotNull(event, "The factory method should never return null even when data is null");
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING, event.getEventType(), "Event type must be CHANGE_DETECTOR_RUNNING");
        assertNull(event.getData(), "Event data should be null when null is passed to the factory method");
    }

    /**
     * Group: newConfigurationChangeDetectorRunningEvent - non‑null data
     *
     * Verifies that for typical non‑null objects the factory method returns a
     * {@link ConfigurationEvent} with the correct {@link ConfigurationEvent.EventType}
     * and that the data stored equals the supplied argument.
     */
    @ParameterizedTest(name = "[{index}] data={0}")
    @MethodSource("nonNullDataProvider")
    void shouldCreateEventWithRunningTypeAndProvidedNonNullData(Object inputData) {
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(inputData);
        // then
        assertNotNull(event, "Factory method must never return null");
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING, event.getEventType(), "Event type must be CHANGE_DETECTOR_RUNNING");
        assertEquals(inputData, event.getData(), "Event data must be equal to the object passed to the factory method");
    }

    /**
     * Group: newConfigurationChangeDetectorRunningEvent - object identity
     *
     * Checks that mutable objects (e.g., collections) are stored by reference
     * – the factory method must not clone or copy the argument.
     */
    @ParameterizedTest(name = "[{index}] data={0}")
    @MethodSource("objectIdentityProvider")
    void shouldPreserveObjectIdentity(Object mutableObject) {
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(mutableObject);
        // then
        assertNotNull(event, "Factory method must never return null");
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTOR_RUNNING, event.getEventType(), "Event type must be CHANGE_DETECTOR_RUNNING");
        assertSame(mutableObject, event.getData(), "The data reference returned by getData() must be the exact same instance supplied");
    }
}
