package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class ImportAction_buildCurrentModel_2_STest {

    /**
     * Verifies that {@link ImportAction#buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}
     * creates an {@link ImportModel} and correctly copies the {@code resource} attribute (or leaves it
     * {@code null} when the attribute is absent).
     */
    @Test
    public void testBuildCurrentModel() {
        // Mock the interpretation context – it is not used by the method under test.
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Mock an Attributes instance that returns a non‑null value for "resource".
        Attributes attrsWithResource = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithResource.getValue("resource")).thenReturn("myFile.xml");

        // Mock an Attributes instance that returns {@code null} for "resource".
        Attributes attrsWithoutResource = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithoutResource.getValue("resource")).thenReturn(null);

        // Create a concrete subclass that exposes the protected method for testing.
        ImportAction action = new ImportAction() {
            public Model exposeBuildCurrentModel(SaxEventInterpretationContext ic,
                                                 String localName,
                                                 Attributes at) {
                return super.buildCurrentModel(ic, localName, at);
            }
        };

        // ---- Scenario 1: attribute "resource" is present ----
        Model modelWith = action.exposeBuildCurrentModel(ctx, "import", attrsWithResource);
        assertTrue("Returned model should be an ImportModel", modelWith instanceof ImportModel);
        ImportModel importModelWith = (ImportModel) modelWith;
        assertEquals("The resource attribute should be copied to the model",
                "myFile.xml", importModelWith.getResource());

        // ---- Scenario 2: attribute "resource" is absent ----
        Model modelWithout = action.exposeBuildCurrentModel(ctx, "import", attrsWithoutResource);
        assertTrue("Returned model should be an ImportModel", modelWithout instanceof ImportModel);
        ImportModel importModelWithout = (ImportModel) modelWithout;
        assertNull("When the resource attribute is missing, the model's resource should be null",
                importModelWithout.getResource());
    }
}
