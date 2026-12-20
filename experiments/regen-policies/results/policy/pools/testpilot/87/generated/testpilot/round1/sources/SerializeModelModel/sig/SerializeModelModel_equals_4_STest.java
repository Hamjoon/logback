// Use this package and copy the imports your test needs.
package ch.qos.logback.core.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.model.SerializeModelModel
// public boolean equals(Object o)
public class SerializeModelModel_equals_4_STest {

    @Test
    public void testEquals() {
        // Create a fresh instance of the class under test.
        SerializeModelModel model = new SerializeModelModel();

        // 1. Reflexivity: an object must be equal to itself.
        assertTrue("An instance should be equal to itself (reflexive property).",
                model.equals(model));

        // 2. Null comparison: any non‑null object must not be equal to null.
        assertFalse("An instance should not be equal to null.",
                model.equals(null));

        // 3. Type safety: an instance must not be equal to an object of a different class.
        assertFalse("An instance should not be equal to an object of a different type.",
                model.equals("some unrelated String"));
    }
}
