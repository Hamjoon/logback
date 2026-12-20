package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventInterpreter_getSaxEventInterpretationContext_3_SBTest {

    @Test
    public void testGetSaxEventInterpretationContext() {
        // Arrange: create a real Context implementation
        Context context = new ContextBase();

        // Act: instantiate the interpreter and retrieve the interpretation context
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context);
        SaxEventInterpretationContext ic1 = interpreter.getSaxEventInterpretationContext();
        SaxEventInterpretationContext ic2 = interpreter.getSaxEventInterpretationContext();

        // Assert: the returned object is not null
        assertNotNull("Interpretation context should not be null", ic1);
        // Assert: the same instance is returned on subsequent calls
        assertSame("Subsequent calls should return the same instance", ic1, ic2);
        // Assert: the interpretation context holds the same Context that was supplied
        assertSame("Interpretation context should reference the original Context", context, ic1.getContext());
    }
}
