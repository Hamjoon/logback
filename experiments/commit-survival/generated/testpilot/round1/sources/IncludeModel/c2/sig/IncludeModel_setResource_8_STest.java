package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_setResource_8_STest {

    @Test
    public void testSetResource() throws Exception {
        IncludeModel model = new IncludeModel();

        // -----------------------------------------------------------------
        // 1. Normal (non‑null) value
        // -----------------------------------------------------------------
        String expected = "classpath:my-config.xml";
        model.setResource(expected);

        // Try to read the value via a public getter if it exists.
        // If the getter is absent, fall back to direct field access.
        try {
            // public String getResource()
            java.lang.reflect.Method getter = IncludeModel.class.getMethod("getResource");
            Object actual = getter.invoke(model);
            assertEquals("Getter should return the value set via setResource", expected, actual);
        } catch (NoSuchMethodException nsme) {
            // private String resource;
            java.lang.reflect.Field field = IncludeModel.class.getDeclaredField("resource");
            field.setAccessible(true);
            Object actual = field.get(model);
            assertEquals("Field should contain the value set via setResource", expected, actual);
        }

        // -----------------------------------------------------------------
        // 2. Null value – ensure the model can accept null without throwing
        // -----------------------------------------------------------------
        model.setResource(null);

        try {
            java.lang.reflect.Method getter = IncludeModel.class.getMethod("getResource");
            Object actual = getter.invoke(model);
            assertNull("Getter should return null after setting null", actual);
        } catch (NoSuchMethodException nsme) {
            java.lang.reflect.Field field = IncludeModel.class.getDeclaredField("resource");
            field.setAccessible(true);
            Object actual = field.get(model);
            assertNull("Field should be null after setting null", actual);
        }
    }
}
