package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class SequenceNumberGeneratorActionTest {

    /**
     * Verify that {@link SequenceNumberGeneratorAction#buildCurrentModel}
     * creates a {@link SequenceNumberGeneratorModel} and correctly copies the
     * {@code class} attribute from the supplied {@link org.xml.sax.Attributes}.
     */
    @Test
    public void testBuildCurrentModelSetsClassName() throws Exception {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();

        AttributesImpl attrs = new AttributesImpl();
        // The constant CLASS_ATTRIBUTE is defined in Action (the superclass of SequenceNumberGeneratorAction)
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyGenerator");

        // We can safely pass a mock for the interpretation context because the method
        // does not interact with it.
        SaxEventInterpretationContext mockContext = org.mockito.Mockito.mock(SaxEventInterpretationContext.class);

        // Act
        SequenceNumberGeneratorModel model = (SequenceNumberGeneratorModel)
                action.buildCurrentModel(mockContext, "sequenceNumberGenerator", attrs);

        // Assert
        assertNotNull("The returned model must not be null", model);
        // The model should be an instance of SequenceNumberGeneratorModel
        assertTrue("Model should be a SequenceNumberGeneratorModel", model instanceof SequenceNumberGeneratorModel);
        // The class name set on the model must match the attribute value
        assertEquals("com.example.MyGenerator", model.getClassName());
    }

    /**
     * Verify the behaviour of {@link SequenceNumberGeneratorAction#validPreconditions}
     * when the required {@code class} attribute is present and when it is missing.
     *
     * The underlying {@code PreconditionValidator} validates the presence of the
     * {@code class} attribute.  When the attribute is present the method must return
     * {@code true}; otherwise it must return {@code false}.
     */
    @Test
    public void testValidPreconditionsWithAndWithoutClassAttribute() throws Exception {
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();

        // ---- case 1: class attribute present ----
        AttributesImpl attrsWithClass = new AttributesImpl();
        attrsWithClass.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "org.example.Generator");

        SaxEventInterpretationContext mockContext1 = org.mockito.Mockito.mock(SaxEventInterpretationContext.class);
        boolean resultWithClass = action.validPreconditions(mockContext1, "sequenceNumberGenerator", attrsWithClass);
        assertTrue("validPreconditions should return true when the class attribute is present", resultWithClass);

        // ---- case 2: class attribute absent ----
        AttributesImpl attrsWithoutClass = new AttributesImpl(); // empty attribute list

        SaxEventInterpretationContext mockContext2 = org.mockito.Mockito.mock(SaxEventInterpretationContext.class);
        boolean resultWithoutClass = action.validPreconditions(mockContext2, "sequenceNumberGenerator", attrsWithoutClass);
        assertFalse("validPreconditions should return false when the class attribute is missing", resultWithoutClass);
    }
}
