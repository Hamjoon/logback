package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Stream;
import java.time.DayOfWeek;

@ExtendWith(MockitoExtension.class)
class ConfigurationEvent_newConfigurationEndedEvent_Test {

    /**
     * Simple POJO used in one of the test cases to verify that custom objects are stored unchanged.
     */
    private static class MyData {

        private final String id;

        private final int value;

        MyData(String id, int value) {
            this.id = id;
            this.value = value;
        }

        // Getters (optional, not used in assertions)
        public String getId() {
            return id;
        }

        public int getValue() {
            return value;
        }

        @Override
        public String toString() {
            return "MyData{id='" + id + "', value=" + value + '}';
        }
    }

    /**
     * Supplies a stream of arguments representing the different {@code data} values
     * described in the test‑case JSON.
     */
    private static Stream<Arguments> provideDataForConfigurationEndedEvent() {
        return Stream.of(// 1. non‑null String
        Arguments.of("sampleString"), // 2. Integer
        Arguments.of(12345), // 3. null
        Arguments.of((Object) null), // 4. Date representing epoch
        Arguments.of(new Date(0L)), // 5. Boolean true (autoboxed)
        Arguments.of(true), // 6. Double.NaN
        Arguments.of(Double.NaN), // 7. int array
        Arguments.of(new int[] { 1, 2, 3 }), // 8. Immutable singleton list
        Arguments.of(Collections.singletonList("elem")), // 9. Enum constant
        Arguments.of(DayOfWeek.MONDAY), // 10. User‑defined POJO
        Arguments.of(new MyData("id-123", 42)), // 11. Mutable StringBuilder
        Arguments.of(new StringBuilder("base")));
    }

    @Test
    void newConfigurationEndedEvent_returnsEventWithCorrectTypeAndData() {
        // given
        Object expectedData = new Object();
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedEvent(expectedData);
        // then
        assertNotNull(event, "The returned ConfigurationEvent should not be null");
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED, event.getEventType(), "Event type should be CONFIGURATION_ENDED");
        assertSame(expectedData, event.getData(), "The data stored in the event should be the same instance passed to the factory method");
    }

    /**
     * Parameterized test that iterates over all supplied data values.
     *
     * <p>For each input we verify:</p>
     * <ul>
     *   <li>The returned {@link ConfigurationEvent} is not {@code null}.</li>
     *   <li>The {@link ConfigurationEvent#getEventType()} equals {@code CONFIGURATION_ENDED}.</li>
     *   <li>The {@code data} stored in the event is exactly the same instance that was passed
     *       to the factory method (reference equality), except for special cases
     *       (e.g., {@code Double.NaN} and mutable {@code StringBuilder}).</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: data = {0}")
    @MethodSource("provideDataForConfigurationEndedEvent")
    void newConfigurationEndedEvent_variousData(Object data) {
        // when
        ConfigurationEvent event = ConfigurationEvent.newConfigurationEndedEvent(data);
        // then – basic checks common to all cases
        assertNotNull(event, "The returned ConfigurationEvent should not be null");
        assertEquals(ConfigurationEvent.EventType.CONFIGURATION_ENDED, event.getEventType(), "Event type should be CONFIGURATION_ENDED");
        // then – data‑specific verification
        if (data == null) {
            assertNull(event.getData(), "Data should be null when null is supplied");
        } else if (data instanceof Double && ((Double) data).isNaN()) {
            // NaN is a special floating‑point value; use Double.isNaN for comparison
            assertTrue(event.getData() instanceof Double, "Stored data should be a Double");
            assertTrue(Double.isNaN((Double) event.getData()), "Stored Double should be NaN");
        } else if (data instanceof StringBuilder) {
            // Verify that the event holds the same mutable reference
            StringBuilder sb = (StringBuilder) data;
            sb.append("-mod");
            assertSame(sb, event.getData(), "StringBuilder reference should be stored unchanged");
            assertEquals("base-mod", ((StringBuilder) event.getData()).toString(), "Mutations to the original StringBuilder must be visible via the event");
        } else {
            // For all other objects we expect reference equality
            assertSame(data, event.getData(), "The data stored in the event should be the same instance passed to the factory method");
        }
    }
}
