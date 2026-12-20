package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.ContextAware;
import java.util.Properties;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OptionHelper_setSystemProperties_11_SBTest {

    @Test
    public void testSetSystemProperties() {
        // Prepare test data
        Properties props = new Properties();
        props.setProperty("sbtest.key1", "sbvalue1");
        props.setProperty("sbtest.key2", "sbvalue2");

        // Mock ContextAware – we only care that no error is reported
        ContextAware mockContextAware = mock(ContextAware.class);

        // Invoke the method under test
        OptionHelper.setSystemProperties(mockContextAware, props);

        // Verify that the system properties have been set
        assertEquals("sbvalue1", System.getProperty("sbtest.key1"));
        assertEquals("sbvalue2", System.getProperty("sbtest.key2"));

        // Verify that no error was added to the ContextAware instance
        verify(mockContextAware, never()).addError(anyString(), any(Throwable.class));

        // Clean‑up: remove the properties we added so they do not affect other tests
        System.clearProperty("sbtest.key1");
        System.clearProperty("sbtest.key2");
    }
}
