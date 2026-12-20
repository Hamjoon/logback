package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ConfigurationEvent_newConfigurationEndedWithXMLParsingErrorsEvent_Test {

    /**
     * Sample payload used as the {@code data} argument for the factory method.
     */
    private Object sampleData;

    /**
     * Simple POJO used to verify that user‑defined objects are propagated
     * without any transformation.
     */
    private static final class CustomData {

        private final String value;

        CustomData(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "CustomData[value=" + value + "]";
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomData))
                return false;
            CustomData that = (CustomData) o;
            return value.equals(that.value);
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh payload before each test to avoid accidental sharing.
        sampleData = new StringBuilder("sample-payload");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up references – not strictly necessary but keeps the pattern consistent.
        sampleData = null;
    }

    /**
     * Provides a stream of arguments where each argument consists of:
     * <ul>
     *   <li>the data object to pass to the factory method,</li>
     *   <li>a human‑readable description (used only for test reporting).</li>
     * </ul>
     */
    private static Stream<Arguments> provideDataForConfigurationEndedWithXMLParsingErrorsEvent() {
        return Stream.of(arguments("simple string", "a non‑null String"), arguments(null, "null payload"), arguments(new Date(0L), "java.util.Date instance"), arguments(Integer.valueOf(42), "Integer wrapper"), arguments("", "empty String"), arguments(new int[] { 1, 2, 3 }, "primitive int array"), arguments(Collections.emptyList(), "empty List"), arguments(new CustomData("test"), "user‑defined CustomData instance"), arguments(Boolean.TRUE, "Boolean.TRUE"), arguments(new BigDecimal("12345.6789"), "BigDecimal instance"));
    }

    @Test
    void newConfigurationEndedWithXMLParsingErrorsEvent_shouldCreateEventWithCorrectTypeAndData() {
        // GIVEN
        // (sampleData is already prepared in @BeforeEach)
        // WHEN
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(sampleData);
        // THEN
        assertNotNull(event, "Factory method must not return null");
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS, event.getEventType(), "Event type should be CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS");
        assertSame(sampleData, event.getData(), "The data object supplied to the factory must be stored unchanged");
    }

    @Test
    void newConfigurationEndedWithXMLParsingErrorsEvent_shouldReturnDistinctInstancesOnEachCall() {
        // GIVEN
        // (sampleData is already prepared)
        // WHEN
        ConfigurationEvent first = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(sampleData);
        ConfigurationEvent second = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(sampleData);
        // THEN
        assertNotSame(first, second, "Each invocation should produce a new ConfigurationEvent instance");
        // Both events must still carry the same payload and type.
        assertEquals(first.getEventType(), second.getEventType(), "Both events must have the same EventType");
        assertSame(first.getData(), second.getData(), "Both events must reference the same data object");
    }

    @Test
    void toString_shouldContainEventTypeAndData() {
        // GIVEN
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(sampleData);
        // WHEN
        String representation = event.toString();
        // THEN
        assertNotNull(representation, "toString() must not return null");
        assertTrue(representation.contains(ConfigurationEvent.EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS.name()), "String representation should contain the enum name");
        assertTrue(representation.contains(sampleData.toString()), "String representation should contain the data object's toString()");
    }

    @ParameterizedTest(name = "[{index}] data = {1}")
    @MethodSource("provideDataForConfigurationEndedWithXMLParsingErrorsEvent")
    void newConfigurationEndedWithXMLParsingErrorsEvent_variousData(Object data, String description) {
        // WHEN
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(data);
        // THEN
        assertNotNull(event, "Factory method must not return null for " + description);
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS, event.getEventType(), "Event type must be CONFIGURATION_ENDED_WITH_XML_PARSING_ERRORS for " + description);
        // Verify that the payload is stored unchanged.
        if (data instanceof int[]) {
            // Primitive arrays cannot be compared with assertSame – we compare contents.
            assertTrue(event.getData() instanceof int[], "Stored data should also be an int[]");
            assertArrayEquals((int[]) data, (int[]) event.getData(), "int[] payload must be stored unchanged for " + description);
        } else {
            // For all other reference types we expect reference equality (including null).
            assertSame(data, event.getData(), "Payload reference must be unchanged for " + description);
        }
    }
}
