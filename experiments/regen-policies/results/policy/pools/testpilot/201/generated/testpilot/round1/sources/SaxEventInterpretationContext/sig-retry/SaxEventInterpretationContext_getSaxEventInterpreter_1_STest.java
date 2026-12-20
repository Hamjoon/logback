package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#getSaxEventInterpreter()}.
 */
public class SaxEventInterpretationContext_getSaxEventInterpreter_1_STest {

    @Test
    public void testGetSaxEventInterpreter() {
        // Arrange: create mocks for Context and SaxEventInterpreter, then the interpretation context under test
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext interpretationContext =
                new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Act: obtain the interpreter twice
        Object interpreterFirst = interpretationContext.getSaxEventInterpreter();
        Object interpreterSecond = interpretationContext.getSaxEventInterpreter();

        // Assert: the interpreter is not null
        assertNotNull("The SaxEventInterpreter should not be null", interpreterFirst);

        // Assert: subsequent calls return the same instance (lazy‑initialisation cache)
        assertSame("Subsequent calls should return the same SaxEventInterpreter instance",
                interpreterFirst, interpreterSecond);

        // Assert: the returned object is of the expected type
        assertThat("Returned object should be a SaxEventInterpreter",
                interpreterFirst, instanceOf(SaxEventInterpreter.class));
    }
}
