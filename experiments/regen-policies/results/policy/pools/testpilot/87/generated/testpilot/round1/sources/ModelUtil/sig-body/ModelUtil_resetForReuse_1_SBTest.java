package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ModelUtil;
import org.junit.Test;
import org.mockito.Mockito;
import static org.junit.Assert.*;

public class ModelUtil_resetForReuse_1_SBTest {

    @Test
    public void testResetForReuse() {
        // Case 1: model is null – method should simply return without throwing.
        try {
            ModelUtil.resetForReuse(null);
        } catch (Exception e) {
            fail("resetForReuse(null) should not throw, but threw: " + e);
        }

        // Case 2: model is non‑null – resetForReuse() on the model should be invoked exactly once.
        Model mockModel = Mockito.mock(Model.class);
        ModelUtil.resetForReuse(mockModel);
        Mockito.verify(mockModel, Mockito.times(1)).resetForReuse();
    }
}
