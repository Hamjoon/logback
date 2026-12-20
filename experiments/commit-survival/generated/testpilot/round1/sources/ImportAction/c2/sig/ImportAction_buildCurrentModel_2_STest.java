package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ImportAction_buildCurrentModel_2_STest {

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
        assertThat(importModel.getResource(), is("classpath:my-config.xml"));

        // Also verify the behaviour when the "resource" attribute is absent
        Mockito.when(attrs.getValue("resource")).thenReturn(null);
        Model nullModel = importAction.buildCurrentModel(ctx, "import", attrs);
        assertThat(nullModel, instanceOf(ImportModel.class));
        ImportModel nullImportModel = (ImportModel) nullModel;
        assertThat(nullImportModel.getResource(), nullValue());
    }
}
