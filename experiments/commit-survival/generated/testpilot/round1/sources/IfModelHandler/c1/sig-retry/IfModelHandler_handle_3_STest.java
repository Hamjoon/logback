package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.InOrder;

import java.util.Stack;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class IfModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // ----- Arrange -------------------------------------------------------
        // Mock the Context – required by the handler constructor
        Context mockContext = mock(Context.class);

        // Mock the child model handler that will be asked to process the IfModel's children
        ModelHandlerBase mockChildHandler = mock(ModelHandlerBase.class);

        // Mock the ModelInterpretationContext (MIC)
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.getContext()).thenReturn(mockContext);

        // The MIC keeps a stack of model handlers; we need to make sure the top of that
        // stack returns our mock child handler.
        Stack<ModelHandlerBase> handlerStack = new Stack<>();
        handlerStack.push(mockChildHandler);
        when(mic.getModelHandlerStack()).thenReturn(handlerStack);

        // Create a simple child model – the content is irrelevant for this test
        Model child = mock(Model.class);

        // Build an IfModel with a condition that evaluates to true.
        // The literal string "true" is understood by Logback's PropertyEvalScriptBuilder
        // as a boolean true expression.
        IfModel ifModel = new IfModel();
        ifModel.setCondition("true");
        // The API in this version uses addModel() to attach a child.
        ifModel.addModel(child);

        // Instance of the handler under test (requires a Context)
        IfModelHandler handler = new IfModelHandler(mockContext);

        // ----- Act -----------------------------------------------------------
        handler.handle(mic, ifModel);

        // ----- Assert --------------------------------------------------------
        // Verify that the branch state TRUE was pushed onto the MIC stack,
        // that the child handler processed the children, and that the state was popped.
        InOrder inOrder = inOrder(mic, mockChildHandler);
        inOrder.verify(mic).pushObject(IfModelHandler.BranchState.TRUE);
        inOrder.verify(mockChildHandler).handleChildren(eq(mic), anyList());
        inOrder.verify(mic).popObject();

        // No other interactions should have occurred
        verifyNoMoreInteractions(mic, mockChildHandler);
    }
}
