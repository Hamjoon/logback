package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Array;
import java.util.Date;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;

// No mocks are needed but kept for consistency with template
@ExtendWith(MockitoExtension.class)
class ConfigurationEvent_newConfigurationChangeDetectedEvent_Test {

    /**
     * Minimal stub representing a user‑defined configuration object.
     */
    static class MyConfig {

        private final String identifier;

        MyConfig(String identifier) {
            this.identifier = identifier;
        }

        String getIdentifier() {
            return identifier;
        }
    }

    /**
     * Supplies the test data for {@link #newConfigurationChangeDetectedEvent_variousInputs}.
     */
    static Stream<Arguments> provideDataForChangeDetected() {
        return Stream.of(// null data
        Arguments.of(null, (Consumer<ConfigurationEvent>) event -> {
            assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTED, event.getEventType(), "Event type must be CHANGE_DETECTED");
            assertNull(event.getData(), "Data should be null when null is supplied");
        }, "When the data argument is null, the event type is CHANGE_DETECTED and data is null"), // simple String
        Arguments.of("simple string", (Consumer<ConfigurationEvent>) event -> {
            assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTED, event.getEventType());
            assertTrue(event.getData() instanceof String, "Data should be a String");
            assertEquals("simple string", event.getData());
        }, "Passing a regular String should be stored unchanged"), // java.util.Date instance
        Arguments.of(new Date(0L), (Consumer<ConfigurationEvent>) event -> {
            assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTED, event.getEventType());
            assertTrue(event.getData() instanceof Date, "Data should be a Date");
            Date d = (Date) event.getData();
            assertEquals(0L, d.getTime(), "Date timestamp must match the supplied value");
        }, "When a Date is supplied, the event keeps the same instance and timestamp"), // Integer wrapper
        Arguments.of(Integer.valueOf(42), (Consumer<ConfigurationEvent>) event -> {
            assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTED, event.getEventType());
            assertTrue(event.getData() instanceof Integer, "Data should be an Integer");
            assertEquals(42, ((Integer) event.getData()).intValue());
        }, "Passing an Integer wrapper should be stored unchanged"), // primitive int array
        Arguments.of(new int[] { 1, 2, 3 }, (Consumer<ConfigurationEvent>) event -> {
            assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTED, event.getEventType());
            assertTrue(event.getData() instanceof int[], "Data should be an int[]");
            assertEquals(3, Array.getLength(event.getData()), "Array length must be 3");
            int[] arr = (int[]) event.getData();
            assertArrayEquals(new int[] { 1, 2, 3 }, arr);
        }, // verify content as well
        "Supplying a primitive int array should be kept as‑is"), // List instance
        Arguments.of(List.of("a", "b"), (Consumer<ConfigurationEvent>) event -> {
            assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTED, event.getEventType());
            assertTrue(event.getData() instanceof List, "Data should be a List");
            List<?> list = (List<?>) event.getData();
            assertEquals(2, list.size(), "List size must be 2");
            assertEquals(List.of("a", "b"), list);
        }, "A List instance should be stored unchanged with correct size"), // User‑defined MyConfig object
        Arguments.of(new MyConfig("cfg-123"), (Consumer<ConfigurationEvent>) event -> {
            assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTED, event.getEventType());
            assertTrue(event.getData() instanceof MyConfig, "Data should be a MyConfig");
            MyConfig cfg = (MyConfig) event.getData();
            assertEquals("cfg-123", cfg.getIdentifier(), "Identifier must match the supplied value");
        }, "When a user‑defined MyConfig is passed, the event preserves the object"));
    }

    @Test
    void newConfigurationChangeDetectedEvent_returnsEventWithCorrectTypeAndData() {
        // given
        Object expectedData = new Object();
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectedEvent(expectedData);
        // then
        assertNotNull(event, "Factory method should not return null");
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTED, event.getEventType(), "Event type must be CHANGE_DETECTED");
        assertSame(expectedData, event.getData(), "Event data must be the same instance that was supplied");
    }

    @Test
    void newConfigurationChangeDetectedEvent_handlesNullData() {
        // given
        Object expectedData = null;
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectedEvent(expectedData);
        // then
        assertNotNull(event, "Factory method should not return null even when data is null");
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTED, event.getEventType(), "Event type must be CHANGE_DETECTED");
        assertNull(event.getData(), "Event data should be null when null is supplied");
    }

    /**
     * Parameterised test that runs the factory method with a variety of data
     * objects and validates the resulting {@link ConfigurationEvent}.
     *
     * Each {@link Arguments} entry supplies:
     * <ul>
     *   <li>the data object to pass to the factory method</li>
     *   <li>a {@link Consumer} that performs assertions on the returned event</li>
     *   <li>a description used only for readability in the test report</li>
     * </ul>
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("provideDataForChangeDetected")
    void newConfigurationChangeDetectedEvent_variousInputs(Object data, Consumer<ConfigurationEvent> verifier, String description) {
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationChangeDetectedEvent(data);
        // then
        assertNotNull(event, "Factory method must never return null");
        // delegate the rest of the assertions to the supplied verifier
        verifier.accept(event);
    }

    /**
     * Verifies that two separate calls with the same data reference produce
     * distinct {@link ConfigurationEvent} instances while the contained data
     * reference remains identical.
     */
    @Test
    void newConfigurationChangeDetectedEvent_sameDataReferenceDistinctEvents() {
        // given
        Object sharedObject = new Object();
        // when
        ConfigurationEvent event1 = ConfigurationEvent.newConfigurationChangeDetectedEvent(sharedObject);
        ConfigurationEvent event2 = ConfigurationEvent.newConfigurationChangeDetectedEvent(sharedObject);
        // then
        assertNotNull(event1);
        assertNotNull(event2);
        assertNotSame(event1, event2, "Factory should create distinct ConfigurationEvent instances");
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTED, event1.getEventType(), "First event must have type CHANGE_DETECTED");
        assertEquals(ConfigurationEvent.EventType.CHANGE_DETECTED, event2.getEventType(), "Second event must have type CHANGE_DETECTED");
        // data reference equality
        assertSame(sharedObject, event1.getData(), "First event must contain the original data reference");
        assertSame(sharedObject, event2.getData(), "Second event must contain the original data reference");
    }
}