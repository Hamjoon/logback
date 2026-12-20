package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ModelUtil;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class ModelUtil_resetForReuse_1_SBTest {

    @Test
    public void testResetForReuse() {
        // Verify that passing null does not throw an exception
        try {
            ModelUtil.resetForReuse(null);
        } catch (Exception e) {
            fail("resetForReuse(null) should not throw an exception, but threw: " + e);
        }

        // Create a mock Model and verify that resetForReuse() is invoked exactly once
        Model mockModel = mock(Model.class);
        ModelUtil.resetForReuse(mockModel);
        verify(mockModel, times(1)).resetForReuse();

        // Ensure no other interactions occurred
        verifyNoMoreInteractions(mockModel);
    }
}
