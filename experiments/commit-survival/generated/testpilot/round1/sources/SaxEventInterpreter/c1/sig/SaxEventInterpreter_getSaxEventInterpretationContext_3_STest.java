package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.JoranInterpreter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpreter#getSaxEventInterpretationContext()}.
 */
public class SaxEventInterpreter_getSaxEventInterpretationContext_3_STest {

    @Test
    public void testGetSaxEventInterpretationContext() {
        // Arrange: create a mock JoranInterpreter – the only collaborator required by the constructor.
        JoranInterpreter mockJoran = Mockito.mock(JoranInterpreter.class);

        // Act: instantiate the interpreter and obtain the interpretation context.
        SaxEventInterpreter interpreter = new SaxEventInterpreter(mockJoran);
        SaxEventInterpretationContext ctx1 = interpreter.getSaxEventInterpretationContext();
        SaxEventInterpretationContext ctx2 = interpreter.getSaxEventInterpretationContext();

        // Assert: the context is non‑null and the same instance is returned on repeated calls.
        assertThat("Interpretation context should not be null", ctx1, notNullValue());
        assertSame("Repeated calls should return the same instance", ctx1, ctx2);
    }
}
