package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code mirror(Model)} method of {@link ComponentModel}.
 * The test creates two concrete instances of {@code ComponentModel} (via anonymous
 * subclasses), populates a few private fields on the source instance using reflection,
 * invokes {@code mirror} on the target instance and finally verifies that the
 * corresponding fields have been copied.
 *
 * The original test failed because the fields {@code name}, {@code inError}
 * and {@code errorMsg} are declared in the superclass {@link Model}, not directly
 * in {@link ComponentModel}. The fix retrieves those fields from {@code Model.class}
 * instead of {@code ComponentModel.class}.
 */
public class ComponentModel_mirror_2_STest {

    @Test
    public void testMirror() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a source ComponentModel and set its private state via reflection
        // --------------------------------------------------------------------
        ComponentModel source = new ComponentModel() { };

        // The fields are declared in the superclass Model
        Class<?> modelClass = Model.class;

        // name field
        Field nameField = modelClass.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(source, "sourceComponent");

        // inError field (primitive boolean, but reflection accepts Boolean)
        Field inErrorField = modelClass.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        inErrorField.set(source, Boolean.TRUE);

        // errorMsg field
        Field errorMsgField = modelClass.getDeclaredField("errorMsg");
        errorMsgField.setAccessible(true);
        errorMsgField.set(source, "simulated error");

        // --------------------------------------------------------------------
        // 2. Create a target ComponentModel (initially empty)
        // --------------------------------------------------------------------
        ComponentModel target = new ComponentModel() { };

        // --------------------------------------------------------------------
        // 3. Invoke the protected mirror method via reflection
        // --------------------------------------------------------------------
        Method mirrorMethod = ComponentModel.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(target, source);

        // --------------------------------------------------------------------
        // 4. Verify that the fields have been copied from source to target
        // --------------------------------------------------------------------
        assertEquals("sourceComponent", nameField.get(target));
        assertEquals(Boolean.TRUE, inErrorField.get(target));
        assertEquals("simulated error", errorMsgField.get(target));
    }
}
