package ch.qos.logback.core.joran.spi;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#getSaxEventInterpreter()}.
 */
public class SaxEventInterpretationContext_getSaxEventInterpreter_1_STest {

    @Test
    public void testGetSaxEventInterpreter() {
        // Arrange: create a mock Context (the real Context is not needed for this test)
        Context mockContext = Mockito.mock(Context.class);

        // Act: instantiate the interpretation context with the mock
        SaxEventInterpretationContext interpretationContext = new SaxEventInterpretationContext(mockContext);

        // First invocation – should create and return a non‑null interpreter
        Object interpreterFirst = interpretationContext.getSaxEventInterpreter();
        assertNotNull("The first call to getSaxEventInterpreter() must not return null", interpreterFirst);

        // Second invocation – should return the same instance (no new objects created)
        Object interpreterSecond = interpretationContext.getSaxEventInterpreter();
        assertSame("Subsequent calls must return the same SaxEventInterpreter instance",
                interpreterFirst, interpreterSecond);

        // Additional sanity check: the returned object should be an instance of the expected inner class
        assertThat(interpreterFirst, instanceOf(SaxEventInterpretationContext.SaxEventInterpreter.class));
    }
}
