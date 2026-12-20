package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ConfigurationEvent_newConfigurationStartedEvent_Test {

    /**
     * Provides a stream of arguments for {@link #newConfigurationStartedEvent_shouldCreateEventWithCorrectTypeAndData}.
     *
     * <p>Covers a String, an Integer (cached value), and an arbitrary Object instance.</p>
     */
    private static Stream<Arguments> nonNullPayloadProvider() {
        String stringPayload = "sampleString";
        // Integer.valueOf caches small values, reference equality holds
        Integer integerPayload = 42;
        Object objectPayload = new Object();
        return Stream.of(Arguments.of("Non‑null String payload", stringPayload), Arguments.of("Non‑null Integer payload", integerPayload), Arguments.of("Arbitrary Object payload", objectPayload));
    }

    @Test
    void newConfigurationStartedEvent_shouldCreateEventWithCorrectTypeAndData() {
        // given
        String expectedData = "sample-data";
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent(expectedData);
        // then
        assertNotNull(event, "The factory method should never return null");
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_STARTED, event.getEventType(), "Event type must be CONFIGURATION_STARTED");
        assertSame(expectedData, event.getData(), "The data object should be the same instance that was passed in");
    }

    @Test
    void newConfigurationStartedEvent_shouldHandleNullDataGracefully() {
        // given
        Object expectedData = null;
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent(expectedData);
        // then
        assertNotNull(event, "The factory method should never return null even when data is null");
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_STARTED, event.getEventType(), "Event type must be CONFIGURATION_STARTED");
        assertNull(event.getData(), "Data should be null when a null argument is supplied");
    }
}