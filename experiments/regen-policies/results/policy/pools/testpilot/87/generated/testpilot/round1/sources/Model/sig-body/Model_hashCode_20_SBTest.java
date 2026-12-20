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
        // Prepare identical data for two Model instances
        String bodyText = "sample body";
        int lineNumber = 42;
        String tag = "myTag";

        List<Model> subModels = new ArrayList<>();
        Model child1 = new Model();
        child1.setBodyText("child1");
        child1.setLineNumber(1);
        child1.setTag("c1");
        subModels.add(child1);

        Model child2 = new Model();
        child2.setBodyText("child2");
        child2.setLineNumber(2);
        child2.setTag("c2");
        subModels.add(child2);

        // First Model instance
        Model modelA = new Model();
        modelA.setBodyText(bodyText);
        modelA.setLineNumber(lineNumber);
        modelA.setTag(tag);
        modelA.setSubModels(subModels);

        // Second Model instance with the same state
        Model modelB = new Model();
        modelB.setBodyText(bodyText);
        modelB.setLineNumber(lineNumber);
        modelB.setTag(tag);
        // Use a new list instance but with equal content to ensure deep equality
        List<Model> subModelsCopy = new ArrayList<>(subModels);
        modelB.setSubModels(subModelsCopy);

        // Verify that equal objects have the same hash code
        assertEquals("Hash codes should be equal for models with identical state",
                modelA.hashCode(), modelB.hashCode());

        // Mutate one field in modelB and verify that the hash code changes
        modelB.setTag("differentTag");
        assertNotEquals("Hash codes should differ after mutating a field",
                modelA.hashCode(), modelB.hashCode());
    }
}
