package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Set;
import static org.junit.Assert.*;

import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#markStartOfNamedDependee(String)}.
 */
public class ModelInterpretationContext_markStartOfNamedDependee_26_STest {

    @Test
    public void testMarkStartOfNamedDependee() throws Exception {
        // Arrange: create a ModelInterpretationContext with a mocked Context and no parent.
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, null);

        // Act: mark the start of a named dependee.
        String dependeeName = "myDependee";
        mic.markStartOfNamedDependee(dependeeName);

        // Assert: the internal set that tracks started named dependees contains the name.
        Field namedDependeesField = ModelInterpretationContext.class.getDeclaredField("namedDependees");
        namedDependeesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> namedDependees = (Set<String>) namedDependeesField.get(mic);
        assertNotNull("The internal namedDependees set should not be null", namedDependees);
        assertTrue("The namedDependees set should contain the marked name",
                namedDependees.contains(dependeeName));
    }
}
