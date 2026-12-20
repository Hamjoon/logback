package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.InOrder;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class DefaultProcessor_process_3_SBTest {

    @Test
    public void testProcessAddsEndInfo() {
        // ----- arrange ---------------------------------------------------------
        // a non‑null model to be processed
        Model model = mock(Model.class);

        // mock the required constructor arguments
        Context context = mock(Context.class);
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);

        // spy on a real DefaultProcessor so we can verify the call to addInfo
        DefaultProcessor processor = spy(new DefaultProcessor(context, mic));

        // suppress the actual logging – we only care that the method is invoked
        doNothing().when(processor).addInfo(anyString());

        // ----- act -------------------------------------------------------------
        processor.process(model);

        // ----- assert -----------------------------------------------------------
        // verify that the informational message is added at the end of processing
        verify(processor).addInfo("End of configuration.");
    }
}
