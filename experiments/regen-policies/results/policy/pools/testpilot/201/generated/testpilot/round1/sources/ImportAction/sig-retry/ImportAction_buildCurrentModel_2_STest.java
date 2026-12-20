package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ImportAction_buildCurrentModel_2_STest {

    /**
     * Concrete subclass that makes the protected {@code buildCurrentModel}
     * method visible for the test.
     */
    private static class TestImportAction extends ImportAction {
        public Model exposeBuildCurrentModel(SaxEventInterpretationContext ic,
                                             String localName,
                                             Attributes at) {
            return super.buildCurrentModel(ic, localName, at);
        }
    }

    /**
     * Helper that obtains the {@code resource} value from an {@link ImportModel}
     * using reflection. This works even if the generated stub of {@link ImportModel}
     * does not contain a public {@code getResource()} method.
     */
    private static Object getResourceViaReflection(ImportModel model) throws Exception {
        try {
            // Preferred: public getter
            Method getter = ImportModel.class.getMethod("getResource");
            return getter.invoke(model);
        } catch (NoSuchMethodException e) {
            // Fallback: direct field access
            Field field = ImportModel.class.getDeclaredField("resource");
            field.setAccessible(true);
            return field.get(model);
        }
    }

    /**
     * Verifies that {@link ImportAction#buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}
     * creates an {@link ImportModel} and correctly copies the {@code resource}
     * attribute (or leaves it {@code null} when the attribute is absent).
     */
    @Test
    public void testBuildCurrentModel() throws Exception {
        // Mock the interpretation context – it is not used by the method under test.
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Mock an Attributes instance that returns a non‑null value for "resource".
        Attributes attrsWithResource = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithResource.getValue("resource")).thenReturn("myFile.xml");

        // Mock an Attributes instance that returns {@code null} for "resource".
        Attributes attrsWithoutResource = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithoutResource.getValue("resource")).thenReturn(null);

        // Use the concrete test subclass.
        TestImportAction action = new TestImportAction();

        // ---- Scenario 1: attribute "resource" is present ----
        Model modelWith = action.exposeBuildCurrentModel(ctx, "import", attrsWithResource);
        assertTrue("Returned model should be an ImportModel", modelWith instanceof ImportModel);
        ImportModel importModelWith = (ImportModel) modelWith;
        assertEquals("The resource attribute should be copied to the model",
                "myFile.xml", getResourceViaReflection(importModelWith));

        // ---- Scenario 2: attribute "resource" is absent ----
        Model modelWithout = action.exposeBuildCurrentModel(ctx, "import", attrsWithoutResource);
        assertTrue("Returned model should be an ImportModel", modelWithout instanceof ImportModel);
        ImportModel importModelWithout = (ImportModel) modelWithout;
        assertNull("When the resource attribute is missing, the model's resource should be null",
                getResourceViaReflection(importModelWithout));
    }
}
