package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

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

    @Test
    public void testDuplicate() {
        // Arrange: create an original instance and set a distinct state.
        TestModel original = new TestModel();
        original.setValue(42);

        // Act: duplicate the original model using the static method under test.
        Model duplicated = Model.duplicate(original);

        // Assert: the duplicate must be a different object.
        assertNotSame("The duplicated model should be a different instance", original, duplicated);

        // Assert: the duplicate must be of the same concrete type.
        assertTrue("The duplicated model should be an instance of TestModel", duplicated instanceof TestModel);

        // Cast to access the test‑specific field.
        TestModel copy = (TestModel) duplicated;

        // Assert: the field value must be copied correctly.
        assertEquals("The value field should be copied to the duplicate", original.getValue(), copy.getValue());

        // Modify the original and verify the copy remains unchanged (deep copy semantics).
        original.setValue(100);
        assertEquals("Changing the original should not affect the duplicate", 42, copy.getValue());
    }
}
