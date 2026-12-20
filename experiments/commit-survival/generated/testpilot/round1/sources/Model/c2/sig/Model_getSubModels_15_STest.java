package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link Model#getSubModels()}.
 */
public class Model_getSubModels_15_STest {

    @Test
    public void testGetSubModels() {
        // Create a concrete Model instance via an anonymous subclass.
        Model parent = new Model() {
            @Override
            public String getTagName() {
                return "parent";
            }
        };

        Model child = new Model() {
            @Override
            public String getTagName() {
                return "child";
            }
        };

        // Add the child model to the parent.
        parent.addSubModel(child);

        // Retrieve the sub‑model list and verify its contents.
        List<Model> subModels = parent.getSubModels();

        assertNotNull("The sub‑model list should never be null", subModels);
        assertEquals("Exactly one sub‑model should have been added", 1, subModels.size());
        assertSame("The stored sub‑model should be the one that was added", child, subModels.get(0));
    }
}
