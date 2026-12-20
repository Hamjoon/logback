package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link DefaultProcessor#process(Model)}.
 *
 * <p>
 * The original test tried to verify calls to private helper methods and used a
 * no‑arg constructor that does not exist.  This version adapts the test to the
 * public API of {@code DefaultProcessor}:
 * <ul>
 *   <li>Creates a {@code DefaultProcessor} with the required {@code Context}
 *       and {@code ModelInterpretationContext} constructor arguments (both
 *       mocked).</li>
 *   <li>Spies on the processor only to verify the public/protected
 *       {@code addInfo} and {@code addError} callbacks – the private helper
 *       methods cannot be accessed from a test.</li>
 *   <li>Ensures the happy‑path does not report errors and logs the expected
 *       end‑of‑configuration message.</li>
 *   <li>Ensures the error‑path (null model) reports the correct error and does
 *       not log the end‑of‑configuration message.</li>
 * </ul>
 * </p>
 */
public class DefaultProcessor_process_3_SBTest {

    @Test
    public void testProcess_happyPath() {
        // -------------------------------------------------
        // 1) Non‑null model – happy path
        // -------------------------------------------------
        // Mock the required constructor arguments
        Context mockContext = mock(Context.class);
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);

        // Create a spy so we can verify the protected addInfo / addError calls
        DefaultProcessor processor = Mockito.spy(new DefaultProcessor(mockContext, mockMic));

        // Stub the protected addInfo / addError methods to avoid any side‑effects
        doNothing().when(processor).addInfo(anyString());
        doNothing().when(processor).addError(anyString());

        // Dummy model to pass to process()
        Model dummyModel = mock(Model.class);

        // Execute the method under test
        processor.process(dummyModel);

        // Verify the expected observable behaviour
        verify(processor, times(1)).addInfo("End of configuration.");
        verify(processor, never()).addError(anyString());
    }

    @Test
    public void testProcess_nullModel() {
        // -------------------------------------------------
        // 2) Null model – error path
        // -------------------------------------------------
        Context mockContext = mock(Context.class);
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);

        DefaultProcessor processor = Mockito.spy(new DefaultProcessor(mockContext, mockMic));

        // Stub the protected addInfo / addError methods
        doNothing().when(processor).addInfo(anyString());
        doNothing().when(processor).addError(anyString());

        // Invoke with a null model
        processor.process(null);

        // Verify that the correct error message is reported and no info is logged
        verify(processor, times(1)).addError("Expecting non null model to process");
        verify(processor, never()).addInfo(anyString());
    }
}
