package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Verifies the behaviour of {@link ElseModelHandler} when the preceding {@code <if>}
 * element evaluated to {@code FALSE}. In that situation the {@code <else>} block must be
 * processed and the branch state must be updated to {@code SKIP} so that any subsequent
 * {@code <else-if>} or {@code <else>} elements are ignored.
 */
public class ElseModelHandler_handle_3_STest {

    @Test
    public void testHandleWhenIfBranchIsFalse() throws ModelHandlerException {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // Mock the Logback context – the handler only needs it for construction.
        Context context = Mockito.mock(Context.class);

        // Mock the interpretation context that is passed to the handler.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // Mock the <else> model that the handler will receive.
        ElseModel elseModel = Mockito.mock(ElseModel.class);

        // Simulate the situation where the preceding <if> evaluated to FALSE.
        Mockito.when(mic.getObject(IfModel.BRANCH_STATE))
               .thenReturn(IfModel.BranchState.FALSE);

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        new ElseModelHandler(context).handle(mic, elseModel);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // The handler must ask the interpretation context for the current branch
        // state.
        Mockito.verify(mic).getObject(IfModel.BRANCH_STATE);

        // Because the branch was FALSE the handler must interpret the children of
        // the <else> element.
        Mockito.verify(mic).interpretChildren(elseModel);

        // After processing the <else> block the branch state must be set to SKIP
        // so that any following conditional elements are ignored.
        Mockito.verify(mic).pushObject(IfModel.BRANCH_STATE, IfModel.BranchState.SKIP);
    }
}
