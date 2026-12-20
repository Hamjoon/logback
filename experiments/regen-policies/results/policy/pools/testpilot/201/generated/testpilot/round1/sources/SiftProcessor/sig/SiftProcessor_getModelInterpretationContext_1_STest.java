package ch.qos.logback.core.sift;

import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link SiftProcessor#getModelInterpretationContext()}.
 */
public class SiftProcessor_getModelInterpretationContext_1_STest {

    @Test
    public void testGetModelInterpretationContext() {
        // Arrange: create a SiftProcessor and a mock ModelInterpretationContext
        SiftProcessor processor = new SiftProcessor();
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: inject the mock context via the inherited setter
        processor.setModelInterpretationContext(mockMic);
        ModelInterpretationContext result = processor.getModelInterpretationContext();

        // Assert: the returned context is the same instance that was set
        assertSame("The returned ModelInterpretationContext should be the one that was set",
                mockMic, result);
    }
}
