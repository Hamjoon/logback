package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class ImportAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // First scenario: attribute "resource" is present
        Attributes attrsWithResource = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithResource.getValue("resource")).thenReturn("myResource.xml");

        // Act
        Model model = action.buildCurrentModel(ctx, "import", attrsWithResource);

        // Assert
        assertTrue("Model should be an instance of ImportModel", model instanceof ImportModel);
        ImportModel importModel = (ImportModel) model;
        assertEquals("Resource should be set from attribute", "myResource.xml", importModel.getResource());

        // Second scenario: attribute "resource" is missing (null)
        Attributes attrsWithoutResource = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithoutResource.getValue("resource")).thenReturn(null);

        // Act
        Model modelMissing = action.buildCurrentModel(ctx, "import", attrsWithoutResource);

        // Assert
        assertTrue("Model should still be an ImportModel even when resource is missing",
                modelMissing instanceof ImportModel);
        ImportModel importModelMissing = (ImportModel) modelMissing;
        assertNull("Resource should be null when attribute is absent", importModelMissing.getResource());
    }
}
