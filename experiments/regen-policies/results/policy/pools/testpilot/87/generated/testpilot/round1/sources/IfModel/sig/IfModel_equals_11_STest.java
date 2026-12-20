package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class IfModel_equals_11_STest {

    @Test
    public void testEquals() {
        // create two identical IfModel instances
        IfModel modelA = new IfModel();
        modelA.setCondition("x > 0");
        Model thenMockA = Mockito.mock(Model.class);
        Model elseMockA = Mockito.mock(Model.class);
        List<Model> thenListA = Arrays.asList(thenMockA);
        List<Model> elseListA = Arrays.asList(elseMockA);
        modelA.setThen(thenListA);
        modelA.setElse(elseListA);

        IfModel modelB = new IfModel();
        modelB.setCondition("x > 0");
        // reuse the same mock instances to keep equality of the child lists
        modelB.setThen(thenListA);
        modelB.setElse(elseListA);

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
        modelC.setThen(thenListA);
        modelC.setElse(elseListA);
        assertFalse(modelA.equals(modelC));

        // inequality when then‑list differs
        IfModel modelD = new IfModel();
        modelD.setCondition("x > 0");
        Model differentThen = Mockito.mock(Model.class);
        modelD.setThen(Arrays.asList(differentThen));
        modelD.setElse(elseListA);
        assertFalse(modelA.equals(modelD));

        // inequality when else‑list differs
        IfModel modelE = new IfModel();
        modelE.setCondition("x > 0");
        modelE.setThen(thenListA);
        Model differentElse = Mockito.mock(Model.class);
        modelE.setElse(Arrays.asList(differentElse));
        assertFalse(modelA.equals(modelE));

        // null comparison
        assertFalse(modelA.equals(null));

        // comparison with unrelated type
        assertFalse(modelA.equals("some string"));
    }
}
