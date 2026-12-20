package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link ComponentModel#toString()}.
 *
 * The original test failed because the fields {@code tag}, {@code className}
 * and {@code bodyText} are declared in a superclass of {@code ComponentModel}
 * (or have different visibility).  This version locates the fields
 * recursively in the class hierarchy and makes them accessible before
 * assigning the test values.
 */
public class ComponentModel_toString_5_SBTest {

    /**
     * Returns a {@link Field} with the given {@code name} from the supplied
     * {@code type} or any of its super‑classes.  If the field cannot be found,
     * an {@link AssertionError} is thrown so the test fails with a clear
     * message.
     */
    private static Field findFieldRecursively(Class<?> type, String name) {
        Class<?> current = type;
        while (current != null) {
            try {
                Field f = current.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                // continue searching in the superclass
                current = current.getSuperclass();
            }
        }
        throw new AssertionError("Field '" + name + "' not found in class hierarchy of " + type.getName());
    }

    @Test
    public void testToString() throws Exception {
        // Arrange: create a ComponentModel and set its internal state via reflection
        ComponentModel model = new ComponentModel();

        // locate the fields (they may be declared in a superclass)
        Field tagField = findFieldRecursively(ComponentModel.class, "tag");
        Field classNameField = findFieldRecursively(ComponentModel.class, "className");
        Field bodyTextField = findFieldRecursively(ComponentModel.class, "bodyText");

        // assign test values
        tagField.set(model, "myTag");
        classNameField.set(model, "my.package.MyClass");
        bodyTextField.set(model, "some body text");

        // Act: invoke toString()
        String actual = model.toString();

        // Assert: verify the string matches the expected format
        String expected = "ComponentModel [tag=myTag, className=my.package.MyClass, bodyText=some body text]";
        assertEquals("ComponentModel#toString() should return the formatted string", expected, actual);
    }
}
