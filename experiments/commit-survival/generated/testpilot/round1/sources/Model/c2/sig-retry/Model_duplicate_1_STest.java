package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link Model#duplicate(Model)}.
 */
public class Model_duplicate_1_STest {

    @Test
    public void testDuplicate() {
        // create a fresh instance
        Model original = new Model();

        // invoke the method under test
        Model copy = Model.duplicate(original);

        // basic sanity checks
        assertNotNull("duplicate should not return null for a non‑null argument", copy);
        assertNotSame("duplicate should return a different instance", original, copy);

        // verify that passing null yields null (the typical contract for a copy method)
        assertNull("duplicate(null) should return null", Model.duplicate(null));
    }
}
