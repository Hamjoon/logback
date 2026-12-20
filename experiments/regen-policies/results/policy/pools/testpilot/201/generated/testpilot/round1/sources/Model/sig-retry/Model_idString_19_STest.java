package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#idString()}.
 *
 * The current implementation of {@code Model.idString()} simply returns the
 * value of the {@code id} field (which may be {@code null}).  Therefore the
 * test verifies that:
 *
 * <ul>
 *   <li>When the {@code id} field has not been set, {@code idString()} returns {@code null}.</li>
 *   <li>When the {@code id} field is set (via reflection in the test), {@code idString()}
 *       returns the supplied value.</li>
 * </ul>
 *
 * If the implementation of {@code Model.idString()} changes in the future
 * (e.g., to fall back to the simple class name), the assertions below will need
 * to be updated accordingly.
 */
public class Model_idString_19_STest {

    /**
     * Verifies that {@code idString()} returns {@code null} when the id has not
     * been set, and returns the supplied id when it is set via reflection.
     */
    @Test
    public void testIdString() throws Exception {
        // ----- 1. No id set – should return null -----
        TestModel modelWithoutId = new TestModel();
        String resultWhenNull = modelWithoutId.idString();
        assertNull("Expected idString() to return null when id is not set", resultWhenNull);

        // ----- 2. Id set via reflection – should return the supplied id -----
        TestModel modelWithId = new TestModel();

        // The 'id' field is declared in the superclass Model; make it accessible.
        Field idField = Model.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(modelWithId, "myCustomId");

        String resultWithId = modelWithId.idString();
        assertEquals("myCustomId", resultWithId);
    }

    /**
     * Minimal concrete subclass of {@link Model} so that we can instantiate it.
     * No additional behaviour is required for this test.
     */
    private static class TestModel extends Model {
        // No‑arg constructor – the superclass may have one; if not, this compiles
        // because we are not adding any extra state.
    }
}
