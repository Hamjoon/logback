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

        // Mock the interpretation context – it is not used by the method under test,
        // but we need a non‑null instance to satisfy the signature.
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);

        // Mock the SAX Attributes to return a specific class name when queried for the
        // "class" attribute (the constant used inside ImportAction).
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        String expectedClassName = "com.example.MyClass";
        Mockito.when(mockAttributes.getValue("class")).thenReturn(expectedClassName);

        // Act
        Model model = importAction.buildCurrentModel(mockContext, "import", mockAttributes);

        // Assert
        assertNotNull("The returned model should not be null", model);
        assertTrue("The returned model should be an ImportModel", model instanceof ImportModel);

        ImportModel importModel = (ImportModel) model;
        assertThat("ImportModel should contain the class name supplied via attributes",
                importModel.getClassName(), is(expectedClassName));
    }
}
