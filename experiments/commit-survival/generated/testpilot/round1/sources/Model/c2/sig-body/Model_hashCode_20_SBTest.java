package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link Model#hashCode()}.
 */
public class Model_hashCode_20_SBTest {

    /**
     * Verifies that two {@link Model} instances with identical field values produce the same hash code,
     * and that a change in any field is reflected in a different hash code.
     */
    @Test
    public void testHashCode() throws Exception {
        // Create first model and set its fields via reflection
        Model modelA = new Model();
        setField(modelA, "bodyText", "sample text");
        setField(modelA, "lineNumber", 42);
        setField(modelA, "subModels", Collections.emptyList());
        setField(modelA, "tag", "INFO");

        // Create second model with the same field values
        Model modelB = new Model();
        setField(modelB, "bodyText", "sample text");
        setField(modelB, "lineNumber", 42);
        setField(modelB, "subModels", Collections.emptyList());
        setField(modelB, "tag", "INFO");

        // Hash codes must be equal for equal state
        assertThat("Hash codes should be equal for identical models", modelA.hashCode(),
                Matchers.is(modelB.hashCode()));

        // Change one field in a third model
        Model modelC = new Model();
        setField(modelC, "bodyText", "different text"); // different bodyText
        setField(modelC, "lineNumber", 42);
        setField(modelC, "subModels", Collections.emptyList());
        setField(modelC, "tag", "INFO");

        // Hash code should differ from the first two (high probability)
        assertThat("Hash code should differ when a field changes", modelA.hashCode(),
                Matchers.not(Matchers.is(modelC.hashCode())));
    }

    /**
     * Utility method to set a private field via reflection.
     *
     * @param target the object whose field is to be set
     * @param fieldName the name of the field
     * @param value the value to assign
     * @throws Exception if reflection fails
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
