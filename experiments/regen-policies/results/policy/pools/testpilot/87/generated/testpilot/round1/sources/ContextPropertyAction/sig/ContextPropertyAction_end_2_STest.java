package ch.qos.logback.core.joran.action;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ContextPropertyAction;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextPropertyAction#end(SaxEventInterpretationContext, String)}.
 */
public class ContextPropertyAction_end_2_STest {

    @Test
    public void testEnd() throws ActionException {
        // Arrange: create a real Context and InterpretationContext so we can inspect properties.
        ContextBase context = new ContextBase();
        InterpretationContext ic = new InterpretationContext(context);
        ic.putProperty("existingKey", "existingValue");

        // Mock the SaxEventInterpretationContext to return our InterpretationContext.
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ec.getInterpretationContext()).thenReturn(ic);

        // Create the action under test.
        ContextPropertyAction action = new ContextPropertyAction();

        // Act: invoke the end method. According to Logback's implementation this is a no‑op.
        action.end(ec, "property");

        // Assert: the property map must remain unchanged.
        assertThat("Property should still be present after end()", ic.getProperty("existingKey"), is("existingValue"));

        // Verify that the action only queried the interpretation context and performed no other interactions.
        Mockito.verify(ec, Mockito.times(1)).getInterpretationContext();
        Mockito.verifyNoMoreInteractions(ec);
    }
}
