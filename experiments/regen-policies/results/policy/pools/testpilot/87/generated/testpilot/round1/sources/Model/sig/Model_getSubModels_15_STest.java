package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

public class Model_getSubModels_15_STest {

    @Test
    public void testGetSubModels() throws Exception {
        // Create a concrete instance of the (likely abstract) Model class
        Model parent = new Model() {};

        // Initially the sub‑model list should be empty
        assertTrue("Initially subModels should be empty", parent.getSubModels().isEmpty());

        // Access the internal list that backs getSubModels() via reflection
        java.lang.reflect.Field field = Model.class.getDeclaredField("subModels");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Model> internalList = (List<Model>) field.get(parent);

        // Verify that getSubModels() returns the exact internal list instance
        assertSame("getSubModels should return the internal list instance", internalList, parent.getSubModels());

        // Add two child models directly to the internal list
        Model childA = new Model() {};
        Model childB = new Model() {};
        internalList.add(childA);
        internalList.add(childB);

        // Retrieve the list via the public API and perform assertions
        List<Model> result = parent.getSubModels();
        assertEquals("Sub model count should be 2", 2, result.size());
        assertThat("Sub models should be returned in insertion order", result, Matchers.contains(childA, childB));
    }
}
