package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SequenceNumberGeneratorActionTest {

    /**
     * Helper creates a minimal {@link SaxEventInterpretationContext}.  The real
     * Logback implementation requires a non‑null {@code Context} and a
     * {@code SaxEventInterpreter}, but for the purpose of these unit tests the
     * constructor tolerates {@code null} arguments because the code under test
     * does not touch them.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Verifies that {@link SequenceNumberGeneratorAction#buildCurrentModel}
     * creates a {@link SequenceNumberGeneratorModel} and copies the value of the
     * {@code class} attribute into the model.
     */
    @Test
    public void testBuildCurrentModelSetsClassName() throws Exception {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        Attributes attrs = new AttributesImpl();
        String expectedClassName = "java.lang.String";
        // The constant CLASS_ATTRIBUTE is defined in the super‑class {@link Action}
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", expectedClassName);

        SaxEventInterpretationContext context = createInterpretationContext();

        // Act
        Model model = action.buildCurrentModel(context, "sequenceNumberGenerator", attrs);

        // Assert – the returned model must be a SequenceNumberGeneratorModel
        assertTrue("Model should be a SequenceNumberGeneratorModel",
                model instanceof SequenceNumberGeneratorModel);

        // The model should expose the class name that we supplied.
        // The API of ComponentModel (the superclass) is not part of the provided
        // contract, therefore we retrieve the value via reflection.
        Object classNameValue = null;

        // First try a public getter (most likely present in the real library)
        try {
            Method getter = model.getClass().getMethod("getClassName");
            classNameValue = getter.invoke(model);
        } catch (NoSuchMethodException ignored) {
            // Fallback to direct field access
            Class<?> cls = model.getClass();
            while (cls != null && classNameValue == null) {
                try {
                    Field field = cls.getDeclaredField("className");
                    field.setAccessible(true);
                    classNameValue = field.get(model);
                } catch (NoSuchFieldException e) {
                    cls = cls.getSuperclass(); // walk up the hierarchy
                }
            }
        }

        assertNotNull("Class name should have been stored in the model", classNameValue);
        assertEquals("Stored class name must match the attribute value",
                expectedClassName, classNameValue);
    }

    /**
     * The pre‑condition validator checks that the mandatory {@code class}
     * attribute is present.  Supplying the attribute should make the validator
     * consider the element valid.
     */
    @Test
    public void testValidPreconditionsWithClassAttribute() {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        Attributes attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "java.lang.Integer");

        SaxEventInterpretationContext context = createInterpretationContext();

        // Act
        boolean valid = action.validPreconditions(context, "sequenceNumberGenerator", attrs);

        // Assert
        assertTrue("Preconditions should be valid when the class attribute is present", valid);
    }

    /**
     * When the mandatory {@code class} attribute is missing the validator must
     * reject the element.
     */
    @Test
    public void testValidPreconditionsWithoutClassAttribute() {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        Attributes attrs = new AttributesImpl(); // no attributes added

        SaxEventInterpretationContext context = createInterpretationContext();

        // Act
        boolean valid = action.validPreconditions(context, "sequenceNumberGenerator", attrs);

        // Assert
        assertFalse("Preconditions should be invalid when the class attribute is missing", valid);
    }
}
