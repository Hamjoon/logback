package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;

/**
 * Tests for {@link SaxEventInterpretationContext#getSaxEventInterpreter()}.
 *
 * The original test failed because {@link SaxEventInterpretationContext} requires a
 * {@code SaxEventInterpreter} instance in its constructor and the inner class is not
 * publicly visible.  This version creates a mock of the (non‑public) inner class via
 * reflection, passes it to the constructor, and verifies that {@code getSaxEventInterpreter()}
 * returns the same instance on subsequent calls.
 */
public class SaxEventInterpretationContext_getSaxEventInterpreter_1_STest {

    @Test
    public void testGetSaxEventInterpreter() throws Exception {
        // Arrange: create a mock Context (the real Context is not needed for this test)
        Context mockContext = Mockito.mock(Context.class);

        // The inner interpreter class is package‑private, so obtain it via reflection
        Class<?> interpreterClass = Class.forName(
                "ch.qos.logback.core.joran.spi.SaxEventInterpretationContext$SaxEventInterpreter");

        // Create a mock of the interpreter (type is unknown at compile time, so use Object)
        Object mockInterpreter = Mockito.mock(interpreterClass);

        // Obtain the constructor that takes (Context, SaxEventInterpreter)
        Constructor<SaxEventInterpretationContext> ctor =
                SaxEventInterpretationContext.class.getConstructor(Context.class, interpreterClass);

        // Instantiate the interpretation context with the mocked dependencies
        SaxEventInterpretationContext interpretationContext = ctor.newInstance(mockContext, mockInterpreter);

        // First invocation – should return the interpreter we supplied (non‑null)
        Object interpreterFirst = interpretationContext.getSaxEventInterpreter();
        assertNotNull("The first call to getSaxEventInterpreter() must not return null", interpreterFirst);

        // Second invocation – should return the same instance (no new objects created)
        Object interpreterSecond = interpretationContext.getSaxEventInterpreter();
        assertSame("Subsequent calls must return the same SaxEventInterpreter instance",
                interpreterFirst, interpreterSecond);

        // Additional sanity check: the returned object's class name should contain the expected name
        assertThat(interpreterFirst.getClass().getSimpleName(),
                containsString("SaxEventInterpreter"));
    }
}
