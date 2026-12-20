package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

public class SSLParametersConfiguration_setExcludedProtocols_7_SBTest {

    @Test
    public void testSetExcludedProtocols() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Test setting a non‑null protocol list
        String protocols = "TLSv1,TLSv1.1";
        config.setExcludedProtocols(protocols);
        try {
            Field excludedField = SSLParametersConfiguration.class.getDeclaredField("excludedProtocols");
            excludedField.setAccessible(true);
            Object storedValue = excludedField.get(config);
            assertEquals("The excludedProtocols field should contain the exact string that was set",
                         protocols, storedValue);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while verifying non‑null value: " + e);
        }

        // Test setting a null value
        config.setExcludedProtocols(null);
        try {
            Field excludedField = SSLParametersConfiguration.class.getDeclaredField("excludedProtocols");
            excludedField.setAccessible(true);
            Object storedValue = excludedField.get(config);
            assertNull("The excludedProtocols field should be null after setting null", storedValue);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while verifying null value: " + e);
        }
    }
}
