package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ElseModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // Arrange
        ElseModelHandler handler = new ElseModelHandler();

        // Mock the ModelInterpretationContext
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);

        // Mock an ElseModel with a single child
        ElseModel elseModel = mock(ElseModel.class);
        Model child = mock(Model.class);
        when(elseModel.getChildren()).thenReturn(Collections.singletonList(child));

        // Simulate that the preceding <if> evaluated to FALSE
        when(mic.getObject(IfModel.BRANCH_STATE)).thenReturn(IfModel.BranchState.FALSE);

        // Act
        handler.handle(mic, elseModel);

        // Assert
        // The handler should push a new TRUE branch state so that the <else> block is processed
        verify(mic).pushObject(IfModel.BRANCH_STATE, IfModel.BranchState.TRUE);

        // The child model inside the <else> block should be handed to the context for processing
        verify(mic).handleModel(child);

        // No error should be added to the context
        verify(mic, never()).addError(anyString());
    }
}
