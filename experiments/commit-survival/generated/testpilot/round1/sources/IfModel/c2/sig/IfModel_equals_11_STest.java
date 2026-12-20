package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link IfModel#equals(Object)}.
 */
public class IfModel_equals_11_STest {

    @Test
    public void testEquals() {
        // ----- equal objects -------------------------------------------------
        // create first IfModel
        IfModel modelA = new IfModel();
        modelA.setCondition("level == INFO");

        Model thenA = Mockito.mock(Model.class);
        Model elseA = Mockito.mock(Model.class);
        modelA.setThen(thenA);
        modelA.setElse(elseA);

        // create second IfModel with the same state (same condition and same child references)
        IfModel modelB = new IfModel();
        modelB.setCondition("level == INFO");
        modelB.setThen(thenA);   // reuse the same mock instances
        modelB.setElse(elseA);

        // reflexive, symmetric and transitive basics
        assertTrue("modelA should be equal to itself", modelA.equals(modelA));
        assertTrue("modelA should be equal to modelB", modelA.equals(modelB));
        assertTrue("modelB should be equal to modelA", modelB.equals(modelA));
        assertEquals("hashCode must be consistent with equals", modelA.hashCode(), modelB.hashCode());

        // ----- inequality by different condition -----------------------------
        IfModel modelDiffCond = new IfModel();
        modelDiffCond.setCondition("level == DEBUG");
        modelDiffCond.setThen(thenA);
        modelDiffCond.setElse(elseA);
        assertFalse("different condition should make models unequal", modelA.equals(modelDiffCond));

        // ----- inequality by different then‑model -----------------------------
        Model differentThen = Mockito.mock(Model.class);
        IfModel modelDiffThen = new IfModel();
        modelDiffThen.setCondition("level == INFO");
        modelDiffThen.setThen(differentThen);
        modelDiffThen.setElse(elseA);
        assertFalse("different then‑model should make models unequal", modelA.equals(modelDiffThen));

        // ----- inequality by different else‑model -----------------------------
        Model differentElse = Mockito.mock(Model.class);
        IfModel modelDiffElse = new IfModel();
        modelDiffElse.setCondition("level == INFO");
        modelDiffElse.setThen(thenA);
        modelDiffElse.setElse(differentElse);
        assertFalse("different else‑model should make models unequal", modelA.equals(modelDiffElse));

        // ----- null and unrelated type ----------------------------------------
        assertFalse("model should not be equal to null", modelA.equals(null));
        assertFalse("model should not be equal to an unrelated type", modelA.equals("some string"));
    }
}
