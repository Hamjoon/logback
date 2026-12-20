package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class IfAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        IfAction ifAction = new IfAction();

        // Mock the interpretation context – it is not used by the method under test,
        // but we need a non‑null instance to satisfy the signature.
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);

        // Mock the Attributes object to return a known condition value.
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        final String expectedCondition = "someCondition";
        // The constant name used by IfAction for the attribute is "condition".
        Mockito.when(mockAttributes.getValue("condition")).thenReturn(expectedCondition);

        // Act
        Model model = ifAction.buildCurrentModel(mockContext, "if", mockAttributes);

        // Assert
        // The method must return an IfModel instance.
        assertThat(model, instanceOf(IfModel.class));

        // The condition stored in the model must match the attribute value.
        IfModel ifModel = (IfModel) model;
        assertEquals("Condition should be copied from the attribute", expectedCondition, ifModel.getCondition());

        // Verify that the attribute lookup was performed exactly once with the correct key.
        Mockito.verify(mockAttributes, Mockito.times(1)).getValue("condition");
        // No other interactions with the mock are expected.
        Mockito.verifyNoMoreInteractions(mockAttributes);
    }
}
