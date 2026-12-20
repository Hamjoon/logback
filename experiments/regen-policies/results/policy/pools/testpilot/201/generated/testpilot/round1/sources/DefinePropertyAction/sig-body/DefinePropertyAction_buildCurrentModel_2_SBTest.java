package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefinePropertyAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        // The attribute names used by DefinePropertyAction (they are "class", "name", "scope")
        Mockito.when(mockAttributes.getValue("class")).thenReturn("com.example.MyClass");
        Mockito.when(mockAttributes.getValue("name")).thenReturn("myProperty");
        Mockito.when(mockAttributes.getValue("scope")).thenReturn("local");

        DefinePropertyAction action = new DefinePropertyAction();

        // Act
        Model model = action.buildCurrentModel(mockContext, "define", mockAttributes);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of DefineModel", model instanceof DefineModel);

        DefineModel defineModel = (DefineModel) model;
        assertThat(defineModel.getClassName(), is("com.example.MyClass"));
        assertThat(defineModel.getName(), is("myProperty"));
        assertThat(defineModel.getScopeStr(), is("local"));
    }
}
