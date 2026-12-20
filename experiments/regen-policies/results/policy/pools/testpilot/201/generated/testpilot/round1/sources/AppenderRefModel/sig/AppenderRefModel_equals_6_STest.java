package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link AppenderRefModel#equals(Object)}.
 * The test creates several {@code AppenderRefModel} instances,
 * manipulates their internal {@code ref} field via reflection
 * (the field is package‑private in the original library) and
 * verifies the contract of {@code equals}.
 */
public class AppenderRefModel_equals_6_STest {

    @Test
    public void testEquals() throws Exception {
        // Helper to set the "ref" field via reflection
        java.util.function.BiConsumer<AppenderRefModel, String> setRef = (model, value) -> {
            try {
                Field refField = AppenderRefModel.class.getDeclaredField("ref");
                refField.setAccessible(true);
                refField.set(model, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // Instance a with ref = "FILE"
        AppenderRefModel a = new AppenderRefModel();
        setRef.accept(a, "FILE");

        // Instance b with the same ref = "FILE"
        AppenderRefModel b = new AppenderRefModel();
        setRef.accept(b, "FILE");

        // Instance c with a different ref = "CONSOLE"
        AppenderRefModel c = new AppenderRefModel();
        setRef.accept(c, "CONSOLE");

        // Reflexive
        assertTrue("Object must be equal to itself", a.equals(a));

        // Symmetric & consistent for equal objects
        assertTrue("Objects with same ref should be equal", a.equals(b));
        assertTrue("Symmetry: b should equal a", b.equals(a));

        // Transitivity is not exercised here (only two equal objects)

        // Inequality when refs differ
        assertFalse("Objects with different ref must not be equal", a.equals(c));
        assertFalse("c must not equal a", c.equals(a));

        // Comparison with null
        assertFalse("Object must not be equal to null", a.equals(null));

        // Comparison with different type
        assertFalse("Object must not be equal to an instance of another class", a.equals("some string"));
    }
}
