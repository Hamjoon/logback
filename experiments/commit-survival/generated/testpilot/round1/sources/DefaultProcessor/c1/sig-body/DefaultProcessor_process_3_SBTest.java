package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link DefaultProcessor#process(Model)}.
 */
public class DefaultProcessor_process_3_SBTest {

    @Test
    public void testProcess() {
        // -------------------------------------------------
        // 1) Non‑null model – happy path
        // -------------------------------------------------
        DefaultProcessor happyProcessor = Mockito.spy(new DefaultProcessor());

        // stub all internal helper methods so that the real logic of `process`
        // can be exercised without side‑effects
        doNothing().when(happyProcessor).initialObjectPush();
        doNothing().when(happyProcessor).mainTraverse(any(Model.class), any());
        doNothing().when(happyProcessor).analyseDependencies(any(Model.class));
        doNothing().when(happyProcessor).traversalLoop(any(), any(Model.class), any(), eq("phase 2"));
        doNothing().when(happyProcessor).addInfo(anyString());
        doNothing().when(happyProcessor).finalObjectPop();
        doNothing().when(happyProcessor).addError(anyString()); // should never be called

        Model dummyModel = Mockito.mock(Model.class);
        happyProcessor.process(dummyModel);

        // verify the expected internal calls
        verify(happyProcessor, times(1)).initialObjectPush();
        verify(happyProcessor, times(1)).mainTraverse(eq(dummyModel), any());
        verify(happyProcessor, times(1)).analyseDependencies(eq(dummyModel));
        verify(happyProcessor, times(1)).traversalLoop(any(), eq(dummyModel), any(), eq("phase 2"));
        verify(happyProcessor, times(1)).addInfo("End of configuration.");
        verify(happyProcessor, times(1)).finalObjectPop();

        // no error should have been reported
        verify(happyProcessor, never()).addError(anyString());

        // -------------------------------------------------
        // 2) Null model – error path
        // -------------------------------------------------
        DefaultProcessor nullProcessor = Mockito.spy(new DefaultProcessor());

        // we only care about the error handling; stub everything else
        doNothing().when(nullProcessor).addError(anyString());
        doNothing().when(nullProcessor).initialObjectPush();
        doNothing().when(nullProcessor).finalObjectPop();

        nullProcessor.process(null);

        // verify that the correct error message was added and that the
        // processing chain was aborted (no other helper methods invoked)
        verify(nullProcessor, times(1)).addError("Expecting non null model to process");
        verify(nullProcessor, never()).initialObjectPush();
        verify(nullProcessor, never()).finalObjectPop();
        verify(nullProcessor, never()).mainTraverse(any(), any());
        verify(nullProcessor, never()).analyseDependencies(any());
        verify(nullProcessor, never()).traversalLoop(any(), any(), any(), anyString());
        verify(nullProcessor, never()).addInfo(anyString());
    }
}
