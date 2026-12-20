package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.util.function.Supplier;

@ExtendWith(MockitoExtension.class)
class ConfigurationEvent_getData_Test {

    /**
     * The {@link ConfigurationEvent} instance under test.
     */
    private ConfigurationEvent event;

    /**
     * Sample payload used for the {@code data} field.
     */
    private Object sampleData;

    /**
     * Simple POJO used to verify that user‑defined objects are returned
     * by reference (no cloning) from {@link ConfigurationEvent#getData()}.
     */
    private static final class CustomPayload {

        private final String id;

        private final int count;

        CustomPayload(String id, int count) {
            this.id = id;
            this.count = count;
        }

        // getters (not strictly required for the test but useful for debugging)
        String getId() {
            return id;
        }

        int getCount() {
            return count;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomPayload))
                return false;
            CustomPayload that = (CustomPayload) o;
            return count == that.count && Objects.equals(id, that.id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, count);
        }

        @Override
        public String toString() {
            return "CustomPayload{id='" + id + "', count=" + count + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a simple, non‑null payload.
        sampleData = "sample-data";
        // Use one of the public factory methods to create the event.
        // The exact event type is not important for the getData() contract.
        event = ConfigurationEvent.newConfigurationChangeDetectedEvent(sampleData);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help garbage collection (optional).
        event = null;
        sampleData = null;
    }

    /**
     * Provides a stream of arguments where each argument consists of:
     * <ul>
     *   <li>a {@link Supplier} that creates a {@link ConfigurationEvent} using a specific factory method,</li>
     *   <li>the payload object that was supplied to the factory (may be {@code null}),</li>
     *   <li>a textual description for readability.</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> dataProvider() {
        // Simple immutable objects
        String simpleString = "simpleString";
        Integer intPayload = Integer.valueOf(42);
        Boolean boolPayload = Boolean.TRUE;
        Double doublePayload = Double.valueOf(3.1415);
        // Mutable collection
        List<String> mutableList = new ArrayList<>(Arrays.asList("a", "b"));
        // Empty immutable collection
        List<String> emptyList = Collections.emptyList();
        // Unmodifiable list
        List<String> unmodifiable = Collections.unmodifiableList(Arrays.asList("x", "y"));
        // Map payload
        Map<String, Integer> mapPayload = Map.of("k1", 1, "k2", 2);
        // Custom user‑defined payload
        CustomPayload custom = new CustomPayload("id-123", 7);
        return Stream.of(// Group: ConfigurationEvent.getData()
        arguments((Supplier<ConfigurationEvent>) () -> ConfigurationEvent.newConfigurationStartedEvent(null), null, "null payload for newConfigurationStartedEvent"), arguments((Supplier<ConfigurationEvent>) () -> ConfigurationEvent.newConfigurationChangeDetectedEvent(simpleString), simpleString, "String payload for newConfigurationChangeDetectedEvent"), arguments((Supplier<ConfigurationEvent>) () -> ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(intPayload), intPayload, "Integer payload for newConfigurationEndedSuccessfullyEvent"), arguments((Supplier<ConfigurationEvent>) () -> ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(mutableList), mutableList, "Mutable List payload for newConfigurationEndedWithXMLParsingErrorsEvent"), // Group: ConfigurationEvent.getData() - additional scenarios
        arguments((Supplier<ConfigurationEvent>) () -> ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(boolPayload), boolPayload, "Boolean payload for newConfigurationChangeDetectorRegisteredEvent"), arguments((Supplier<ConfigurationEvent>) () -> ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(doublePayload), doublePayload, "Double payload for newConfigurationChangeDetectorRunningEvent"), arguments((Supplier<ConfigurationEvent>) () -> ConfigurationEvent.newConfigurationEndedSuccessfullyEvent(custom), custom, "CustomPayload instance for newConfigurationEndedSuccessfullyEvent"), arguments((Supplier<ConfigurationEvent>) () -> ConfigurationEvent.newConfigurationEndedWithXMLParsingErrorsEvent(emptyList), emptyList, "Empty immutable List for newConfigurationEndedWithXMLParsingErrorsEvent"), arguments((Supplier<ConfigurationEvent>) () -> ConfigurationEvent.newConfigurationStartedEvent(unmodifiable), unmodifiable, "Unmodifiable List for newConfigurationStartedEvent"), arguments((Supplier<ConfigurationEvent>) () -> ConfigurationEvent.newConfigurationChangeDetectedEvent(mapPayload), mapPayload, "Map payload for newConfigurationChangeDetectedEvent"), arguments((Supplier<ConfigurationEvent>) () -> ConfigurationEvent.newConfigurationChangeDetectorRegisteredEvent(null), null, "null payload for newConfigurationChangeDetectorRegisteredEvent"), arguments((Supplier<ConfigurationEvent>) () -> ConfigurationEvent.newConfigurationChangeDetectorRunningEvent(null), null, "null payload for newConfigurationChangeDetectorRunningEvent"));
    }

    @Test
    void getData_returnsTheObjectProvidedAtConstruction() {
        // GIVEN – set up in @BeforeEach
        // WHEN
        Object returned = event.getData();
        // THEN
        assertSame(sampleData, returned, "ConfigurationEvent#getData() should return the exact object supplied to the factory method");
    }

    @Test
    void getData_returnsNullWhenEventWasCreatedWithNullData() {
        // GIVEN
        ConfigurationEvent nullDataEvent = ConfigurationEvent.newConfigurationChangeDetectedEvent(null);
        // WHEN
        Object returned = nullDataEvent.getData();
        // THEN
        assertNull(returned, "ConfigurationEvent#getData() should return null when the event was created with null data");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("dataProvider")
    void getData_returnsExactPayloadProvidedAtConstruction(Supplier<ConfigurationEvent> eventSupplier, Object expectedPayload, String description) {
        // GIVEN – event created by the supplied factory method
        ConfigurationEvent ev = eventSupplier.get();
        // WHEN
        Object actual = ev.getData();
        // THEN – reference equality (or null) must be preserved
        assertSame(expectedPayload, actual, () -> "Expected getData() to return the exact payload (" + description + ")");
    }

    @Test
    void getData_onNullReference_throwsNullPointerException() {
        // GIVEN
        ConfigurationEvent nullEvent = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> nullEvent.getData(), "Calling getData() on a null ConfigurationEvent reference should throw NullPointerException");
    }
}