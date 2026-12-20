package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyStoreFactoryBean#setProvider(String)}.
 */
public class KeyStoreFactoryBean_setProvider_7_SDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Act
        bean.setProvider("SUN");

        // Assert – use reflection to verify the private field was set
        Field providerField = KeyStoreFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        Object actualProvider = providerField.get(bean);
        assertEquals("SUN", actualProvider);
    }
}
