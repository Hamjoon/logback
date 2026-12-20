package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#pushObject(Object)}.
 *
 * The test verifies that an object pushed onto the {@code ModelInterpretationContext}
 * can be retrieved again via {@code popObject()} (the public API that mirrors the
 * internal stack behaviour).  The test uses a mocked {@link Context} because the
 * real {@code Context} implementation is not required for exercising the stack logic.
 */
public class ModelInterpretationContext_pushObject_12_SBTest {

    @Test
    public void testPushObject() {
        // Arrange: create a ModelInterpretationContext with a dummy Context.
        Context dummyContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(dummyContext);

        // Act: push a test object onto the internal stack.
        String testObject = "test-value";
        mic.pushObject(testObject);

        // Assert: the same object should be returned by popObject().
        Object popped = mic.popObject();
        assertEquals("The object popped from the stack should be the one that was pushed",
                     testObject, popped);
    }
}
