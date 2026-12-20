package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Objects;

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
        // Arrange – two fresh IfModel instances and a mock Model to act as the
        //           condition.  The mock is the same object for both instances.
        // --------------------------------------------------------------------
        IfModel first = new IfModel();
        IfModel second = new IfModel();

        Model conditionMock = Mockito.mock(Model.class);

        // Use reflection to inject the mock into the private 'condition' field.
        setPrivateField(first, "condition", conditionMock);
        setPrivateField(second, "condition", conditionMock);

        // --------------------------------------------------------------------
        // Act – obtain hash codes.
        // --------------------------------------------------------------------
        int hashFirst = first.hashCode();
        int hashSecond = second.hashCode();

        // --------------------------------------------------------------------
        // Assert – identical conditions ⇒ identical hash codes.
        // --------------------------------------------------------------------
        assertEquals("Hash codes should be equal when the condition field is identical",
                hashFirst, hashSecond);

        // --------------------------------------------------------------------
        // Change the condition of the second instance and verify the hash code
        // changes accordingly.
        // --------------------------------------------------------------------
        Model anotherCondition = Mockito.mock(Model.class);
        setPrivateField(second, "condition", anotherCondition);
        int hashAfterChange = second.hashCode();

        // The hash must differ because the Objects.hash(...) part now uses a
        // different value.  Collisions are theoretically possible but extremely
        // unlikely with distinct mock objects.
        assertNotEquals("Hash code must change when the condition field changes",
                hashFirst, hashAfterChange);
    }

    /**
     * Utility that sets a private (or otherwise inaccessible) field via reflection.
     *
     * @param target the object whose field should be modified
     * @param fieldName the name of the field
     * @param value the new value for the field
     * @throws Exception if reflection fails
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
