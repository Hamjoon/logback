package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link KeyStoreFactoryBean#setType(String)}.
 */
public class KeyStoreFactoryBean_setType_5_SDTest {

    @Test
    public void testSetType() throws Exception {
        // Arrange
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Pre‑condition: the internal 'type' field should be null before any call.
        assertNull(readField(bean, "type"));

        // Act
        bean.setType("PKCS12");

        // Assert – first try to use a public getter if it exists.
        try {
            Method getType = KeyStoreFactoryBean.class.getMethod("getType");
            String typeFromGetter = (String) getType.invoke(bean);
            assertEquals("PKCS12", typeFromGetter);
        } catch (NoSuchMethodException ignored) {
            // No public getter – fall back to direct field access.
            String typeFromField = (String) readField(bean, "type");
            assertEquals("PKCS12", typeFromField);
        }
    }

    /**
     * Utility that reads a (possibly private) field from an object via reflection.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the field
     * @return the field value
     * @throws Exception if reflection fails
     */
    private static Object readField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
