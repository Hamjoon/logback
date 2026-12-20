package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SequenceNumberGeneratorActionTest {

    /**
     * Helper method to create a minimal {@link SaxEventInterpretationContext}
     * required for the tests.  Both {@link Context} and {@link SaxEventInterpreter}
     * are mocked because their real implementations are not needed for the
     * behaviour under test.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        return new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    /**
     * Verify that {@code buildCurrentModel} creates a {@link SequenceNumberGeneratorModel}
     * instance and that the {@code class} attribute from the XML element is correctly
     * transferred to the model.
     */
    @Test
    public void testBuildCurrentModelSetsClassName() throws Exception {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        String expectedClassName = "com.example.MyGenerator";
        attrs.addAttribute("", Action.CLASS_ATTRIBUTE, Action.CLASS_ATTRIBUTE, "CDATA", expectedClassName);

        // Act
        Model model = action.buildCurrentModel(ic, "sequenceNumberGenerator", attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of SequenceNumberGeneratorModel",
                model instanceof SequenceNumberGeneratorModel);

        // The class name is stored in the superclass ComponentModel which is not
        // part of the public API provided in the task description.  We therefore
        // use reflection to read the private field named 'className'.
        Field classNameField = model.getClass().getSuperclass().getDeclaredField("className");
        classNameField.setAccessible(true);
        Object actualClassName = classNameField.get(model);
        assertEquals("Class name should be set from the attribute", expectedClassName, actualClassName);
    }

    /**
     * Verify that successive calls to {@code buildCurrentModel} return distinct
     * model instances (i.e. a fresh object each time).
     */
    @Test
    public void testBuildCurrentModelCreatesNewInstanceEachCall() {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", Action.CLASS_ATTRIBUTE, Action.CLASS_ATTRIBUTE, "CDATA", "dummy");

        // Act
        Model first = action.buildCurrentModel(ic, "sequenceNumberGenerator", attrs);
        Model second = action.buildCurrentModel(ic, "sequenceNumberGenerator", attrs);

        // Assert
        assertNotSame("Each call should produce a new model instance", first, second);
    }

    /**
     * When the required {@code class} attribute is present, {@code validPreconditions}
     * should return {@code true}.
     */
    @Test
    public void testValidPreconditionsWithClassAttribute() {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", Action.CLASS_ATTRIBUTE, Action.CLASS_ATTRIBUTE, "CDATA", "com.example.Generator");

        // Act
        boolean result = action.validPreconditions(ic, "sequenceNumberGenerator", attrs);

        // Assert
        assertTrue("Preconditions should be valid when class attribute is supplied", result);
    }

    /**
     * When the {@code class} attribute is missing, {@code validPreconditions}
     * should return {@code false}.  This mirrors the behaviour of the internal
     * {@link PreconditionValidator} which validates the presence of the attribute.
     */
    @Test
    public void testValidPreconditionsWithoutClassAttribute() {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl(); // no attributes added

        // Act
        boolean result = action.validPreconditions(ic, "sequenceNumberGenerator", attrs);

        // Assert
        assertFalse("Preconditions should be invalid when class attribute is missing", result);
    }

    /**
     * The {@code validPreconditions} method should tolerate a {@code null}
     * value for the class attribute (treated as missing) and return {@code false}.
     */
    @Test
    public void testValidPreconditionsWithNullClassAttribute() {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        // Add an attribute with a null value (SAX API permits null for value)
        attrs.addAttribute("", Action.CLASS_ATTRIBUTE, Action.CLASS_ATTRIBUTE, "CDATA", null);

        // Act
        boolean result = action.validPreconditions(ic, "sequenceNumberGenerator", attrs);

        // Assert
        assertFalse("Preconditions should be invalid when class attribute value is null", result);
    }
}
