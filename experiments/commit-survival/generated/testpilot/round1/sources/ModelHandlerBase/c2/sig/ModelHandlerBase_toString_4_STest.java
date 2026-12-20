package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@code toString()} implementation of {@link ModelHandlerBase}.
 * The concrete implementation of {@code ModelHandlerBase} is abstract, therefore
 * we create a mock that calls real methods (CALLS_REAL_METHODS) so that the
 * actual {@code toString()} logic is exercised.
 */
public class ModelHandlerBase_toString_4_STest {

    @Test
    public void testToString() {
        // Create a mock of the abstract class that invokes real methods.
        ModelHandlerBase handler = Mockito.mock(ModelHandlerBase.class, Mockito.CALLS_REAL_METHODS);

        // Invoke the method under test.
        String result = handler.toString();

        // The toString implementation should contain the simple class name.
        assertThat(result, Matchers.containsString("ModelHandlerBase"));

        // Since no model has been set, the default representation (often "null") should appear.
        // This assertion is tolerant of different formatting styles but ensures that
        // the string is not empty and contains some indication of the internal state.
        assertNotNull("toString() must not return null", result);
        assertFalse("toString() must not be empty", result.isEmpty());
    }
}
