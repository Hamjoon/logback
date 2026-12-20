package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class OptionHelper_setSystemProperty_12_STest {

    @Test
    public void testSetSystemProperty() {
        // Mock ContextAware to capture error messages
        ContextAware contextAware = Mockito.mock(ContextAware.class);

        // -------------------------------------------------
        // 1) Normal case – key and value are non‑null
        // -------------------------------------------------
        String normalKey = "optHelper.test.key";
        String normalValue = "optHelperValue";
        System.clearProperty(normalKey); // ensure a clean state

        OptionHelper.setSystemProperty(contextAware, normalKey, normalValue);

        // property must be set
        assertEquals(normalValue, System.getProperty(normalKey));
        // no error should have been reported
        Mockito.verify(contextAware, Mockito.never()).addError(Mockito.anyString());

        // clean up for the next sub‑test
        System.clearProperty(normalKey);
        Mockito.reset(contextAware);

        // -------------------------------------------------
        // 2) Null key – should report an error and do nothing
        // -------------------------------------------------
        OptionHelper.setSystemProperty(contextAware, null, "someValue");

        Mockito.verify(contextAware).addError("null key");
        // property must not have been set (null key is ignored by System)
        // no further interactions
        Mockito.verifyNoMoreInteractions(contextAware);
        Mockito.reset(contextAware);

        // -------------------------------------------------
        // 3) Null value – should report an error and not set the property
        // -------------------------------------------------
        String nullValueKey = "optHelper.test.nullValueKey";
        System.clearProperty(nullValueKey);

        OptionHelper.setSystemProperty(contextAware, nullValueKey, null);

        Mockito.verify(contextAware).addError("null value for key [" + nullValueKey + "]");
        assertNull(System.getProperty(nullValueKey));

        // final clean‑up
        System.clearProperty(nullValueKey);
    }
}
