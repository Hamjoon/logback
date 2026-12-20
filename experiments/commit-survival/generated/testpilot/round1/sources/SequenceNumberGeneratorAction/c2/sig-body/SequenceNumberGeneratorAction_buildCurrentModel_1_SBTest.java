package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SequenceNumberGeneratorAction_buildCurrentModel_1_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();

        // Mock the interpretation context – it is not used in the method under test,
        // but we need a non‑null instance.
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Mock the Attributes to return a specific class name for the "class" attribute.
        Attributes attrs = Mockito.mock(Attributes.class);
        String expectedClassName = "com.example.MySequenceNumberGenerator";
        Mockito.when(attrs.getValue("class")).thenReturn(expectedClassName);

        // Act
        Model model = action.buildCurrentModel(ctx, "anyName", attrs);

        // Assert
        assertNotNull("The returned model should not be null", model);
        assertTrue("The model should be a SequenceNumberGeneratorModel",
                model instanceof SequenceNumberGeneratorModel);

        SequenceNumberGeneratorModel sngModel = (SequenceNumberGeneratorModel) model;
        assertThat("Class name should be set from the attribute",
                sngModel.getClassName(), is(equalTo(expectedClassName)));
    }
}
