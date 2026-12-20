package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class ImportAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        ImportAction importAction = new ImportAction();

        // Mock the SaxEventInterpretationContext – it is not used inside the method
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);

        // Mock the Attributes to return a specific class name for the "class" attribute
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        String expectedClassName = "my.package.MyClass";
        Mockito.when(mockAttributes.getValue("class")).thenReturn(expectedClassName);

        // Act
        Model model = importAction.buildCurrentModel(mockContext, "import", mockAttributes);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of ImportModel", model instanceof ImportModel);

        ImportModel importModel = (ImportModel) model;
        assertEquals("Class name should be set from the attribute", expectedClassName, importModel.getClassName());
    }
}
