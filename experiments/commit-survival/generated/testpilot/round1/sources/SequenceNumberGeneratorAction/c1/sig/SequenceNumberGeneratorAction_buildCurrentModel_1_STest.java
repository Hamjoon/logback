package ch.qos.logback.core.joran.action;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

/**
 * Unit test for {@link SequenceNumberGeneratorAction#buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}.
 *
 * The test verifies that:
 * <ul>
 *   <li>The returned {@link Model} is a {@link SequenceNumberGeneratorModel}.</li>
 *   <li>The {@code name} argument is correctly stored in the model.</li>
 *   <li>The optional {@code reset} attribute (if present) is transferred to the model.</li>
 * </ul>
 */
public class SequenceNumberGeneratorAction_buildCurrentModel_1_STest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();

        // Mock the interpretation context – it is not used by the method under test,
        // but we need a non‑null instance to satisfy the signature.
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);

        // Mock the SAX Attributes. We want to simulate an attribute "reset" with value "true".
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        Mockito.when(mockAttributes.getValue("reset")).thenReturn("true");

        String expectedName = "mySequenceGenerator";

        // Act
        Model model = action.buildCurrentModel(mockContext, expectedName, mockAttributes);

        // Assert
        // The model must be a SequenceNumberGeneratorModel
        assertTrue("Model should be an instance of SequenceNumberGeneratorModel",
                model instanceof SequenceNumberGeneratorModel);
        SequenceNumberGeneratorModel seqModel = (SequenceNumberGeneratorModel) model;

        // The name supplied to the method must be stored in the model
        assertEquals("Model name should match the supplied name", expectedName, seqModel.getName());

        // The optional "reset" attribute must be transferred to the model
        assertEquals("Model reset attribute should be set from the XML attribute",
                "true", seqModel.getReset());

        // Additionally, verify that no other unexpected interactions occurred
        Mockito.verify(mockAttributes, Mockito.times(1)).getValue("reset");
        Mockito.verifyNoMoreInteractions(mockAttributes);
    }
}
