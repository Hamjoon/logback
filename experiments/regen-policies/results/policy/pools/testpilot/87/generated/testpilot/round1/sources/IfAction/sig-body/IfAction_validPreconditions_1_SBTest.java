package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class IfAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() {
        // Arrange
        IfAction ifAction = new IfAction();

        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Attributes that contain a valid "condition" attribute
        Attributes attrsWithCondition = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithCondition.getValue("condition")).thenReturn("someCondition");

        // Attributes that do NOT contain the "condition" attribute
        Attributes attrsWithoutCondition = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithoutCondition.getValue("condition")).thenReturn(null);

        // Act & Assert
        // When the condition attribute is present, validPreconditions should return true
        assertTrue("validPreconditions should be true when condition attribute is present",
                ifAction.validPreconditions(ctx, "if", attrsWithCondition));

        // When the condition attribute is missing, validPreconditions should return false
        assertFalse("validPreconditions should be false when condition attribute is missing",
                ifAction.validPreconditions(ctx, "if", attrsWithoutCondition));
    }
}
