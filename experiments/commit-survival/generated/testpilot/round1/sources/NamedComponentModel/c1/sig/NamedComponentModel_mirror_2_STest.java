package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class NamedComponentModel_mirror_2_STest {

    // Simple concrete subclass to allow instantiation and access to protected mirror()
    private static class DummyModel extends NamedComponentModel {
        // No additional behavior needed for this test
    }

    @Test
    public void testMirror() {
        // Arrange: create source model with a specific name
        DummyModel source = new DummyModel();
        source.setName("expectedName");

        // Create target model with a different initial name
        DummyModel target = new DummyModel();
        target.setName("initialName");

        // Act: mirror the source into the target
        target.mirror(source);

        // Assert: the target's name should now match the source's name
        assertEquals("expectedName", target.getName());
    }
}
