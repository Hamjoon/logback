package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class IfAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        IfAction ifAction = new IfAction();

        // Mock the interpretation context (not used in the method body)
        SaxEventInterpretationContext mockContext = mock(SaxEventInterpretationContext.class);

        // Mock the Attributes to return a specific condition value
        Attributes mockAttributes = mock(Attributes.class);
        String expectedCondition = "someCondition";
        // The attribute name used by IfAction is "condition"
        when(mockAttributes.getValue("condition")).thenReturn(expectedCondition);

        // Act
        Model model = ifAction.buildCurrentModel(mockContext, "if", mockAttributes);

        // Assert
        assertTrue("Returned model should be an instance of IfModel", model instanceof IfModel);
        IfModel ifModel = (IfModel) model;
        assertEquals("Condition should be set from the attribute value", expectedCondition, ifModel.getCondition());
    }
}
