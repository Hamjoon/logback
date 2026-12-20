package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SequenceNumberGeneratorActionTest {

    /**
     * Helper method to create a minimal {@link SaxEventInterpretationContext}
     * without having to provide a real {@link ch.qos.logback.core.Context}
     * or {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter}.
     * The constructor of {@code SaxEventInterpretationContext} only stores
     * the arguments; it does not dereference them for the operations we test.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Verify that {@link SequenceNumberGeneratorAction#buildCurrentModel}
     * creates an instance of {@link SequenceNumberGeneratorModel} and that
     * the supplied {@code CLASS_ATTRIBUTE} value is stored inside the model.
     * The {@code className} field lives in the superclass {@code ComponentModel},
     * which is not part of the public API; we therefore access it via reflection.
     */
    @Test
    public void testBuildCurrentModelSetsClassName() throws Exception {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        String expectedClassName = "com.example.MyGenerator";
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", expectedClassName);

        // Act
        Model model = action.buildCurrentModel(ctx, "sequenceNumberGenerator", attrs);

        // Assert – type
        assertTrue("Model should be a SequenceNumberGeneratorModel",
                model instanceof SequenceNumberGeneratorModel);

        // Assert – class name stored correctly (reflection)
        Field classNameField = model.getClass().getSuperclass().getDeclaredField("className");
        classNameField.setAccessible(true);
        Object actual = classNameField.get(model);
        assertEquals("Class name should be stored in the model", expectedClassName, actual);
    }

    /**
     * When the mandatory {@code CLASS_ATTRIBUTE} is present,
     * {@link SequenceNumberGeneratorAction#validPreconditions} must return {@code true}.
     */
    @Test
    public void testValidPreconditionsWithClassAttribute() {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "my.FooGenerator");

        // Act
        boolean result = action.validPreconditions(ctx, "sequenceNumberGenerator", attrs);

        // Assert
        assertTrue("Preconditions should be valid when CLASS_ATTRIBUTE is supplied", result);
    }

    /**
     * If the {@code CLASS_ATTRIBUTE} is missing, the pre‑condition validator
     * should mark the configuration as invalid and the method must return {@code false}.
     */
    @Test
    public void testValidPreconditionsWithoutClassAttribute() {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl(); // no attributes at all

        // Act
        boolean result = action.validPreconditions(ctx, "sequenceNumberGenerator", attrs);

        // Assert
        assertFalse("Preconditions should be invalid when CLASS_ATTRIBUTE is missing", result);
    }

    /**
     * Passing {@code null} for the {@link Attributes} argument should result
     * in a {@link NullPointerException}. This mirrors the behaviour of the
     * underlying {@code PreconditionValidator}, which dereferences the
     * attribute map without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void testValidPreconditionsWithNullAttributes() {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Act – this must throw NPE
        action.validPreconditions(ctx, "sequenceNumberGenerator", null);
    }

    /**
     * Verify that {@link SequenceNumberGeneratorAction#buildCurrentModel}
     * throws a {@link NullPointerException} when the {@link Attributes}
     * argument is {@code null}. This is the natural outcome because the
     * implementation calls {@code attributes.getValue(...)} without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void testBuildCurrentModelWithNullAttributes() {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Act – should throw NPE
        action.buildCurrentModel(ctx, "sequenceNumberGenerator", null);
    }
}
