package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code mirror(Model)} implementation of {@link NamedComponentModel}.
 * The test creates two concrete instances (via anonymous subclasses), sets the {@code name}
 * field on the source instance via reflection, invokes {@code mirror} on the target
 * and then verifies that the {@code name} field has been copied correctly.
 */
public class NamedComponentModel_mirror_2_SBTest {

    @Test
    public void testMirror() throws Exception {
        // Create a source instance and set its name to a non‑null value.
        NamedComponentModel source = new NamedComponentModel() {};
        setNameViaReflection(source, "sourceName");

        // Create a target instance with a different initial name.
        NamedComponentModel target = new NamedComponentModel() {};
        setNameViaReflection(target, "initialName");

        // Invoke the protected mirror method (allowed because the test class is in the same package).
        target.mirror(source);

        // Verify that the name has been copied from source to target.
        assertEquals("sourceName", getNameViaReflection(target));

        // Now test the null‑case: set source name to null and mirror again.
        setNameViaReflection(source, null);
        target.mirror(source);
        assertNull("Target name should become null after mirroring a source with null name",
                getNameViaReflection(target));
    }

    /** Helper that sets the private {@code name} field via reflection. */
    private static void setNameViaReflection(NamedComponentModel model, String value) throws Exception {
        Field nameField = NamedComponentModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(model, value);
    }

    /** Helper that reads the private {@code name} field via reflection. */
    private static String getNameViaReflection(NamedComponentModel model) throws Exception {
        Field nameField = NamedComponentModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        return (String) nameField.get(model);
    }
}
