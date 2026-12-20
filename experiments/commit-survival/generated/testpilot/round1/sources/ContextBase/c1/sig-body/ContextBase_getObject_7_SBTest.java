package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.LogbackLock;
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

public class ContextBase_getObject_7_SBTest {

    @Test
    public void testGetObject() {
        // Arrange: create a ContextBase and store a value
        ContextBase context = new ContextBase();
        String key = "testKey";
        String expectedValue = "testValue";
        context.putObject(key, expectedValue);

        // Act: retrieve the stored value
        Object actualValue = context.getObject(key);

        // Assert: the retrieved value matches the stored one
        assertEquals("The object retrieved should match the one stored.", expectedValue, actualValue);

        // Also verify that requesting a non‑existent key returns null
        assertNull("Getting a non‑existent key should return null.", context.getObject("missingKey"));
    }
}
