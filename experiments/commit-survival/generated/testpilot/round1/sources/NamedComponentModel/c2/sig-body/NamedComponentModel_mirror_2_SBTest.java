package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@code NamedComponentModel#mirror(Model)} implementation.
 * The method should copy the {@code name} property from the source model
 * to the target model (and delegate to {@code super.mirror(...)} for other
 * properties). This test verifies the name copying behaviour.
 */
public class NamedComponentModel_mirror_2_SBTest {

    @Test
    public void testMirror() throws Exception {
        // --- arrange ---------------------------------------------------------
        NamedComponentModel source = new NamedComponentModel();
        NamedComponentModel target = new NamedComponentModel();

        // use reflection to set the protected/private 'name' field
        Field nameField = NamedComponentModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(source, "sourceName");
        nameField.set(target, "originalTargetName");

        // sanity check before mirroring
        assertEquals("sourceName", nameField.get(source));
        assertEquals("originalTargetName", nameField.get(target));

        // --- act -------------------------------------------------------------
        target.mirror(source);

        // --- assert ----------------------------------------------------------
        // after mirroring the target's name must be equal to the source's name
        assertEquals("sourceName", nameField.get(target));

        // the source's name must remain unchanged
        assertEquals("sourceName", nameField.get(source));
    }
}
