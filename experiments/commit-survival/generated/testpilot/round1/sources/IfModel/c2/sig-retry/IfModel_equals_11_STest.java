package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link IfModel#equals(Object)}.
 *
 * The original test used {@code setThen(...)} and {@code setElse(...)} which are not
 * present in the current {@code IfModel} API.  To keep the intent of the test while
 * staying compatible with the actual implementation we set the private fields
 * {@code then} and {@code else} via reflection.
 */
public class IfModel_equals_11_STest {

    /**
     * Helper that forces a value into a (possibly private) field.
     */
    private static void setField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(
                    "Unable to set field '" + fieldName + "' on " + target.getClass(), e);
        }
    }

    @Test
    public void testEquals() {
        // ----- equal objects -------------------------------------------------
        // create first IfModel
        IfModel modelA = new IfModel();
        modelA.setCondition("level == INFO");

        Model thenA = Mockito.mock(Model.class);
        Model elseA = Mockito.mock(Model.class);
        // use reflection because the public API does not expose setters for these fields
        setField(modelA, "then", thenA);
        setField(modelA, "else", elseA);

        // create second IfModel with the same state (same condition and same child references)
        IfModel modelB = new IfModel();
        modelB.setCondition("level == INFO");
        setField(modelB, "then", thenA);   // reuse the same mock instances
        setField(modelB, "else", elseA);

        // reflexive, symmetric and transitive basics
        assertTrue("modelA should be equal to itself", modelA.equals(modelA));
        assertTrue("modelA should be equal to modelB", modelA.equals(modelB));
        assertTrue("modelB should be equal to modelA", modelB.equals(modelA));
        assertEquals("hashCode must be consistent with equals", modelA.hashCode(), modelB.hashCode());

        // ----- inequality by different condition -----------------------------
        IfModel modelDiffCond = new IfModel();
        modelDiffCond.setCondition("level == DEBUG");
        setField(modelDiffCond, "then", thenA);
        setField(modelDiffCond, "else", elseA);
        assertFalse("different condition should make models unequal", modelA.equals(modelDiffCond));

        // ----- inequality by different then‑model -----------------------------
        Model differentThen = Mockito.mock(Model.class);
        IfModel modelDiffThen = new IfModel();
        modelDiffThen.setCondition("level == INFO");
        setField(modelDiffThen, "then", differentThen);
        setField(modelDiffThen, "else", elseA);
        assertFalse("different then‑model should make models unequal", modelA.equals(modelDiffThen));

        // ----- inequality by different else‑model -----------------------------
        Model differentElse = Mockito.mock(Model.class);
        IfModel modelDiffElse = new IfModel();
        modelDiffElse.setCondition("level == INFO");
        setField(modelDiffElse, "then", thenA);
        setField(modelDiffElse, "else", differentElse);
        assertFalse("different else‑model should make models unequal", modelA.equals(modelDiffElse));

        // ----- null and unrelated type ----------------------------------------
        assertFalse("model should not be equal to null", modelA.equals(null));
        assertFalse("model should not be equal to an unrelated type", modelA.equals("some string"));
    }
}
