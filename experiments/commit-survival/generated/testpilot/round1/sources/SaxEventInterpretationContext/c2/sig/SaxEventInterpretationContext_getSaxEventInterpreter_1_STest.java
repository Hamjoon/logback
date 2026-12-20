package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link SaxEventInterpretationContext#getSaxEventInterpreter()}.
 */
public class SaxEventInterpretationContext_getSaxEventInterpreter_1_STest {

    @Test
    public void testGetSaxEventInterpreter() {
        // Arrange: create mocks for the required constructor arguments
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);

        // Act: instantiate the interpretation context and retrieve the interpreter
        SaxEventInterpretationContext interpretationContext =
                new SaxEventInterpretationContext(mockContext, mockModel);

        SaxEventInterpreter firstInterpreter = interpretationContext.getSaxEventInterpreter();

        // Assert: the interpreter is non‑null and of the expected type
        assertNotNull("The SaxEventInterpreter should not be null", firstInterpreter);
        assertThat(firstInterpreter, Matchers.instanceOf(SaxEventInterpreter.class));

        // Act again: retrieve the interpreter a second time
        SaxEventInterpreter secondInterpreter = interpretationContext.getSaxEventInterpreter();

        // Assert: the same instance is returned (cached)
        assertSame("Subsequent calls should return the same SaxEventInterpreter instance",
                firstInterpreter, secondInterpreter);
    }
}
