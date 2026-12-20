package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests the protected {@code mirror(Model)} method of {@link IfModel}.
 * The test creates a source {@code IfModel}, populates all mutable
 * (non‑static, non‑final) fields with distinct values, invokes {@code mirror}
 * on a fresh target instance and then verifies that each field in the
 * target has been copied from the source.
 */
public class IfModel_mirror_2_STest {

    @Test
    public void testMirror() throws Exception {
        // Arrange: create source and target IfModel instances
        IfModel source = new IfModel();
        IfModel target = new IfModel();

        // Populate every mutable field of the source with a distinct value
        Class<?> clazz = IfModel.class;
        for (Field field : clazz.getDeclaredFields()) {
            int mods = field.getModifiers();
            if (Modifier.isStatic(mods) || Modifier.isFinal(mods)) {
                continue; // skip static or final fields
            }
            field.setAccessible(true);
            Class<?> type = field.getType();
            Object value;
            if (type == String.class) {
                value = field.getName() + "_value";
            } else if (type == int.class || type == Integer.class) {
                value = 123;
            } else if (type == boolean.class || type == Boolean.class) {
                value = true;
            } else if (type == long.class || type == Long.class) {
                value = 456L;
            } else if (type == double.class || type == Double.class) {
                value = 3.14;
            } else if (type.isEnum()) {
                Object[] constants = type.getEnumConstants();
                value = constants.length > 0 ? constants[0] : null;
            } else {
                // For any other reference type, create a Mockito mock
                value = Mockito.mock(type);
            }
            // Attempt to set the value; ignore if the field cannot be set
            try {
                field.set(source, value);
            } catch (IllegalArgumentException ignored) {
                // Some fields may be read‑only; they will be ignored for the purpose of this test
            }
        }

        // Act: mirror the source into the target
        target.mirror(source);

        // Assert: every mutable field in the target should equal the source's field
        for (Field field : clazz.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) {
                continue; // static fields are not part of the instance state
            }
            field.setAccessible(true);
            Object expected = field.get(source);
            Object actual = field.get(target);
            assertThat("Field '" + field.getName() + "' should be mirrored",
                    actual, Matchers.equalTo(expected));
        }
    }
}
