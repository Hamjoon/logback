package ch.qos.logback.core.model.processor.conditional;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.model.processor.conditional.ThenModelHandler;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelProcessor;
import ch.qos.logback.core.spi.ErrorCodes;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

/**
 * Test for {@link ThenModelHandler#handle(ModelInterpretationContext, Model)}.
 */
public class ThenModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create the mocks required for the test scenario
        // ------------------------------------------------------------
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        ModelProcessor modelProcessor = Mockito.mock(ModelProcessor.class);

        // The handler asks the context for the current ModelProcessor
        Mockito.when(mic.getModelProcessor()).thenReturn(modelProcessor);

        // The IfModel stores its branch state in the context under the key
        // IfModel.BRANCH_STATE.  For the "then" branch we return the enum value
        // IfModel.BranchState.THEN.
        Mockito.when(mic.getObject(IfModel.BRANCH_STATE))
               .thenReturn(IfModel.BranchState.THEN);

        // Create a dummy child model that the ThenModel would contain.
        Model child = Mockito.mock(Model.class);
        List<Model> children = Collections.singletonList(child);

        // Mock a ThenModel that returns the above child list.
        ThenModel thenModel = Mockito.mock(ThenModel.class);
        Mockito.when(thenModel.getChildren()).thenReturn(children);

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        ThenModelHandler handler = new ThenModelHandler();
        handler.handle(mic, thenModel);

        // ------------------------------------------------------------
        // Assert – verify that the child model was handed to the processor
        // ------------------------------------------------------------
        Mockito.verify(modelProcessor, Mockito.times(1)).processModel(child);
        // No error should have been added to the context.
        Mockito.verify(mic, Mockito.never()).addError(Mockito.anyString());
    }
}
