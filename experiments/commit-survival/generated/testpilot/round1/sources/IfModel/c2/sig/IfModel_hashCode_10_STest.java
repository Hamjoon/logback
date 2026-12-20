package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ConditionModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link IfModel#hashCode()}.
 */
public class IfModel_hashCode_10_STest {

    @Test
    public void testHashCode() {
        // Create a fresh IfModel instance and capture its hash code.
        IfModel model = new IfModel();
        int hashWithoutCondition = model.hashCode();

        // The hash code must be stable for the same object state.
        assertEquals("hashCode should be consistent on successive calls",
                hashWithoutCondition, model.hashCode());

        // Introduce a condition and verify that the hash code changes,
        // proving that the condition field participates in the hash calculation.
        ConditionModel mockCondition = Mockito.mock(ConditionModel.class);
        model.setCondition(mockCondition);
        int hashWithCondition = model.hashCode();

        assertNotEquals("hashCode should change after setting a condition",
                hashWithoutCondition, hashWithCondition);

        // Setting the same condition again must not further change the hash code.
        model.setCondition(mockCondition);
        assertEquals("hashCode should remain the same when the same condition is set again",
                hashWithCondition, model.hashCode());
    }
}
