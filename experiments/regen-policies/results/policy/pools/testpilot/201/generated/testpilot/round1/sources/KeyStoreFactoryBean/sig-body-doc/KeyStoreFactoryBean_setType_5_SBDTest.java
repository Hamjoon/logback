package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyStoreFactoryBean#setType(String)}.
 */
public class KeyStoreFactoryBean_setType_5_SBDTest {

    @Test
    public void testSetType() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Act – set a normal, supported type
        bean.setType("JKS");

        // Assert – the private field 'type' must contain the value we set
        Field typeField = KeyStoreFactoryBean.class.getDeclaredField("type");
        typeField.setAccessible(true);
        assertEquals("JKS", typeField.get(bean));

        // Act – set the type to null (allowed by the setter contract)
        bean.setType(null);

        // Assert – the field should now be null
        assertNull(typeField.get(bean));
    }
}
