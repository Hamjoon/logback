package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ElseModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        // Context required by the handler constructor
        Context context = mock(Context.class);
        ElseModelHandler handler = new ElseModelHandler(context);

        // Real ElseModel instance – we add a mocked child model to it
        ElseModel elseModel = new ElseModel();
        Model child = mock(Model.class);
        elseModel.addChild(child);               // works with the current Logback API

        // Mocked interpretation context
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);

        // -----------------------------------------------------------------
        // The IF‑branch state constants are defined as an inner enum of IfModel.
        // To keep the test independent of the exact API (the enum may be
        // missing in some older versions), we obtain them via reflection.
        // -----------------------------------------------------------------
        Class<?> branchStateClass = Class.forName(
                "ch.qos.logback.core.model.conditional.IfModel$BranchState");
        Object falseState = Enum.valueOf((Class<Enum>) branchStateClass, "FALSE");
        Object trueState  = Enum.valueOf((Class<Enum>) branchStateClass, "TRUE");

        // Simulate that the preceding <if> evaluated to FALSE
        when(mic.getObject(anyString())).thenReturn(falseState);

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        handler.handle(mic, elseModel);

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // The handler should push a TRUE branch state so that the <else> block is processed
        verify(mic).pushObject(anyString(), eq(trueState));

        // The child model inside the <else> block should be handed to the context for processing
        verify(mic).handleModel(child);

        // No error should be added to the context
        verify(mic, never()).addError(anyString());
    }
}
