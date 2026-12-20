package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConfigurationEvent_newConfigurationEndedWithXMLParsingErrorsEvent_Test {

    /**
     * Provides a stream of arguments representing the different payloads that can be
     * passed to {@link ConfigurationEvent#newConfigurationEndedWithXMLParsingErrorsEvent(Object)}.
     *
     * <p>Each {@link Arguments} instance contains:
     * <ul>
     *   <li>the data object to supply to the factory method,</li>
     *   <li>the expected {@link ConfigurationEvent.EventType} (always the same for this method),</li>
     *   <li>the expected data reference stored inside the created event.</li>
     * </ul>
     * </p>
     */
    static Stream<Arguments> provideDataForConfigurationEndedWithXMLParsingErrorsEvent() {
        // Normal non‑null String
        String sampleString = "sampleString";
        // Integer payload
        Integer intPayload = 42;
        // Empty mutable collection
        ArrayList<Object> emptyList = new ArrayList<>();
        // Empty String
        String emptyString = "";
        return Stream.of(Arguments.of(sampleString, ConfigurationEvent.EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS, sampleString), Arguments.of(null, ConfigurationEvent.EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS, null), Arguments.of(intPayload, ConfigurationEvent.EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS, intPayload), Arguments.of(emptyList, ConfigurationEvent.EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS, emptyList), Arguments.of(emptyString, ConfigurationEvent.EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS, emptyString));
    }

    @Test
    @DisplayName("newConfigurationEndedWithXMLParsingErrorsEvent returns event with correct type and data")
    void testNewConfigurationEndedWithXMLParsingErrorsEvent_ReturnsCorrectEvent() {
        // given
        Object expectedData = new Object();
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(expectedData);
        // then
        assertNotNull(event, "The returned ConfigurationEvent should not be null");
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS, event.getEventType(), "Event type should be CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS");
        assertSame(expectedData, event.getData(), "Event data should be the same instance that was passed to the factory method");
    }

    @Test
    @DisplayName("newConfigurationEndedWithXMLParsingErrorsEvent handles null data")
    void testNewConfigurationEndedWithXMLParsingErrorsEvent_NullData() {
        // given
        Object expectedData = null;
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(expectedData);
        // then
        assertNotNull(event, "The returned ConfigurationEvent should not be null even when data is null");
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS, event.getEventType(), "Event type should still be CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS");
        assertNull(event.getData(), "Event data should be null when null is passed to the factory method");
    }

    @ParameterizedTest(name = "[{index}] data={0}")
    @MethodSource("provideDataForConfigurationEndedWithXMLParsingErrorsEvent")
    @DisplayName("newConfigurationEndedWithXMLParsingErrorsEvent creates correct event for various data payloads")
    void testNewConfigurationEndedWithXMLParsingErrorsEvent_VariousInputs(Object inputData, ConfigurationEvent.EventType expectedType, Object expectedData) {
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(inputData);
        // then
        assertNotNull(event, "Factory should never return null");
        assertEquals(expectedType, event.getEventType(), "Event type must be CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS");
        // For reference‑type payloads we want to ensure the same instance is stored.
        if (expectedData == null) {
            assertNull(event.getData(), "Data should be null when null is supplied");
        } else {
            assertSame(expectedData, event.getData(), "The stored data reference must be exactly the one supplied to the factory");
        }
    }
}