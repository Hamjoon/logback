package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedComponentModel_mirror_2_STest {

    @Test
    public void testMirror() {
        // Arrange: create a source model with a distinct name
        NamedComponentModel source = new NamedComponentModel();
        source.setName("sourceName");

        // Arrange: create a target model with a different initial name
        NamedComponentModel target = new NamedComponentModel();
        target.setName("originalName");

        // Act: mirror the source into the target
        target.mirror(source);

        // Assert: the target's name should now match the source's name
        assertEquals("sourceName", target.getName());
    }
}
