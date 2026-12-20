package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests the {@code resetForReuse()} method of {@link Model}.
 * The test verifies that:
 * <ul>
 *   <li>the {@code handled} flag is cleared</li>
 *   <li>the {@code skipped} flag is cleared</li>
 *   <li>all sub‑models receive a recursive {@code resetForReuse()} call</li>
 * </ul>
 */
public class Model_resetForReuse_6_SBTest {

    @Test
    public void testResetForReuse() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a concrete Model instance (Model is not abstract in the
        //    current Logback version, but we guard against it by using an
        //    anonymous subclass if needed).
        // -----------------------------------------------------------------
        Model model = new Model() { /* no extra behaviour */ };

        // -----------------------------------------------------------------
        // 2. Force the internal state to a non‑default condition:
        //    handled = true, skipped = true.
        // -----------------------------------------------------------------
        setPrivateBoolean(model, "handled", true);
        setPrivateBoolean(model, "skipped", true);

        // -----------------------------------------------------------------
        // 3. Prepare a mock sub‑model and inject it into the private
        //    {@code subModels} list.
        // -----------------------------------------------------------------
        Model subModel = Mockito.mock(Model.class);
        List<Model> subModels = new ArrayList<>();
        subModels.add(subModel);
        setPrivateField(model, "subModels", subModels);

        // -----------------------------------------------------------------
        // 4. Invoke the method under test.
        // -----------------------------------------------------------------
        model.resetForReuse();

        // -----------------------------------------------------------------
        // 5. Verify that the flags have been cleared.
        // -----------------------------------------------------------------
        assertFalse("handled flag should be false after reset", getPrivateBoolean(model, "handled"));
        assertFalse("skipped flag should be false after reset", getPrivateBoolean(model, "skipped"));

        // -----------------------------------------------------------------
        // 6. Verify that the sub‑model received a recursive call.
        // -----------------------------------------------------------------
        Mockito.verify(subModel, Mockito.times(1)).resetForReuse();
    }

    // -----------------------------------------------------------------
    // Helper methods for reflective access to private fields.
    // -----------------------------------------------------------------
    private static void setPrivateBoolean(Object target, String fieldName, boolean value) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.setBoolean(target, value);
    }

    private static boolean getPrivateBoolean(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.getBoolean(target);
    }

    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
