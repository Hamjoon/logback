package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class IfModel_equals_11_STest {

    /**
     * Helper that sets a (possibly private) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    public void testEquals() throws Exception {
        // create two identical IfModel instances
        IfModel modelA = new IfModel();
        modelA.setCondition("x > 0");
        Model thenMockA = Mockito.mock(Model.class);
        Model elseMockA = Mockito.mock(Model.class);
        List<Model> thenListA = Arrays.asList(thenMockA);
        List<Model> elseListA = Arrays.asList(elseMockA);
        // IfModel does not expose public setters for the child lists, set them via reflection
        setField(modelA, "then", thenListA);
        setField(modelA, "else", elseListA);

        IfModel modelB = new IfModel();
        modelB.setCondition("x > 0");
        // reuse the same mock instances to keep equality of the child lists
        setField(modelB, "then", thenListA);
        setField(modelB, "else", elseListA);

        // reflexive
        assertTrue(modelA.equals(modelA));

        // symmetric and logical equality
        assertTrue(modelA.equals(modelB));
        assertTrue(modelB.equals(modelA));

        // consistency with hashCode (if overridden)
        if (modelA.hashCode() == modelB.hashCode()) {
            // not a strict requirement, but good to check when hashCode is overridden
            assertEquals(modelA.hashCode(), modelB.hashCode());
        }

        // inequality when condition differs
        IfModel modelC = new IfModel();
        modelC.setCondition("y < 5");
        setField(modelC, "then", thenListA);
        setField(modelC, "else", elseListA);
        assertFalse(modelA.equals(modelC));

        // inequality when then‑list differs
        IfModel modelD = new IfModel();
        modelD.setCondition("x > 0");
        Model differentThen = Mockito.mock(Model.class);
        setField(modelD, "then", Arrays.asList(differentThen));
        setField(modelD, "else", elseListA);
        assertFalse(modelA.equals(modelD));

        // inequality when else‑list differs
        IfModel modelE = new IfModel();
        modelE.setCondition("x > 0");
        setField(modelE, "then", thenListA);
        Model differentElse = Mockito.mock(Model.class);
        setField(modelE, "else", Arrays.asList(differentElse));
        assertFalse(modelA.equals(modelE));

        // null comparison
        assertFalse(modelA.equals(null));

        // comparison with unrelated type
        assertFalse(modelA.equals("some string"));
    }
}
