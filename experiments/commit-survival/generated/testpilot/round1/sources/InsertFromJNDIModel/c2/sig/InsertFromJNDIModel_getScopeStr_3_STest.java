package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link InsertFromJNDIModel#getScopeStr()}.
 *
 * The test verifies two behaviours:
 * <ul>
 *   <li>When the {@code scope} property has not been set, {@code getScopeStr()} returns {@code null}.</li>
 *   <li>After the {@code scope} property is set (via the public setter if present, otherwise via reflection),
 *       {@code getScopeStr()} returns the exact string that was set.</li>
 * </ul>
 */
public class InsertFromJNDIModel_getScopeStr_3_STest {

    @Test
    public void testGetScopeStr() throws Exception {
        // Create a fresh model instance.
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // 1. Default state – no scope has been defined.
        // The contract of InsertFromJNDIModel is that an unset scope yields null.
        assertNull("Scope string should be null before any value is set", model.getScopeStr());

        // 2. Set a concrete scope value.
        // Prefer the public setter if it exists; otherwise fall back to reflection.
        try {
            // Attempt to call a conventional setter.
            model.getClass()
                 .getMethod("setScope", String.class)
                 .invoke(model, "context");
        } catch (NoSuchMethodException e) {
            // No public setter – manipulate the private field directly.
            Field scopeField = model.getClass().getDeclaredField("scope");
            scopeField.setAccessible(true);
            scopeField.set(model, "context");
        }

        // Verify that the getter now returns the value we set.
        assertEquals("Scope string should reflect the value that was set", "context", model.getScopeStr());
    }
}
