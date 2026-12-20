package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.spi.ErrorCodes;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ThenModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange – create mocks for the required collaborators
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIc = Mockito.mock(ModelInterpretationContext.class);

        // -----------------------------------------------------------------
        // 1) Happy path – the interpretation context is in the THEN branch.
        // -----------------------------------------------------------------
        Mockito.when(mockIc.getIfModelBranchState())
               .thenReturn(IfModel.BranchState.THEN);

        ModelHandlerBase handler = ThenModelHandler.makeInstance(mockContext, mockIc);
        assertNotNull("Handler should not be null when branch state is THEN", handler);
        assertTrue("Handler should be an instance of ThenModelHandler",
                handler instanceof ThenModelHandler);

        // -----------------------------------------------------------------
        // 2) Error path – the interpretation context is NOT in the THEN branch.
        // -----------------------------------------------------------------
        Mockito.when(mockIc.getIfModelBranchState())
               .thenReturn(IfModel.BranchState.ELSE); // any state other than THEN

        try {
            ThenModelHandler.makeInstance(mockContext, mockIc);
            fail("Expected ModelHandlerException when branch state is not THEN");
        } catch (ModelHandlerException e) {
            // Verify that the exception carries the expected error code.
            assertEquals("Error code should indicate unexpected state",
                    ErrorCodes.UNEXPECTED_STATE, e.getErrorCode());
        }
    }
}
