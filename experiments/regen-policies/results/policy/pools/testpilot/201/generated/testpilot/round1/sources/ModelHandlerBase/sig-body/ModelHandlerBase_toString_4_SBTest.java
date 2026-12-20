package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.ModelHandlerBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code toString()} implementation of {@link ModelHandlerBase}.
 * The method should return the fully‑qualified runtime class name.
 */
public class ModelHandlerBase_toString_4_SBTest {

    @Test
    public void testToString() {
        // Create a mock that delegates to real methods. This allows us to
        // instantiate the abstract class without providing concrete implementations
        // for any abstract members.
        ModelHandlerBase handler = Mockito.mock(ModelHandlerBase.class, Mockito.CALLS_REAL_METHODS);

        // The toString implementation returns the runtime class name.
        String actual = handler.toString();
        String expected = handler.getClass().getName();

        assertEquals("ModelHandlerBase.toString() should return the runtime class name",
                     expected, actual);
    }
}
