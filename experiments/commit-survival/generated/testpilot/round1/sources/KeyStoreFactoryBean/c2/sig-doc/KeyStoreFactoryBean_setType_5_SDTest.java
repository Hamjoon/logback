package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyStoreFactoryBean#setType(String)}.
 */
public class KeyStoreFactoryBean_setType_5_SDTest {

    @Test
    public void testSetType() throws Exception {
        // Arrange: create the bean instance
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Act: set a known key‑store type
        bean.setType("JKS");

        // Assert: the private field 'type' must contain the value we set
        Field typeField = KeyStoreFactoryBean.class.getDeclaredField("type");
        typeField.setAccessible(true);
        String actualType = (String) typeField.get(bean);
        assertEquals("JKS", actualType);
    }
}
