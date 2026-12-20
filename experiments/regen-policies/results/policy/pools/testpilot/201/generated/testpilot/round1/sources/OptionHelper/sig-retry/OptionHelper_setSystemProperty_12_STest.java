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
        // 2) Null key – should throw NPE and not interact with ContextAware
        // -------------------------------------------------
        NullPointerException npeKey = assertThrows(
                NullPointerException.class,
                () -> OptionHelper.setSystemProperty(contextAware, null, "someValue")
        );
        assertEquals("key can't be null", npeKey.getMessage());

        // No interaction with the mocked ContextAware
        Mockito.verifyZeroInteractions(contextAware);
        Mockito.reset(contextAware);

        // -------------------------------------------------
        // 3) Null value – should throw NPE and not interact with ContextAware
        // -------------------------------------------------
        String nullValueKey = "optHelper.test.nullValueKey";
        System.clearProperty(nullValueKey);

        NullPointerException npeValue = assertThrows(
                NullPointerException.class,
                () -> OptionHelper.setSystemProperty(contextAware, nullValueKey, null)
        );
        assertEquals("value can't be null", npeValue.getMessage());

        // property must not have been set
        assertNull(System.getProperty(nullValueKey));

        // No interaction with the mocked ContextAware
        Mockito.verifyZeroInteractions(contextAware);

        // final clean‑up
        System.clearProperty(nullValueKey);
    }
}
