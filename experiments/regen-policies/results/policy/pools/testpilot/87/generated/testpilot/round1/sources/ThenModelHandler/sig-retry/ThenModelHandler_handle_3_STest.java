package ch.qos.logback.core.model.processor.conditional;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.conditional.ThenModelHandler;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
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
        // Mock the Context required by the handler constructor
        Context context = Mockito.mock(Context.class);

        // Mock the ModelInterpretationContext that will be passed to the handler
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // The IfModel stores its branch state in the context under a key.
        // We do not rely on the exact key name – we simply return a truthy
        // value for any key that the handler asks for.
        Mockito.when(mic.getObject(Mockito.anyString()))
               .thenReturn(Boolean.TRUE);   // represents the "then" branch

        // Create a dummy child model that the ThenModel would contain.
        Model child = Mockito.mock(Model.class);
        List<Model> children = Collections.singletonList(child);

        // Mock a ThenModel that returns the above child list.
        ThenModel thenModel = Mockito.mock(ThenModel.class);
        Mockito.when(thenModel.getChildren()).thenReturn(children);

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        ThenModelHandler handler = new ThenModelHandler(context);
        handler.handle(mic, thenModel);

        // ------------------------------------------------------------
        // Assert – verify that the child model was handed to the context
        // ------------------------------------------------------------
        // The handler should delegate processing of each child to the
        // ModelInterpretationContext.
        Mockito.verify(mic, Mockito.times(1)).processModel(child);
        // No error should have been added to the context.
        Mockito.verify(mic, Mockito.never()).addError(Mockito.anyString());
    }
}
