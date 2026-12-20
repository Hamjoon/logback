package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ModelUtil;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelUtil#resetForReuse(Model)}.
 */
public class ModelUtil_resetForReuse_1_SBTest {

    @Test
    public void testResetForReuse() {
        // 1. Passing a null model must be a no‑op and must not throw.
        ModelUtil.resetForReuse(null);

        // 2. Passing a non‑null model must invoke its resetForReuse() exactly once.
        Model mockModel = Mockito.mock(Model.class);
        ModelUtil.resetForReuse(mockModel);
        Mockito.verify(mockModel, Mockito.times(1)).resetForReuse();
        // Ensure no other interactions occurred.
        Mockito.verifyNoMoreInteractions(mockModel);
    }
}
