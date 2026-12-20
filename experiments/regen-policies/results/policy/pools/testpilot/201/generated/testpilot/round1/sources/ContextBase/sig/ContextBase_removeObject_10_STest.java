package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.ContextBase
// public void removeObject(String key)
public class ContextBase_removeObject_10_STest {

    @Test
    public void testRemoveObject() {
        // Arrange: create a ContextBase and put a key/value pair into it
        ContextBase context = new ContextBase();
        String key = "testKey";
        String value = "testValue";

        // Verify that the object is stored correctly
        context.putObject(key, value);
        assertEquals("Object should be stored before removal", value, context.getObject(key));

        // Act: remove the object
        Object removed = context.removeObject(key);

        // Assert: the removed object is the one we put in
        assertEquals("Removed object should be the same as the stored value", value, removed);
        // After removal, the key should no longer be present
        assertNull("Object should no longer be present after removal", context.getObject(key));
        // Removing a non‑existent key should return null
        assertNull("Removing a non‑existent key should return null", context.removeObject(key));
    }
}
