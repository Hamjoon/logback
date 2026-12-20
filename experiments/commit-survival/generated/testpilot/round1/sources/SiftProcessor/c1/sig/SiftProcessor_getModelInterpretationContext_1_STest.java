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
        // Arrange: create a SiftProcessor and give it a (mocked) Context.
        SiftProcessor processor = new SiftProcessor();
        Context mockContext = Mockito.mock(Context.class);
        processor.setContext(mockContext);

        // Act: retrieve the ModelInterpretationContext.
        ModelInterpretationContext mic = processor.getModelInterpretationContext();

        // Assert: the returned object should be non‑null and of the correct type.
        assertNotNull("ModelInterpretationContext should not be null", mic);
        assertThat("Returned object should be a ModelInterpretationContext",
                mic, Matchers.instanceOf(ModelInterpretationContext.class));
    }
}
