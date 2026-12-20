package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ImportAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() throws Exception {
        // Arrange: mock the Attributes to return a known resource value
        Attributes attrs = Mockito.mock(Attributes.class);
        String expectedResource = "classpath:my-config.xml";
        Mockito.when(attrs.getValue("resource")).thenReturn(expectedResource);

        // Mock the interpretation context – the method does not use it, but a non‑null value is safer
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Act: invoke the protected method via a concrete instance
        ImportAction action = new ImportAction();
        Model model = action.buildCurrentModel(ctx, "import", attrs);

        // Assert: the returned model must be an ImportModel with the expected resource set
        assertThat("Model should be an instance of ImportModel", model, instanceOf(ImportModel.class));
        ImportModel importModel = (ImportModel) model;

        // The ImportModel class in the current Logback version does not expose a public getter
        // for the resource attribute. Use reflection to read the private field.
        Field resourceField = ImportModel.class.getDeclaredField("resource");
        resourceField.setAccessible(true);
        String actualResource = (String) resourceField.get(importModel);

        assertThat("Resource attribute should be propagated to the model",
                actualResource, equalTo(expectedResource));
    }
}
