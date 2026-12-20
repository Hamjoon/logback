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
        // Prepare first model instance
        Model m1 = new Model();
        m1.setBodyText("sample body");
        m1.setLineNumber(42);
        m1.setTag("myTag");
        List<Model> subModels1 = new ArrayList<>();
        m1.setSubModels(subModels1);

        // Prepare second model instance with identical state
        Model m2 = new Model();
        m2.setBodyText("sample body");
        m2.setLineNumber(42);
        m2.setTag("myTag");
        List<Model> subModels2 = new ArrayList<>();
        m2.setSubModels(subModels2);

        // Hash codes must be equal for equal state
        assertEquals("Hash codes should be equal for models with identical fields", m1.hashCode(), m2.hashCode());

        // Change a field in the second model and verify hash code changes
        m2.setTag("differentTag");
        assertNotEquals("Hash codes should differ after mutating a field", m1.hashCode(), m2.hashCode());

        // Revert the change and verify hash codes become equal again
        m2.setTag("myTag");
        assertEquals("Hash codes should be equal again after restoring original state", m1.hashCode(), m2.hashCode());
    }
}
