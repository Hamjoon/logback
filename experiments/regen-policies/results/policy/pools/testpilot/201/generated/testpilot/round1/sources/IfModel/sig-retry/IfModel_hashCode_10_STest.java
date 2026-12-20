package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link IfModel#hashCode()}.
 */
public class IfModel_hashCode_10_STest {

    /**
     * Utility to set a private field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    public void testHashCode() throws Exception {
        // Create mock Model objects for the three possible sub‑models
        Model conditionModel = Mockito.mock(Model.class);
        Model thenBranch = Mockito.mock(Model.class);
        Model elseBranch = Mockito.mock(Model.class);

        // First IfModel instance
        IfModel ifModel1 = new IfModel();
        setField(ifModel1, "condition", "myCondition");   // condition is a String
        setField(ifModel1, "then", thenBranch);
        setField(ifModel1, "else", elseBranch);

        // Second IfModel instance with the *same* sub‑models (same object references)
        IfModel ifModel2 = new IfModel();
        setField(ifModel2, "condition", "myCondition");
        setField(ifModel2, "then", thenBranch);
        setField(ifModel2, "else", elseBranch);

        // Third IfModel instance that differs in at least one sub‑model
        Model differentCondition = Mockito.mock(Model.class);
        IfModel ifModel3 = new IfModel();
        setField(ifModel3, "condition", "differentCondition");
        setField(ifModel3, "then", thenBranch);
        setField(ifModel3, "else", elseBranch);

        // The hash codes of the first two instances must be equal because they contain the same state
        assertEquals("Hash codes should be equal for identical state",
                ifModel1.hashCode(), ifModel2.hashCode());

        // The hash code of the third instance should differ (high probability) because its condition differs
        assertNotEquals("Hash codes should differ when state differs",
                ifModel1.hashCode(), ifModel3.hashCode());
    }
}
