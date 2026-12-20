package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class StatusListenerAction_validPreconditions_1_STest {

    // expose the protected method for testing
    private static class TestableStatusListenerAction extends StatusListenerAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // --------------------------------------------------------------------
        // Arrange – a mock interpretation context that returns a StatusListenerModel
        // --------------------------------------------------------------------
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Model statusListenerModel = new StatusListenerModel();
        Mockito.when(mockContext.getModel()).thenReturn(statusListenerModel);

        // --------------------------------------------------------------------
        // Arrange – a mock Attributes that supplies a non‑empty "class" attribute
        // --------------------------------------------------------------------
        Attributes attrsWithClass = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithClass.getValue("class")).thenReturn("ch.qos.logback.core.status.OnConsoleStatusListener");

        // --------------------------------------------------------------------
        // Act – invoke the method with a valid name and attributes
        // --------------------------------------------------------------------
        TestableStatusListenerAction action = new TestableStatusListenerAction();
        boolean resultWithClass = action.callValidPreconditions(mockContext, "statusListener", attrsWithClass);

        // --------------------------------------------------------------------
        // Assert – the pre‑condition should be satisfied (true)
        // --------------------------------------------------------------------
        assertTrue("validPreconditions should return true when a non‑empty class attribute is supplied", resultWithClass);

        // --------------------------------------------------------------------
        // Arrange – a mock Attributes that does NOT supply a "class" attribute
        // --------------------------------------------------------------------
        Attributes attrsWithoutClass = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithoutClass.getValue("class")).thenReturn(null);

        // --------------------------------------------------------------------
        // Act – invoke the method with missing class attribute
        // --------------------------------------------------------------------
        boolean resultWithoutClass = action.callValidPreconditions(mockContext, "statusListener", attrsWithoutClass);

        // --------------------------------------------------------------------
        // Assert – the pre‑condition should fail (false)
        // --------------------------------------------------------------------
        assertFalse("validPreconditions should return false when the class attribute is missing", resultWithoutClass);
    }
}
