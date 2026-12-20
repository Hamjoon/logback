package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_mirror_2_STest {

    @Test
    public void testMirror() {
        // Create a source PropertyModel and populate it with test data
        PropertyModel source = new PropertyModel();
        source.setName("myProp");
        source.setValue("myValue");
        // Note: PropertyModel does not expose a public setScope method, so we limit the test
        // to the fields that are publicly accessible (name and value).

        // Create a target PropertyModel with different initial values
        PropertyModel target = new PropertyModel();
        target.setName("oldName");
        target.setValue("oldValue");

        // Call the protected mirror method (accessible because the test is in the same package)
        target.mirror(source);

        // Verify that the relevant fields have been copied from source to target
        assertEquals("myProp", target.getName());
        assertEquals("myValue", target.getValue());

        // If the implementation also copies a non‑public 'scope' field, we can verify it via reflection
        try {
            java.lang.reflect.Field scopeField = PropertyModel.class.getDeclaredField("scope");
            scopeField.setAccessible(true);
            Object sourceScope = scopeField.get(source);
            Object targetScope = scopeField.get(target);
            assertEquals(sourceScope, targetScope);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the field does not exist, the test simply skips this check.
        }
    }
}
