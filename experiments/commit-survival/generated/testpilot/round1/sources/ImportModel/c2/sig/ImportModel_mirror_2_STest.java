package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ImportModel_mirror_2_STest {

    @Test
    public void testMirror() {
        // Arrange: create a source ImportModel and set its state
        ImportModel source = new ImportModel();
        String expectedResource = "classpath:my-config.xml";
        source.setResource(expectedResource);

        // Act: create a target ImportModel and mirror the source into it
        ImportModel target = new ImportModel();
        target.mirror(source);

        // Assert: the target should now have the same resource as the source
        assertEquals("The mirrored resource should match the source's resource",
                     expectedResource, target.getResource());
    }
}
