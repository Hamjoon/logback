package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getObject(int)}.
 */
public class ModelInterpretationContext_getObject_14_SBTest {

    @Test
    public void testGetObject() {
        // Arrange: create a context and a model (both can be simple mocks)
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);

        // The constructor of ModelInterpretationContext expects a Context and a Model.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);

        // Push a couple of objects onto the internal stack.
        String first = "firstObject";
        Integer second = 42;
        mic.pushObject(first);
        mic.pushObject(second);

        // Act & Assert: verify that getObject returns the correct elements by index.
        assertThat("Object at index 0 should be the first pushed object", mic.getObject(0), is((Object) first));
        assertThat("Object at index 1 should be the second pushed object", mic.getObject(1), is((Object) second));

        // Verify that an out‑of‑range index results in the expected exception.
        try {
            mic.getObject(2);
            fail("Expected IndexOutOfBoundsException for index 2");
        } catch (IndexOutOfBoundsException e) {
            // expected path
        }

        try {
            mic.getObject(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            // expected path
        }
    }
}
