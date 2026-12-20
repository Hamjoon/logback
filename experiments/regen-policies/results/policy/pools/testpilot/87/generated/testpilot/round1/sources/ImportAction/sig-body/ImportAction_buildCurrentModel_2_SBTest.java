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
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // First scenario: attribute "class" is present
        Mockito.when(attrs.getValue("class")).thenReturn("com.example.MyClass");

        // Act
        Model model = action.buildCurrentModel(ctx, "import", attrs);

        // Assert
        assertTrue("Returned model should be an ImportModel", model instanceof ImportModel);
        ImportModel importModel = (ImportModel) model;
        assertEquals("Class name should be taken from the attribute",
                "com.example.MyClass", importModel.getClassName());

        // Second scenario: attribute "class" is missing (null)
        Mockito.when(attrs.getValue("class")).thenReturn(null);

        // Act
        Model modelMissing = action.buildCurrentModel(ctx, "import", attrs);

        // Assert
        assertTrue("Returned model should still be an ImportModel", modelMissing instanceof ImportModel);
        ImportModel importModelMissing = (ImportModel) modelMissing;
        assertNull("Class name should be null when attribute is absent", importModelMissing.getClassName());
    }
}
