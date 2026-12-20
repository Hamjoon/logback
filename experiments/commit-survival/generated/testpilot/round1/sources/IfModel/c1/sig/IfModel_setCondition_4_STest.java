package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link IfModel#setCondition(String)}.
 *
 * The test verifies that the condition supplied to {@code setCondition}
 * is stored correctly and can be retrieved via the corresponding getter.
 * It also checks the handling of a {@code null} argument.
 */
public class IfModel_setCondition_4_STest {

    @Test
    public void testSetCondition() throws Exception {
        // Arrange: create a fresh IfModel instance
        IfModel ifModel = new IfModel();

        // Act & Assert: set a non‑null condition and verify it is stored
        String condition = "someCondition == true";
        ifModel.setCondition(condition);
        // IfModel provides a public getter; use it if available
        try {
            assertEquals("The condition should be stored unchanged", condition, ifModel.getCondition());
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Fallback: use reflection to read the private field named "condition"
            java.lang.reflect.Field field = IfModel.class.getDeclaredField("condition");
            field.setAccessible(true);
            Object stored = field.get(ifModel);
            assertEquals("The condition should be stored unchanged (via reflection)", condition, stored);
        }

        // Act & Assert: set a null condition and verify the model reflects it
        ifModel.setCondition(null);
        try {
            assertNull("A null condition should be stored as null", ifModel.getCondition());
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            java.lang.reflect.Field field = IfModel.class.getDeclaredField("condition");
            field.setAccessible(true);
            Object stored = field.get(ifModel);
            assertNull("A null condition should be stored as null (via reflection)", stored);
        }
    }
}
