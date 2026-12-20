package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NamedModel#mirror(Model)}.
 */
public class NamedModel_mirror_2_STest {

    @Test
    public void testMirror() {
        // ----- scenario 1: mirror from another NamedModel copies the name -----
        // concrete instances of the abstract NamedModel (anonymous subclasses)
        NamedModel source = new NamedModel() {
            // no extra behaviour needed
        };
        source.setName("sourceName");

        NamedModel target = new NamedModel() {
            // no extra behaviour needed
        };
        target.setName("initialTargetName");

        // invoke the protected mirror method (accessible because we are in the same package)
        target.mirror(source);

        // the target's name must now be the source's name
        assertEquals("sourceName", target.getName());

        // ----- scenario 2: mirror from a generic Model does NOT change the name -----
        Model genericModel = Mockito.mock(Model.class); // a Model that is NOT a NamedModel
        target.setName("unchangedName");

        // calling mirror with a non‑NamedModel should leave the name untouched.
        // The current implementation throws a ClassCastException, so we verify that
        // the exception is thrown and the name remains unchanged.
        try {
            target.mirror(genericModel);
            fail("Expected ClassCastException when mirroring a non‑NamedModel");
        } catch (ClassCastException expected) {
            // expected behaviour
        }

        assertEquals("unchangedName", target.getName());
    }
}
