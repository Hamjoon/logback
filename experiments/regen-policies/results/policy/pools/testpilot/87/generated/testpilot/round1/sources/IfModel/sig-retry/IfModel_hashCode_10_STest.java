package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class IfModel_hashCode_10_STest {

    @Test
    public void testHashCode() throws Exception {
        // create two identical IfModel instances
        IfModel model1 = new IfModel();
        IfModel model2 = new IfModel();

        // mock the Model children that IfModel holds
        Model thenModel = Mockito.mock(Model.class);
        Model elseModel = Mockito.mock(Model.class);

        // a simple String condition (the real type of IfModel.condition is String)
        String condition = "someCondition";

        // inject the mocks via reflection (IfModel does not expose setters)
        setField(model1, "condition", condition);
        setField(model1, "then", thenModel);
        setField(model1, "else", elseModel);

        setField(model2, "condition", condition);
        setField(model2, "then", thenModel);
        setField(model2, "else", elseModel);

        // hashCode must be deterministic
        int firstCall = model1.hashCode();
        int secondCall = model1.hashCode();
        assertEquals("hashCode should be deterministic", firstCall, secondCall);

        // equal (identical) objects must have the same hash code
        assertEquals("Identical IfModel instances should have equal hashCodes",
                model1.hashCode(), model2.hashCode());

        // a different condition should (very likely) produce a different hash code
        IfModel model3 = new IfModel();
        String differentCondition = "differentCondition";
        setField(model3, "condition", differentCondition);
        setField(model3, "then", thenModel);
        setField(model3, "else", elseModel);

        assertNotEquals("IfModel with a different condition should have a different hashCode",
                model1.hashCode(), model3.hashCode());
    }

    /**
     * Helper that sets the first field whose name (case‑insensitive) contains the supplied
     * {@code namePart} to the given {@code value}. This works for the private fields of
     * {@link IfModel} without needing to know their exact names.
     */
    private static void setField(Object target, String namePart, Object value) throws Exception {
        for (Field field : target.getClass().getDeclaredFields()) {
            if (field.getName().toLowerCase().contains(namePart.toLowerCase())) {
                field.setAccessible(true);
                field.set(target, value);
                return;
            }
        }
        throw new NoSuchFieldException(
                "No field containing '" + namePart + "' found in " + target.getClass());
    }
}
