package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code mirror(Model)} method of {@link InsertFromJNDIModel}.
 * The test creates a source model, populates all its fields via reflection,
 * invokes {@code mirror} on a target instance and then verifies that every
 * field value has been copied correctly.
 */
public class InsertFromJNDIModel_mirror_2_STest {

    @Test
    public void testMirror() throws Exception {
        // Create two instances: one will act as the source, the other as the target.
        InsertFromJNDIModel source = new InsertFromJNDIModel();
        InsertFromJNDIModel target = new InsertFromJNDIModel();

        // Populate every declared field of the source model with a distinct test value.
        Class<?> modelClass = InsertFromJNDIModel.class;
        for (Field field : modelClass.getDeclaredFields()) {
            field.setAccessible(true);
            Object testValue;
            Class<?> type = field.getType();

            if (type == String.class) {
                testValue = "src-" + field.getName();
            } else if (type == boolean.class || type == Boolean.class) {
                testValue = Boolean.TRUE;
            } else if (type == int.class || type == Integer.class) {
                testValue = 42;
            } else if (type == long.class || type == Long.class) {
                testValue = 123L;
            } else if (type == double.class || type == Double.class) {
                testValue = 3.14;
            } else {
                // For any other type we simply skip it – the mirror method is expected
                // to copy only the fields that are part of the model's state.
                continue;
            }
            field.set(source, testValue);
        }

        // Invoke the protected mirror method (accessible because the test resides in the same package).
        target.mirror(source);

        // Verify that each field in the target now matches the corresponding field in the source.
        for (Field field : modelClass.getDeclaredFields()) {
            field.setAccessible(true);
            Object expected = field.get(source);
            Object actual = field.get(target);
            assertEquals("Field '" + field.getName() + "' was not mirrored correctly", expected, actual);
        }
    }
}
