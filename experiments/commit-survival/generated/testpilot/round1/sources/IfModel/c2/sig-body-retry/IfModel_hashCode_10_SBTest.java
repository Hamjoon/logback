package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class IfModel_hashCode_10_SBTest {

    /**
     * Verifies that {@link IfModel#hashCode()} incorporates the {@code condition}
     * field (and therefore changes when the field changes) and that two distinct
     * {@code IfModel} instances that hold the *same* {@code condition} produce the
     * same hash code (assuming the superclass {@code Model} contributes the same
     * value for freshly‑created instances).
     */
    @Test
    public void testHashCode() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – two fresh IfModel instances with identical condition strings.
        // --------------------------------------------------------------------
        IfModel first = new IfModel();
        IfModel second = new IfModel();

        // The 'condition' field in IfModel is a String, not a Model.
        String condition = "myCondition";

        // Use reflection to inject the same condition into both instances.
        setPrivateField(first, "condition", condition);
        setPrivateField(second, "condition", condition);

        // --------------------------------------------------------------------
        // Act – obtain hash codes.
        // --------------------------------------------------------------------
        int hashFirst = first.hashCode();
        int hashSecond = second.hashCode();

        // --------------------------------------------------------------------
        // Assert – identical conditions ⇒ identical hash codes.
        // --------------------------------------------------------------------
        assertEquals(
                "Hash codes should be equal when the condition field is identical",
                hashFirst, hashSecond);

        // --------------------------------------------------------------------
        // Change the condition of the second instance and verify the hash code
        // changes accordingly.
        // --------------------------------------------------------------------
        String anotherCondition = "differentCondition";
        setPrivateField(second, "condition", anotherCondition);
        int hashAfterChange = second.hashCode();

        // The hash must differ because the condition value now differs.
        assertNotEquals(
                "Hash code must change when the condition field changes",
                hashFirst, hashAfterChange);
    }

    /**
     * Utility that sets a private (or otherwise inaccessible) field via reflection.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the field
     * @param value     the new value for the field
     * @throws Exception if reflection fails
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
