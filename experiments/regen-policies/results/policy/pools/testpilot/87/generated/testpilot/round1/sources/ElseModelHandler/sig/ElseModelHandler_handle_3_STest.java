package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ElseModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // Arrange
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        ElseModel elseModel = Mockito.mock(ElseModel.class);

        // Simulate that the preceding <if> evaluated to FALSE, therefore the <else> block must be processed.
        Mockito.when(mic.getObject(IfModel.BRANCH_STATE)).thenReturn(IfModel.BranchState.FALSE);

        // Act
        new ElseModelHandler().handle(mic, elseModel);

        // Assert – the handler should push the else model onto the stack and interpret its children.
        Mockito.verify(mic).pushModelStack(elseModel);
        Mockito.verify(mic).interpretChildren(elseModel);
    }
}
