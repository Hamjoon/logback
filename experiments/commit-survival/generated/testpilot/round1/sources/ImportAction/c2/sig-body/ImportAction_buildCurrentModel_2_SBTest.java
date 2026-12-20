package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ImportAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        ImportAction importAction = new ImportAction();

        // Mock the interpretation context – its behavior is not used in the method under test
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Mock the SAX Attributes to return a specific class name for the "class" attribute
        Attributes attrs = Mockito.mock(Attributes.class);
        String expectedClassName = "ch.qos.logback.core.Appender";
        Mockito.when(attrs.getValue(ImportAction.CLASS_ATTRIBUTE)).thenReturn(expectedClassName);

        // Act
        Model model = importAction.buildCurrentModel(ctx, "import", attrs);

        // Assert
        assertNotNull("The returned model should not be null", model);
        assertTrue("The model should be an instance of ImportModel", model instanceof ImportModel);

        ImportModel importModel = (ImportModel) model;
        assertThat("ImportModel should contain the class name supplied via attributes",
                importModel.getClassName(), is(expectedClassName));
    }
}
