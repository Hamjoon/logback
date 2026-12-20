package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code mirror(Model)} implementation of {@link NamedComponentModel}.
 * The test uses a small concrete subclass that exposes the protected method as a public
 * helper so that it can be invoked from the test code.
 */
public class NamedComponentModel_mirror_2_SBTest {

    /**
     * Simple concrete subclass that makes the protected {@code mirror} method
     * publicly accessible for testing purposes.
     */
    private static class TestableNamedComponentModel extends NamedComponentModel {
        /** Calls the protected {@code mirror} implementation. */
        public void invokeMirror(NamedComponentModel that) {
            // The original method expects a {@code Model}, but the concrete type is fine.
            super.mirror(that);
        }
    }

    @Test
    public void testMirror() throws Exception {
        // --- arrange ---------------------------------------------------------
        // source model with a distinct name
        NamedComponentModel source = new NamedComponentModel();
        setNameViaReflection(source, "sourceName");

        // target model with a different initial name
        TestableNamedComponentModel target = new TestableNamedComponentModel();
        setNameViaReflection(target, "initialTargetName");

        // --- act -------------------------------------------------------------
        target.invokeMirror(source);

        // --- assert ----------------------------------------------------------
        // after mirroring, the target's name must be equal to the source's name
        String mirroredName = (String) getNameViaReflection(target);
        assertEquals("sourceName", mirroredName);

        // the source's name must remain unchanged
        String sourceName = (String) getNameViaReflection(source);
        assertEquals("sourceName", sourceName);
    }

    /**
     * Helper that sets the {@code name} field (which is protected in the real class)
     * via reflection. This works regardless of the field's visibility.
     */
    private static void setNameViaReflection(NamedComponentModel model, String name) throws Exception {
        Field nameField = NamedComponentModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(model, name);
    }

    /**
     * Helper that reads the {@code name} field via reflection.
     */
    private static Object getNameViaReflection(NamedComponentModel model) throws Exception {
        Field nameField = NamedComponentModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        return nameField.get(model);
    }
}
