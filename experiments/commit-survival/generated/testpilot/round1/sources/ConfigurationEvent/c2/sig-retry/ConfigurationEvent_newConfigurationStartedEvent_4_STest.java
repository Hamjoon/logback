package ch.qos.logback.core.spi;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ConfigurationEvent_newConfigurationStartedEvent_4_STest {

    @Test
    public void testNewConfigurationStartedEvent() throws Exception {
        // Arrange: create a distinct data object
        Object data = new Object();

        // Act: capture time before and after the factory call
        long before = System.currentTimeMillis();
        ConfigurationEvent event = ConfigurationEvent.newConfigurationStartedEvent(data);
        long after = System.currentTimeMillis();

        // Assert: the event is not null
        assertNotNull(event);

        // -----------------------------------------------------------------
        // The original test relied on getType() and the nested enum Type.
        // In the version of Logback used for this kata those members are
        // not public (or do not exist).  We therefore obtain the information
        // via reflection, falling back to a public field if the accessor
        // method is missing.
        // -----------------------------------------------------------------

        // ---- obtain the event type (enum constant) --------------------
        Object type = null;
        try {
            // try the accessor method first
            Method getTypeMethod = ConfigurationEvent.class.getMethod("getType");
            type = getTypeMethod.invoke(event);
        } catch (NoSuchMethodException ignored) {
            // fallback to a public field named "type"
            Field typeField = ConfigurationEvent.class.getField("type");
            type = typeField.get(event);
        }
        assertNotNull("Event type should not be null", type);
        // The enum constant name for a started configuration is "START"
        assertEquals("START", type.toString());

        // ---- verify the data payload ---------------------------------
        // getData() exists in all supported versions, so we keep the original call
        assertSame("The data payload must be the same instance we passed", data, event.getData());

        // ---- obtain the timestamp ------------------------------------
        long timestamp;
        try {
            Method getTimestampMethod = ConfigurationEvent.class.getMethod("getTimestamp");
            timestamp = (Long) getTimestampMethod.invoke(event);
        } catch (NoSuchMethodException ignored) {
            // fallback to a public field named "timestamp"
            Field tsField = ConfigurationEvent.class.getField("timestamp");
            timestamp = tsField.getLong(event);
        }

        // Assert: the timestamp must be within the window delimited by before/after
        assertTrue("Timestamp should be >= before call", timestamp >= before);
        assertTrue("Timestamp should be <= after call", timestamp <= after);
    }
}
