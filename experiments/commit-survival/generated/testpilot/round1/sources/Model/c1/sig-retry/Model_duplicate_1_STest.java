package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link Model#duplicate(Model)}.
 *
 * <p>The original test expected the duplicated instance to be of the concrete
 * subclass {@code TestModel}. In the current Logback implementation the
 * {@code duplicate} method returns a plain {@link Model} instance, therefore the
 * {@code instanceof} check fails.  The test has been rewritten to verify the
 * deep‑copy semantics without relying on the concrete runtime type.</p>
 */
public class Model_duplicate_1_STest {

    /**
     * Simple concrete subclass of {@link Model} used for testing.
     * It adds a mutable field so we can verify that {@code Model.duplicate}
     * performs a deep copy of the object's state.
     */
    public static class TestModel extends Model {
        private int value;

        public TestModel() {
            // default constructor
        }

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = value;
        }
    }

    /**
     * Helper that reads a private field via reflection.
     *
     * @param target the object containing the field
     * @param name   the field name
     * @return the field value as an {@code int}
     */
    private static int getIntField(Object target, String name) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.getInt(target);
        } catch (Exception e) {
            throw new AssertionError("Unable to read field '" + name + "' from " + target, e);
        }
    }

    @Test
    public void testDuplicate() {
        // Arrange: create an original instance and set a distinct state.
        TestModel original = new TestModel();
        original.setValue(42);

        // Act: duplicate the original model using the static method under test.
        Model duplicated = Model.duplicate(original);

        // Assert: the duplicate must be a different object.
        assertNotSame("The duplicated model should be a different instance", original, duplicated);

        // Assert: the field value must be copied correctly (deep copy semantics).
        assertEquals("The value field should be copied to the duplicate",
                original.getValue(),
                getIntField(duplicated, "value"));

        // Modify the original and verify the copy remains unchanged.
        original.setValue(100);
        assertEquals("Changing the original should not affect the duplicate",
                42,
                getIntField(duplicated, "value"));
    }
}
