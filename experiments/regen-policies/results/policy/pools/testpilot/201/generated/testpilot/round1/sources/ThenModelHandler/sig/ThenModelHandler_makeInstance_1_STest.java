package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

public class ThenModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws ModelHandlerException {
        // Arrange: mock the required collaborators
        Context context = Mockito.mock(Context.class);
        ModelInterpretationContext ic = Mockito.mock(ModelInterpretationContext.class);

        // The model that the handler should process – a real ThenModel instance
        ThenModel thenModel = new ThenModel();

        // Mock the parent IfModel and configure its branch state to THEN
        IfModel ifModel = Mockito.mock(IfModel.class);
        Mockito.when(ifModel.getBranchState()).thenReturn(IfModel.BranchState.THEN);

        // Stub the interpretation context to return the models above
        Mockito.when(ic.getModel()).thenReturn(thenModel);
        Mockito.when(ic.getParentModel()).thenReturn(ifModel);

        // Act: invoke the static factory method
        ModelHandlerBase handler = ThenModelHandler.makeInstance(context, ic);

        // Assert: a non‑null handler of the expected concrete type is returned
        assertNotNull("Handler should not be null", handler);
        assertThat("Handler should be an instance of ThenModelHandler", handler, instanceOf(ThenModelHandler.class));
    }
}
