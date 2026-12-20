package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.conditional.Condition;
import ch.qos.logback.core.joran.conditional.PropertyEvalScriptBuilder;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;

public class IfModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare the objects required for the test
        // -----------------------------------------------------------------
        // a) a real Context (required by ModelInterpretationContext)
        Context context = new ContextBase();

        // b) the ModelInterpretationContext that will be passed to the handler
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // c) an IfModel with an arbitrary condition string (the actual value is
        //    irrelevant because we will mock the static builder that creates the
        //    Condition instance)
        IfModel ifModel = new IfModel();
        // the setter name is `setCondition` in the current Logback source
        ifModel.setCondition("anyConditionString");

        // d) a mock Condition that will return `true` when evaluated
        Condition conditionMock = Mockito.mock(Condition.class);
        Mockito.when(conditionMock.evaluate(Mockito.any())).thenReturn(true);

        // -----------------------------------------------------------------
        // 2. Mock the static method PropertyEvalScriptBuilder.build(...)
        // -----------------------------------------------------------------
        try (MockedStatic<PropertyEvalScriptBuilder> mockedBuilder =
                     Mockito.mockStatic(PropertyEvalScriptBuilder.class)) {

            mockedBuilder.when(() ->
                    PropertyEvalScriptBuilder.build(Mockito.anyString(), Mockito.any(Context.class)))
                    .thenReturn(conditionMock);

            // -----------------------------------------------------------------
            // 3. Invoke the method under test
            // -----------------------------------------------------------------
            new IfModelHandler().handle(mic, ifModel);
        }

        // -----------------------------------------------------------------
        // 4. Verify that a BranchState model has been pushed onto the stack
        //    and that its internal boolean flag reflects the condition result
        // -----------------------------------------------------------------
        // The ModelInterpretationContext keeps a private Stack<Model> called
        // `modelStack`.  We reach into it via reflection.
        Field stackField = ModelInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Model> modelStack = (Stack<Model>) stackField.get(mic);

        assertFalse("The model stack should not be empty after handling", modelStack.isEmpty());

        // The top element must be an instance of IfModel.BranchState
        Model top = modelStack.peek();
        assertTrue("Top of the stack must be a BranchState", top instanceof IfModel.BranchState);

        // Extract the private boolean field that stores the condition outcome.
        Field resultField = IfModel.BranchState.class.getDeclaredField("conditionResult");
        resultField.setAccessible(true);
        boolean conditionResult = resultField.getBoolean(top);

        // Because our mocked Condition returned true, the BranchState must hold true.
        assertTrue("BranchState should contain the true condition result", conditionResult);
    }
}
