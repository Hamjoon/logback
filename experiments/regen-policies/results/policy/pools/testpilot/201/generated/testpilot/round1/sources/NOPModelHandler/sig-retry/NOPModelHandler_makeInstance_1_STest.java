package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * Tests for {@link NOPModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class NOPModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the parameters
        Context mockContext1 = Mockito.mock(Context.class);
        ModelInterpretationContext mockIc1 = Mockito.mock(ModelInterpretationContext.class);

        Context mockContext2 = Mockito.mock(Context.class);
        ModelInterpretationContext mockIc2 = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method twice with different arguments
        NOPModelHandler handler1 = NOPModelHandler.makeInstance(mockContext1, mockIc1);
        NOPModelHandler handler2 = NOPModelHandler.makeInstance(mockContext2, mockIc2);

        // Assert: the returned handler is not null and of the correct type
        assertNotNull("makeInstance should not return null", handler1);
        assertThat(handler1, instanceOf(NOPModelHandler.class));

        // Assert: the method returns a singleton – both calls yield the same instance
        assertSame("makeInstance should return the same singleton instance", handler1, handler2);

        // Verify: the NOP handler does not interact with the supplied Context or ModelInterpretationContext
        verifyNoInteractions(mockContext1, mockIc1, mockContext2, mockIc2);
    }
}
