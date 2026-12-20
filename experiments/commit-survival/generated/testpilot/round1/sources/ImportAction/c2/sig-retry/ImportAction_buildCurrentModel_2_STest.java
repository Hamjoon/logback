package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ImportAction_buildCurrentModel_2_STest {

    /**
     * Retrieves the value of the {@code resource} field from an {@link ImportModel}
     * using reflection. This is necessary because some versions of Logback's
     * {@code ImportModel} do not expose a public {@code getResource()} accessor.
     */
    private static String getResourceViaReflection(ImportModel model) {
        try {
            Field field = ImportModel.class.getDeclaredField("resource");
            field.setAccessible(true);
            Object value = field.get(model);
            return (value instanceof String) ? (String) value : null;
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access 'resource' field on ImportModel: " + e.getMessage());
            return null; // unreachable – fail() throws AssertionError
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        ImportAction importAction = new ImportAction();

        // Mock the Attributes to return a specific value for "resource"
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue("resource")).thenReturn("classpath:my-config.xml");

        // A dummy interpretation context – the method does not use it, but we must supply one
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Act
        Model model = importAction.buildCurrentModel(ctx, "import", attrs);

        // Assert that the returned model is an ImportModel and that the resource attribute is set correctly
        assertThat(model, instanceOf(ImportModel.class));
        ImportModel importModel = (ImportModel) model;
        assertThat(getResourceViaReflection(importModel), is("classpath:my-config.xml"));

        // Also verify the behaviour when the "resource" attribute is absent
        Mockito.when(attrs.getValue("resource")).thenReturn(null);
        Model nullModel = importAction.buildCurrentModel(ctx, "import", attrs);
        assertThat(nullModel, instanceOf(ImportModel.class));
        ImportModel nullImportModel = (ImportModel) nullModel;
        assertThat(getResourceViaReflection(nullImportModel), nullValue());
    }
}
