package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link IfModel#hashCode()}.
 */
public class IfModel_hashCode_10_STest {

    @Test
    public void testHashCode() {
        // Create mock Model objects for the three possible sub‑models
        Model condition = Mockito.mock(Model.class);
        Model thenBranch = Mockito.mock(Model.class);
        Model elseBranch = Mockito.mock(Model.class);

        // First IfModel instance
        IfModel ifModel1 = new IfModel();
        ifModel1.setCondition(condition);
        ifModel1.setThen(thenBranch);
        ifModel1.setElse(elseBranch);

        // Second IfModel instance with the *same* sub‑models (same object references)
        IfModel ifModel2 = new IfModel();
        ifModel2.setCondition(condition);
        ifModel2.setThen(thenBranch);
        ifModel2.setElse(elseBranch);

        // Third IfModel instance that differs in at least one sub‑model
        Model differentCondition = Mockito.mock(Model.class);
        IfModel ifModel3 = new IfModel();
        ifModel3.setCondition(differentCondition);
        ifModel3.setThen(thenBranch);
        ifModel3.setElse(elseBranch);

        // The hash codes of the first two instances must be equal because they contain the same state
        assertEquals("Hash codes should be equal for identical state", ifModel1.hashCode(), ifModel2.hashCode());

        // The hash code of the third instance should differ (high probability) because its condition differs
        assertNotEquals("Hash codes should differ when state differs", ifModel1.hashCode(), ifModel3.hashCode());
    }
}
