package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyModel#mirror(Model)}.
 */
public class PropertyModel_mirror_2_SBTest {

    @Test
    public void testMirror() {
        // ----- arrange -------------------------------------------------------
        // source model with known state
        PropertyModel source = new PropertyModel();
        source.value = "myValue";
        source.scopeStr = "local";
        source.file = "conf/file.properties";
        source.resource = "classpath:myResource";

        // target model with different initial state
        PropertyModel target = new PropertyModel();
        target.value = "otherValue";
        target.scopeStr = "global";
        target.file = "conf/other.properties";
        target.resource = "classpath:otherResource";

        // ----- act -----------------------------------------------------------
        target.mirror(source);

        // ----- assert ---------------------------------------------------------
        // fields defined in PropertyModel must be copied from source
        assertEquals("value should be copied", source.value, target.value);
        assertEquals("scopeStr should be copied", source.scopeStr, target.scopeStr);
        assertEquals("file should be copied", source.file, target.file);
        assertEquals("resource should be copied", source.resource, target.resource);

        // ----- negative test -------------------------------------------------
        // passing a Model that is not a PropertyModel must result in a ClassCastException
        Model notAPropertyModel = new Model(); // plain Model instance
        try {
            target.mirror(notAPropertyModel);
            fail("Expected ClassCastException when mirroring a non‑PropertyModel");
        } catch (ClassCastException expected) {
            // expected path
        }
    }
}
