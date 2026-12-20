package ch.qos.logback.core.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class OptionHelper_setSystemProperty_12_STest {

    @Test
    public void testSetSystemProperty() {
        // ---------- successful property set ----------
        String key = "OptionHelperTestKey_" + System.nanoTime();
        String value = "someValue";
        ContextAware contextAware = mock(ContextAware.class);
        try {
            OptionHelper.setSystemProperty(contextAware, key, value);
            assertEquals("System property should be set to the supplied value", value, System.getProperty(key));
            // no error should be reported
            verify(contextAware, never()).addError(anyString());

            // ---------- null key ----------
            reset(contextAware);
            OptionHelper.setSystemProperty(contextAware, null, value);
            verify(contextAware, times(1)).addError("null key");

            // ---------- null value ----------
            reset(contextAware);
            String key2 = key + "_2";
            OptionHelper.setSystemProperty(contextAware, key2, null);
            verify(contextAware, times(1)).addError("null value for key [" + key2 + "]");
        } finally {
            // clean up system properties set during the test
            System.clearProperty(key);
            System.clearProperty(key + "_2");
        }
    }
}
