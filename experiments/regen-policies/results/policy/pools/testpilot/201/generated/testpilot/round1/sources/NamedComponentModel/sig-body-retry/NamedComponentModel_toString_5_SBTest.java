package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test for {@link NamedComponentModel#toString()}.
 */
public class NamedComponentModel_toString_5_SBTest {

    @Test
    public void testToString() throws Exception {
        // Arrange: create a model and inject test values into its private fields.
        NamedComponentModel model = new NamedComponentModel();

        setPrivateField(model, "name", "myName");
        setPrivateField(model, "className", "my.Class");
        setPrivateField(model, "tag", "myTag");
        setPrivateField(model, "bodyText", "some text");

        // Act: obtain the string representation.
        String result = model.toString();

        // Assert: the format must match the implementation contract.
        String expected = "NamedComponentModel [name=myName, className=my.Class, tag=myTag, bodyText=some text]";
        assertEquals("toString() should return the expected formatted string", expected, result);
    }

    /**
     * Utility method to set a private field via reflection, searching the class hierarchy.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Class<?> clazz = target.getClass();
        Field field = null;
        while (clazz != null) {
            try {
                field = clazz.getDeclaredField(fieldName);
                break;
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass(); // look in superclass
            }
        }
        if (field == null) {
            throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy");
        }
        field.setAccessible(true);
        field.set(target, value);
    }
}
