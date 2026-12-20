package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.InOrder;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class DefaultProcessor_process_3_SBTest {

    @Test
    public void testProcess() {
        // ----- arrange ---------------------------------------------------------
        // a non‑null model to be processed
        Model model = mock(Model.class);

        // spy on a real DefaultProcessor so we can verify internal calls
        DefaultProcessor processor = spy(new DefaultProcessor());

        // suppress side‑effects of the internal helper methods
        doNothing().when(processor).initialObjectPush();
        doNothing().when(processor).mainTraverse(eq(model), any());
        doNothing().when(processor).analyseDependencies(eq(model));
        doNothing().when(processor).traversalLoop(any(), eq(model), any(), eq("phase 2"));
        doNothing().when(processor).finalObjectPop();

        // capture the informational message – we only need to verify its content
        doNothing().when(processor).addInfo(anyString());

        // ----- act -------------------------------------------------------------
        processor.process(model);

        // ----- assert -----------------------------------------------------------
        // verify that the internal steps are invoked **in the correct order**
        InOrder inOrder = inOrder(processor);
        inOrder.verify(processor).initialObjectPush();
        inOrder.verify(processor).mainTraverse(eq(model), any());
        inOrder.verify(processor).analyseDependencies(eq(model));
        inOrder.verify(processor).traversalLoop(any(), eq(model), any(), eq("phase 2"));
        inOrder.verify(processor).addInfo("End of configuration.");
        inOrder.verify(processor).finalObjectPop();
    }
}
