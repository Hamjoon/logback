package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Model_equals_21_STest {

    @Test
    public void testEquals() {
        // create two fresh instances
        Model m1 = new Model();
        Model m2 = new Model();

        // reflexive: an object must be equal to itself
        assertTrue("Reflexive check failed", m1.equals(m1));

        // symmetric & consistent for two default‑constructed instances
        assertTrue("Two default instances should be equal (first direction)", m1.equals(m2));
        assertTrue("Two default instances should be equal (second direction)", m2.equals(m1));

        // null comparison must return false
        assertFalse("Object must not be equal to null", m1.equals(null));

        // comparison with an object of a different type must return false
        assertFalse("Object must not be equal to an instance of a different class", m1.equals("some string"));

        // If the Model class has a mutable field (e.g., 'name'), changing it should affect equality.
        // We try to modify such a field via reflection; if it does not exist we simply skip this part.
        try {
            java.lang.reflect.Field nameField = Model.class.getDeclaredField("name");
            nameField.setAccessible(true);
            nameField.set(m1, "differentValue");
            // After the state change, the two objects should no longer be equal.
            assertFalse("Objects with different state should not be equal", m1.equals(m2));
        } catch (NoSuchFieldException | IllegalAccessException ignored) {
            // The Model class does not expose a 'name' field; nothing to test here.
        }
    }
}
