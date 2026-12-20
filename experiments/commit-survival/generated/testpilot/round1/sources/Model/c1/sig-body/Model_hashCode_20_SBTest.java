package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link Model#hashCode()}.
 */
public class Model_hashCode_20_SBTest {

    @Test
    public void testHashCode() {
        // Create first model and populate all fields
        Model m1 = new Model();
        m1.setBodyText("some body");
        m1.setLineNumber(42);
        m1.setTag("myTag");

        List<Model> subModels1 = new ArrayList<>();
        Model child1 = new Model();
        child1.setBodyText("child body");
        child1.setLineNumber(1);
        child1.setTag("childTag");
        subModels1.add(child1);
        m1.setSubModels(subModels1);

        // Create second model with exactly the same state
        Model m2 = new Model();
        m2.setBodyText("some body");
        m2.setLineNumber(42);
        m2.setTag("myTag");

        List<Model> subModels2 = new ArrayList<>();
        Model child2 = new Model();
        child2.setBodyText("child body");
        child2.setLineNumber(1);
        child2.setTag("childTag");
        subModels2.add(child2);
        m2.setSubModels(subModels2);

        // The hash codes must be equal because the objects are logically equal
        assertEquals("Hash codes should be equal for identical state", m1.hashCode(), m2.hashCode());

        // Change a field that participates in the hash computation
        m2.setTag("differentTag");

        // The hash codes should now differ (high probability)
        assertNotEquals("Hash codes should differ after state change", m1.hashCode(), m2.hashCode());
    }
}
