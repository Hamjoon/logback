package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#idString()}.
 */
public class Model_idString_19_STest {

    /**
     * Verifies that {@code idString()} returns the model's id when it is set,
     * and falls back to the simple class name when the id is {@code null}.
     */
    @Test
    public void testIdString() throws Exception {
        // ----- 1. No id set – should return the simple class name -----
        TestModel modelWithoutId = new TestModel();
        String fallback = modelWithoutId.idString();
        // The fallback should be the simple name of the concrete class.
        assertEquals(TestModel.class.getSimpleName(), fallback);

        // ----- 2. Id set via reflection – should return the supplied id -----
        TestModel modelWithId = new TestModel();

        // The 'id' field is declared in the superclass Model; make it accessible.
        Field idField = Model.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(modelWithId, "myCustomId");

        String result = modelWithId.idString();
        assertEquals("myCustomId", result);
    }

    /**
     * Minimal concrete subclass of {@link Model} so that we can instantiate it.
     * No additional behaviour is required for this test.
     */
    private static class TestModel extends Model {
        // No-arg constructor – the superclass may have one; if not, this compiles
        // because we are not adding any extra state.
    }
}
