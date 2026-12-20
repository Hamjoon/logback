package ch.qos.logback.core.property;

import ch.qos.logback.core.property.ResourceExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ResourceExistsPropertyDefiner_setResource_2_SBTest {

    @Test
    public void testSetResource() throws Exception {
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();

        // ---- 1. Existing resource -------------------------------------------------
        // Use the class file of ResourceExistsPropertyDefiner itself – it is guaranteed
        // to be on the classpath.
        String existingResource = ResourceExistsPropertyDefiner.class.getName()
                .replace('.', '/') + ".class";

        definer.setResource(existingResource);
        // The property value should be "true" because the resource exists.
        assertEquals("true", definer.getPropertyValue());

        // ---- 2. Non‑existing resource --------------------------------------------
        String missingResource = "nonexistent_resource_12345.xyz";
        definer.setResource(missingResource);
        // The property value should be "false" because the resource cannot be found.
        assertEquals("false", definer.getPropertyValue());

        // ---- 3. Verify that the internal field was actually updated ---------------
        // The field is package‑private (named resourceStr). Use reflection to read it.
        Field resourceStrField = ResourceExistsPropertyDefiner.class.getDeclaredField("resourceStr");
        resourceStrField.setAccessible(true);
        Object fieldValue = resourceStrField.get(definer);
        assertEquals(missingResource, fieldValue);
    }
}
