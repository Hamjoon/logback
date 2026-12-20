package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

public class SequenceNumberGeneratorAction_buildCurrentModel_1_STest {

    @Test
    public void testBuildCurrentModel() throws Exception {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);
        String expectedName = "mySequence";

        // Act
        Model model = action.buildCurrentModel(ctx, expectedName, attrs);

        // Assert
        assertNotNull("The returned model must not be null", model);
        assertThat("Model should be a SequenceNumberGeneratorModel",
                model, instanceOf(SequenceNumberGeneratorModel.class));

        SequenceNumberGeneratorModel seqModel = (SequenceNumberGeneratorModel) model;

        // The SequenceNumberGeneratorModel does not expose a public getName() method.
        // Use reflection to verify that the name was set correctly.
        Field nameField = seqModel.getClass().getDeclaredField("name");
        nameField.setAccessible(true);
        String actualName = (String) nameField.get(seqModel);
        assertEquals("The name set on the model must match the supplied name",
                expectedName, actualName);

        // Additional sanity check: ensure no unexpected interaction with the mock Attributes
        Mockito.verifyNoInteractions(attrs);
    }
}
