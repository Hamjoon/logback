package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ContextPropertyAction;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link ContextPropertyAction#end(SaxEventInterpretationContext, String)}.
 */
public class ContextPropertyAction_end_2_STest {

    @Test
    public void testEnd() throws ActionException {
        // Arrange: create a real Context and SaxEventInterpretationContext so we can inspect properties.
        ContextBase context = new ContextBase();
        SaxEventInterpretationContext ec = new SaxEventInterpretationContext(context);
        ec.putProperty("existingKey", "existingValue");

        // Create the action under test.
        ContextPropertyAction action = new ContextPropertyAction();

        // Act: invoke the end method. According to Logback's implementation this is a no‑op.
        action.end(ec, "property");

        // Assert: the property map must remain unchanged.
        assertThat("Property should still be present after end()", ec.getProperty("existingKey"), is("existingValue"));
    }
}
