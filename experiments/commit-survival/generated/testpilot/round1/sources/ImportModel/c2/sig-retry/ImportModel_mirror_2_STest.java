package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link ImportModel#mirror(ImportModel)}.
 *
 * The original test used non‑existent {@code setResource} / {@code getResource}
 * methods.  The current {@code ImportModel} stores the resource in a private
 * field named {@code resource} without public accessor methods.  This test now
 * manipulates that field via reflection, which works regardless of the
 * visibility of the underlying implementation.
 */
public class ImportModel_mirror_2_STest {

    @Test
    public void testMirror() throws Exception {
        // Arrange: create a source ImportModel and set its internal "resource" field
        ImportModel source = new ImportModel();
        String expectedResource = "classpath:my-config.xml";

        Field resourceField = ImportModel.class.getDeclaredField("resource");
        resourceField.setAccessible(true);
        resourceField.set(source, expectedResource);

        // Act: create a target ImportModel and mirror the source into it
        ImportModel target = new ImportModel();
        target.mirror(source);

        // Assert: the target should now have the same resource as the source
        String actualResource = (String) resourceField.get(target);
        assertEquals("The mirrored resource should match the source's resource",
                     expectedResource, actualResource);
    }
}
