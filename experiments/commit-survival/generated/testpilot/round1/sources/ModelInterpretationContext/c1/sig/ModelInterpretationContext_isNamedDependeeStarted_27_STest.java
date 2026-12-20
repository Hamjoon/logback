package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#isNamedDependeeStarted(String)}.
 */
public class ModelInterpretationContext_isNamedDependeeStarted_27_STest {

    @Test
    public void testIsNamedDependeeStarted() {
        // Arrange: create a ModelInterpretationContext with mocked dependencies
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);

        // Initially the named dependee has not been started
        assertFalse("Dependee should not be reported as started before any start call",
                mic.isNamedDependeeStarted("myDependee"));

        // Act: start a named dependee
        mic.startNamedDependee("myDependee");

        // Assert: now the method should report it as started
        assertTrue("Dependee should be reported as started after startNamedDependee",
                mic.isNamedDependeeStarted("myDependee"));

        // A different name that was never started must still return false
        assertFalse("Unrelated name must still be reported as not started",
                mic.isNamedDependeeStarted("otherDependee"));
    }
}
