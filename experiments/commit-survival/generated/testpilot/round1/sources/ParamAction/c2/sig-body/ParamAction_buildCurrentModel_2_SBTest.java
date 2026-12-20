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
        // Arrange: mock the required collaborators
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        // The ParamAction expects attribute names defined by its constants.
        // Those constants are "name" and "value" in the actual implementation.
        Mockito.when(mockAttributes.getValue("name")).thenReturn("myParam");
        Mockito.when(mockAttributes.getValue("value")).thenReturn("myValue");

        // Act: invoke the protected method (accessible because the test class is in the same package)
        ParamAction action = new ParamAction();
        Model model = action.buildCurrentModel(mockContext, "ignoredElementName", mockAttributes);

        // Assert: the returned model must be a ParamModel with the expected properties
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of ParamModel", model instanceof ParamModel);

        ParamModel paramModel = (ParamModel) model;
        assertEquals("Param name should be set from the attribute", "myParam", paramModel.getName());
        assertEquals("Param value should be set from the attribute", "myValue", paramModel.getValue());
    }
}
