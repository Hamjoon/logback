package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class NamedModel_mirror_2_STest {

    /**
     * Concrete subclass that exposes the protected {@code mirror} method for testing.
     */
    private static class TestNamedModel extends NamedModel {
        public void exposeMirror(Model that) {
            super.mirror(that);
        }
    }

    @Test
    public void testMirror() {
        // Arrange: create a source model with a specific name
        TestNamedModel source = new TestNamedModel();
        source.setName("sourceName");

        // Arrange: create a target model with a different initial name
        TestNamedModel target = new TestNamedModel();
        target.setName("initialName");

        // Act: invoke the protected mirror logic via the public wrapper
        target.exposeMirror(source);

        // Assert: the target's name should now match the source's name
        assertEquals("sourceName", target.getName());

        // Assert: the source model must remain unchanged
        assertEquals("sourceName", source.getName());
    }
}
