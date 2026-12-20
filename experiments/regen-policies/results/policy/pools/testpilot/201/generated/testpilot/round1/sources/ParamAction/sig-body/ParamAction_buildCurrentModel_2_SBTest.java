package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class ParamAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange – mock the Attributes to return expected name/value
        Attributes attributes = Mockito.mock(Attributes.class);
        Mockito.when(attributes.getValue(ParamAction.NAME_ATTRIBUTE)).thenReturn("testName");
        Mockito.when(attributes.getValue(ParamAction.VALUE_ATTRIBUTE)).thenReturn("testValue");

        // Mock the interpretation context (not used by the method but required by signature)
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // ParamAction is a concrete class in Logback; instantiate it directly.
        ParamAction action = new ParamAction();

        // Act – invoke the protected method (accessible because test is in the same package)
        Model model = action.buildCurrentModel(ctx, "param", attributes);

        // Assert – the returned model must be a ParamModel with the correct fields set
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of ParamModel", model instanceof ParamModel);

        ParamModel paramModel = (ParamModel) model;
        assertEquals("Name should be taken from attribute", "testName", paramModel.getName());
        assertEquals("Value should be taken from attribute", "testValue", paramModel.getValue());
    }
}
