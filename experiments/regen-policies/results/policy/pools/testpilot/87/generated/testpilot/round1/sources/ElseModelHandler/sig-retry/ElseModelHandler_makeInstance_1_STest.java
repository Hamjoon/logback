package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ElseModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange – a mock Context (the real Context is not needed for this test)
        Context mockContext = Mockito.mock(Context.class);

        // Create a real ModelInterpretationContext and inject a non‑null If‑branch state.
        ModelInterpretationContext ic = new ModelInterpretationContext();

        // The field that holds the branch state is private; set it via reflection.
        Field branchStateField = ModelInterpretationContext.class.getDeclaredField("ifBranchState");
        branchStateField.setAccessible(true);
        branchStateField.set(ic, IfModel.BranchState.THEN);   // any enum constant is fine

        // Act – invoke the static factory method
        ModelHandlerBase handler = ElseModelHandler.makeInstance(mockContext, ic);

        // Assert – a non‑null handler of the expected concrete type is returned
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an instance of ElseModelHandler",
                handler instanceof ElseModelHandler);
    }
}
