package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ImportAction_buildCurrentModel_2_STest {

    /**
     * Helper that extracts the {@code resource} field from an {@link ImportModel}
     * via reflection. This avoids a direct call to a getter that may not exist
     * in the version of Logback used for the test.
     */
    private static String getResourceViaReflection(ImportModel model) {
        try {
            Field field = ImportModel.class.getDeclaredField("resource");
            field.setAccessible(true);
            return (String) field.get(model);
        } catch (NoSuchFieldException e) {
            // If the field name changes, fail the test with a clear message.
            throw new AssertionError("ImportModel does not have a 'resource' field", e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access 'resource' field of ImportModel", e);
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // -----------------------------------------------------------------
        // First scenario: attribute "resource" is present
        // -----------------------------------------------------------------
        Attributes attrsWithResource = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithResource.getValue("resource")).thenReturn("myResource.xml");

        // Act
        Model model = action.buildCurrentModel(ctx, "import", attrsWithResource);

        // Assert
        assertTrue("Model should be an instance of ImportModel", model instanceof ImportModel);
        ImportModel importModel = (ImportModel) model;
        assertEquals("Resource should be set from attribute",
                "myResource.xml",
                getResourceViaReflection(importModel));

        // -----------------------------------------------------------------
        // Second scenario: attribute "resource" is missing (null)
        // -----------------------------------------------------------------
        Attributes attrsWithoutResource = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithoutResource.getValue("resource")).thenReturn(null);

        // Act
        Model modelMissing = action.buildCurrentModel(ctx, "import", attrsWithoutResource);

        // Assert
        assertTrue("Model should still be an ImportModel even when resource is missing",
                modelMissing instanceof ImportModel);
        ImportModel importModelMissing = (ImportModel) modelMissing;
        assertNull("Resource should be null when attribute is absent",
                getResourceViaReflection(importModelMissing));
    }
}
