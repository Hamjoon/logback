package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class SequenceNumberGeneratorAction_buildCurrentModel_1_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);
        String expectedClassName = "com.example.MyGenerator";
        Mockito.when(attrs.getValue("class")).thenReturn(expectedClassName);

        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();

        // Act
        Model model = action.buildCurrentModel(ctx, "ignoredName", attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertThat("Model should be a SequenceNumberGeneratorModel",
                model, instanceOf(SequenceNumberGeneratorModel.class));

        SequenceNumberGeneratorModel sngModel = (SequenceNumberGeneratorModel) model;
        assertEquals("Class name should be set from the attribute",
                expectedClassName, sngModel.getClassName());
    }
}
