package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link NamedComponentModel#mirror(Model)}.
 *
 * The test verifies that the {@code name} property is correctly copied from the source
 * {@link NamedComponentModel} to the target instance when {@code mirror} is invoked.
 */
public class NamedComponentModel_mirror_2_SBTest {

    /**
     * Concrete subclass that exposes the protected {@code mirror} method for testing.
     */
    private static class TestNamedComponentModel extends NamedComponentModel {
        /** Expose the protected mirror method as public for the test. */
        public void mirrorPublic(NamedComponentModel that) {
            // Calls the overridden protected method in NamedComponentModel
            this.mirror(that);
        }
    }

    @Test
    public void testMirror() throws Exception {
        // Arrange: create source and target instances and set distinct names
        TestNamedComponentModel source = new TestNamedComponentModel();
        TestNamedComponentModel target = new TestNamedComponentModel();

        // Use reflection to set the (presumably) protected 'name' field
        Field nameField = NamedComponentModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(source, "sourceName");
        nameField.set(target, "targetName");

        // Act: invoke mirror on the target, copying state from source
        target.mirrorPublic(source);

        // Assert: the target's name must now equal the source's name
        String targetNameAfter = (String) nameField.get(target);
        assertEquals("The name should be copied from source to target", "sourceName", targetNameAfter);

        // Also ensure the source's name remains unchanged
        String sourceNameAfter = (String) nameField.get(source);
        assertEquals("The source name must remain unchanged", "sourceName", sourceNameAfter);
    }
}
