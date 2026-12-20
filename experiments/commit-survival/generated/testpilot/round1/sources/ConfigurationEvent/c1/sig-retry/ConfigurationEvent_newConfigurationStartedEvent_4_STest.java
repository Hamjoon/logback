package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigurationEvent#newConfigurationStartedEvent(Object)}.
 *
 * This version uses reflection to access the internal state of {@link ConfigurationEvent}
 * so that it works with any implementation (enum‑based, record‑based, or with
 * package‑private accessor methods).
 */
public class ConfigurationEvent_newConfigurationStartedEvent_4_STest {

    @Test
    public void testNewConfigurationStartedEvent() throws Exception {
        // Arrange: create a mock payload that will be stored in the event
        Object payload = Mockito.mock(Object.class);

        // Act: invoke the static factory method
        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent(payload);

        // Assert: the event must be non‑null
        assertNotNull("The returned ConfigurationEvent should not be null", event);

        // --------------------------------------------------------------------
        // Use reflection to read the internal fields. This works regardless of
        // whether the class exposes public getters, package‑private getters or
        // is a Java record.
        // --------------------------------------------------------------------
        Class<?> clazz = event.getClass();

        // ---- data field ----------------------------------------------------
        Field dataField = clazz.getDeclaredField("data");
        dataField.setAccessible(true);
        Object dataValue = dataField.get(event);
        assertSame("Event data should be the same object that was supplied",
                payload, dataValue);

        // ---- type field ----------------------------------------------------
        Field typeField = clazz.getDeclaredField("type");
        typeField.setAccessible(true);
        Object typeValue = typeField.get(event);
        assertNotNull("Event type should not be null", typeValue);
        // The type is expected to be an enum constant named CONFIGURATION_STARTED
        String typeName = typeValue.toString(); // works for enums and records
        assertEquals("Event type should be CONFIGURATION_STARTED",
                "CONFIGURATION_STARTED", typeName);

        // ---- timestamp field ------------------------------------------------
        Field tsField = clazz.getDeclaredField("timestamp");
        tsField.setAccessible(true);
        Object tsObj = tsField.get(event);
        assertTrue("Timestamp should be a Long", tsObj instanceof Long);
        long timestamp = (Long) tsObj;
        assertTrue("Timestamp should be a positive number", timestamp > 0);
    }
}
