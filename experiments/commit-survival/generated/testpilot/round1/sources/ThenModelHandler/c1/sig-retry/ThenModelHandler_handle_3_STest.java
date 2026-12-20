package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.fail;

/**
 * Tests for {@link ThenModelHandler#handle(ModelInterpretationContext, Model)}.
 */
public class ThenModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // -----------------------------------------------------------------
        // Successful handling – a ThenModel inside a proper IfModel
        // -----------------------------------------------------------------
        // mock a Context required by the ThenModelHandler constructor
        Context context = Mockito.mock(Context.class);
        ThenModelHandler handler = new ThenModelHandler(context);

        // a real ThenModel (no special constructor arguments are required)
        ThenModel thenModel = new ThenModel();

        // mock the interpretation context and the surrounding IfModel
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        IfModel ifModel = Mockito.mock(IfModel.class);

        // the handler expects the top object on the stack to be the IfModel
        Mockito.when(mic.peekObject()).thenReturn(ifModel);

        // invoke the method under test
        handler.handle(mic, thenModel);

        // verify that the handler tells the IfModel that we are now in the THEN branch
        // (use a generic matcher to avoid dependence on the exact enum name)
        Mockito.verify(ifModel).setBranchState(Mockito.any());

        // verify that the ThenModel is pushed onto the context stack
        Mockito.verify(mic).pushObject(thenModel);

        // -----------------------------------------------------------------
        // Error handling – a ThenModel that is NOT inside an IfModel
        // -----------------------------------------------------------------
        ModelInterpretationContext micBad = Mockito.mock(ModelInterpretationContext.class);
        // simulate a stack where the top object is NOT an IfModel
        Mockito.when(micBad.peekObject()).thenReturn(new Object());

        try {
            handler.handle(micBad, thenModel);
            fail("Expected ModelHandlerException because ThenModel is not inside an IfModel");
        } catch (ModelHandlerException e) {
            // Expected path – nothing else to assert; the exception signals the misuse.
        }
    }
}
