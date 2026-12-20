package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code toString()} implementation of {@link ModelHandlerBase}.
 * The method simply returns {@code this.getClass().getName()}, so the test
 * verifies that the returned value matches the runtime class name of the
 * instance.
 */
public class ModelHandlerBase_toString_4_SBTest {

    @Test
    public void testToString() {
        // Create a mock that calls real methods (including toString)
        ModelHandlerBase handler = Mockito.mock(ModelHandlerBase.class, Mockito.CALLS_REAL_METHODS);

        // The toString implementation should return the concrete runtime class name
        String actual = handler.toString();
        String expected = handler.getClass().getName();

        assertEquals("ModelHandlerBase.toString() should return the runtime class name",
                     expected, actual);
    }
}
