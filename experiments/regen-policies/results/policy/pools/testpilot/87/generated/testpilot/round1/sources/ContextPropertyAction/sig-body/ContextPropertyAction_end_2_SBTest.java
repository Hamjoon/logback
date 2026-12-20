package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@link ContextPropertyAction#end(SaxEventInterpretationContext, String)} method.
 */
public class ContextPropertyAction_end_2_SBTest {

    @Test
    public void testEnd() throws ActionException {
        // ------------------------------------------------------------
        // 1. Set up a real Logback context and the interpretation context
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();
        InterpretationContext ic = new InterpretationContext(context);
        SaxEventInterpretationContext ec = new SaxEventInterpretationContext(ic);

        // ------------------------------------------------------------
        // 2. Mock the XML attributes: only the mandatory "name" attribute,
        //    no "value" attribute – the value will be supplied via the body.
        // ------------------------------------------------------------
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue("name")).thenReturn("myProp");
        Mockito.when(attrs.getValue("value")).thenReturn(null); // no value attribute

        // ------------------------------------------------------------
        // 3. Execute the begin() part of the action. This registers the
        //    property name and prepares the action to read the body text.
        // ------------------------------------------------------------
        ContextPropertyAction action = new ContextPropertyAction();
        action.begin(ec, "property", attrs);

        // ------------------------------------------------------------
        // 4. Simulate the body text that Joran would have collected.
        //    The Joran engine stores the body as a StringBuilder on the
        //    object stack; we mimic that by pushing a StringBuilder.
        // ------------------------------------------------------------
        ic.pushObject(new StringBuilder("myValue"));

        // ------------------------------------------------------------
        // 5. Call end() – this should pop the body text and store it as a
        //    context property with the name supplied in step 2.
        // ------------------------------------------------------------
        action.end(ec, "property");

        // ------------------------------------------------------------
        // 6. Verify that the property has been set correctly.
        // ------------------------------------------------------------
        assertEquals("myValue", context.getProperty("myProp"));
    }
}
