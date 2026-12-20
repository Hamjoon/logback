package ch.qos.logback.core.joran.action;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class AppenderAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() {
        // --------------------------------------------------------------------
        // Arrange – create a mock interpretation context and attribute sets
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);

        // All required attributes present – should be valid
        Attributes attrsAll = Mockito.mock(Attributes.class);
        Mockito.when(attrsAll.getValue("class")).thenReturn("ch.qos.logback.core.ConsoleAppender");
        Mockito.when(attrsAll.getValue("name")).thenReturn("TEST");

        // Missing the 'class' attribute – should be invalid
        Attributes attrsMissingClass = Mockito.mock(Attributes.class);
        Mockito.when(attrsMissingClass.getValue("class")).thenReturn(null);
        Mockito.when(attrsMissingClass.getValue("name")).thenReturn("TEST");

        // Missing the 'name' attribute – should be invalid
        Attributes attrsMissingName = Mockito.mock(Attributes.class);
        Mockito.when(attrsMissingName.getValue("class")).thenReturn("ch.qos.logback.core.ConsoleAppender");
        Mockito.when(attrsMissingName.getValue("name")).thenReturn(null);

        // --------------------------------------------------------------------
        // Act – create a concrete AppenderAction (the class is abstract)
        // --------------------------------------------------------------------
        AppenderAction action = new AppenderAction() {
            @Override
            protected void addModelToContext(SaxEventInterpretationContext ic, Model model) {
                // No‑op – not needed for this test
            }
        };

        // --------------------------------------------------------------------
        // Assert – verify the outcomes for each attribute combination
        // --------------------------------------------------------------------
        // 1. Both attributes present → true
        assertTrue("validPreconditions should return true when both 'class' and 'name' are supplied",
                action.validPreconditions(ic, "appender", attrsAll));

        // 2. Missing 'class' attribute → false
        assertFalse("validPreconditions should return false when the 'class' attribute is missing",
                action.validPreconditions(ic, "appender", attrsMissingClass));

        // 3. Missing 'name' attribute → false
        assertFalse("validPreconditions should return false when the 'name' attribute is missing",
                action.validPreconditions(ic, "appender", attrsMissingName));
    }
}
