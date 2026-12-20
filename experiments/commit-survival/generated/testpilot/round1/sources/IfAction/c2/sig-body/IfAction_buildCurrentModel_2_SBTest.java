package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class IfAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);
        String expectedCondition = "someCondition";
        // The attribute name used by IfAction is "condition"
        Mockito.when(attrs.getValue("condition")).thenReturn(expectedCondition);

        IfAction ifAction = new IfAction();

        // Act
        Model model = ifAction.buildCurrentModel(ctx, "if", attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of IfModel", model instanceof IfModel);
        IfModel ifModel = (IfModel) model;
        assertEquals("Condition should be set from the attribute", expectedCondition, ifModel.getCondition());
    }
}
