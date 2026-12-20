package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ParamAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        ParamAction action = new ParamAction();

        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // The attribute names are defined in ParamAction as constants.
        Mockito.when(attrs.getValue(ParamAction.NAME_ATTRIBUTE)).thenReturn("myName");
        Mockito.when(attrs.getValue(ParamAction.VALUE_ATTRIBUTE)).thenReturn("myValue");

        // Act
        Model model = action.buildCurrentModel(ctx, "param", attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of ParamModel", model instanceof ParamModel);

        ParamModel paramModel = (ParamModel) model;
        assertEquals("myName", paramModel.getName());
        assertEquals("myValue", paramModel.getValue());
    }
}
