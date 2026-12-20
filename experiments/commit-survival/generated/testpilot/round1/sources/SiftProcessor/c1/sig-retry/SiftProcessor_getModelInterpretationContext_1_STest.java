package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SiftProcessor#getModelInterpretationContext()}.
 */
public class SiftProcessor_getModelInterpretationContext_1_STest {

    @Test
    public void testGetModelInterpretationContext() {
        // Arrange: create a SiftProcessor with mocked Context and ModelInterpretationContext.
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        SiftProcessor<Object> processor = new SiftProcessor<>(mockContext, mockMic);

        // Act: retrieve the ModelInterpretationContext.
        ModelInterpretationContext mic = processor.getModelInterpretationContext();

        // Assert: the returned object should be the same instance that was supplied.
        assertNotNull("ModelInterpretationContext should not be null", mic);
        assertSame("Returned ModelInterpretationContext should be the one supplied to the constructor",
                mockMic, mic);
        assertThat("Returned object should be a ModelInterpretationContext",
                mic, Matchers.instanceOf(ModelInterpretationContext.class));
    }
}
