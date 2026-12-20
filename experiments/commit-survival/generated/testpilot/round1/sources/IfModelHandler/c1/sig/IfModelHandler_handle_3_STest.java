package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.conditional.Condition;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.util.Collections;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class IfModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // ----- Arrange -------------------------------------------------------
        // Mock the Context – not used directly by the test but required by MIC
        Context mockContext = mock(Context.class);

        // Mock the child model handler that will be asked to process the IfModel's children
        ModelHandlerBase mockChildHandler = mock(ModelHandlerBase.class);

        // Mock the ModelInterpretationContext (MIC)
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.getContext()).thenReturn(mockContext);
        when(mic.getModelHandler()).thenReturn(mockChildHandler);

        // Create a simple child model – the content is irrelevant for this test
        Model child = mock(Model.class);

        // Build an IfModel with a condition that evaluates to true.
        // The literal string "true" is understood by Logback's PropertyEvalScriptBuilder
        // as a boolean true expression.
        IfModel ifModel = new IfModel();
        ifModel.setCondition("true");
        ifModel.addChild(child); // add a single child to be processed

        // Instance of the handler under test
        IfModelHandler handler = new IfModelHandler();

        // ----- Act -----------------------------------------------------------
        handler.handle(mic, ifModel);

        // ----- Assert --------------------------------------------------------
        // Verify that the branch state TRUE was pushed onto the MIC stack
        InOrder inOrder = inOrder(mic, mockChildHandler);
        inOrder.verify(mic).pushObject(IfModel.BranchState.TRUE);

        // Verify that the child handler was asked to process the children of the IfModel
        inOrder.verify(mockChildHandler).handleChildren(eq(mic), eq(ifModel.getChildren()));

        // Verify that the branch state was popped after processing
        inOrder.verify(mic).popObject();

        // No other interactions should have occurred
        verifyNoMoreInteractions(mic, mockChildHandler);
    }
}
