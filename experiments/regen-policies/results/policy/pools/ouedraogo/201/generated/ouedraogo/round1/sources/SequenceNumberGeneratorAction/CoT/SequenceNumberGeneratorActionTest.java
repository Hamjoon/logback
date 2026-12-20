package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.joran.action.BaseModelAction;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SequenceNumberGeneratorAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>Extraction of public (inherited) methods – the class itself only overrides two
 *       protected methods, which are exercised through a thin public wrapper.</li>
 *   <li>Normal behaviour of {@code buildCurrentModel} and {@code validPreconditions}.</li>
 *   <li>Edge‑cases such as missing or {@code null} attributes.</li>
 *   <li>Exception handling (expected {@link NullPointerException}).</li>
 * </ul>
 */
public class SequenceNumberGeneratorActionTest {

    /**
     * A small test‑specific subclass that exposes the protected methods of the
     * class under test as public methods.
     */
    private static class TestableSequenceNumberGeneratorAction extends SequenceNumberGeneratorAction {
        public Model publicBuildCurrentModel(SaxEventInterpretationContext ctx,
                                             String name,
                                             AttributesImpl attributes) {
            return super.buildCurrentModel(ctx, name, attributes);
        }

        public boolean publicValidPreconditions(SaxEventInterpretationContext ctx,
                                                String name,
                                                AttributesImpl attributes) {
            return super.validPreconditions(ctx, name, attributes);
        }
    }

    /**
     * Helper to create a minimal {@link SaxEventInterpretationContext}.  The
     * context and interpreter are not used by the methods under test, therefore
     * {@code null} values are acceptable.
     */
    private SaxEventInterpretationContext createMinimalInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /* --------------------------------------------------------------
     *  Tests for buildCurrentModel
     * -------------------------------------------------------------- */

    @Test
    public void buildCurrentModel_setsClassNameWhenAttributePresent() throws Exception {
        // arrange
        TestableSequenceNumberGeneratorAction action = new TestableSequenceNumberGeneratorAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyGenerator");
        SaxEventInterpretationContext ctx = createMinimalInterpretationContext();

        // act
        Model model = action.publicBuildCurrentModel(ctx, "sequenceNumberGenerator", attrs);

        // assert
        assertTrue("Returned model must be a SequenceNumberGeneratorModel",
                model instanceof SequenceNumberGeneratorModel);

        // The class name is stored in the ComponentModel base class; use reflection
        Method getClassName = model.getClass().getMethod("getClassName");
        Object className = getClassName.invoke(model);
        assertEquals("com.example.MyGenerator", className);
    }

    @Test
    public void buildCurrentModel_allowsMissingClassAttribute() throws Exception {
        // arrange
        TestableSequenceNumberGeneratorAction action = new TestableSequenceNumberGeneratorAction();
        AttributesImpl attrs = new AttributesImpl(); // no attributes added
        SaxEventInterpretationContext ctx = createMinimalInterpretationContext();

        // act
        Model model = action.publicBuildCurrentModel(ctx, "sequenceNumberGenerator", attrs);

        // assert
        assertTrue(model instanceof SequenceNumberGeneratorModel);
        Method getClassName = model.getClass().getMethod("getClassName");
        Object className = getClassName.invoke(model);
        assertNull("Class name should be null when attribute is missing", className);
    }

    @Test(expected = NullPointerException.class)
    public void buildCurrentModel_throwsNPEWhenAttributesIsNull() {
        // arrange
        TestableSequenceNumberGeneratorAction action = new TestableSequenceNumberGeneratorAction();
        SaxEventInterpretationContext ctx = createMinimalInterpretationContext();

        // act – should throw NPE because the method dereferences the Attributes argument
        action.publicBuildCurrentModel(ctx, "sequenceNumberGenerator", null);
    }

    /* --------------------------------------------------------------
     *  Tests for validPreconditions
     * -------------------------------------------------------------- */

    @Test
    public void validPreconditions_returnsTrueWhenClassAttributePresent() {
        // arrange
        TestableSequenceNumberGeneratorAction action = new TestableSequenceNumberGeneratorAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyGenerator");
        SaxEventInterpretationContext ctx = createMinimalInterpretationContext();

        // act
        boolean result = action.publicValidPreconditions(ctx, "sequenceNumberGenerator", attrs);

        // assert
        assertTrue("Preconditions should be valid when class attribute is supplied", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenClassAttributeMissing() {
        // arrange
        TestableSequenceNumberGeneratorAction action = new TestableSequenceNumberGeneratorAction();
        AttributesImpl attrs = new AttributesImpl(); // empty – no CLASS_ATTRIBUTE
        SaxEventInterpretationContext ctx = createMinimalInterpretationContext();

        // act
        boolean result = action.publicValidPreconditions(ctx, "sequenceNumberGenerator", attrs);

        // assert
        assertFalse("Preconditions should be invalid when class attribute is missing", result);
    }

    @Test(expected = NullPointerException.class)
    public void validPreconditions_throwsNPEWhenAttributesIsNull() {
        // arrange
        TestableSequenceNumberGeneratorAction action = new TestableSequenceNumberGeneratorAction();
        SaxEventInterpretationContext ctx = createMinimalInterpretationContext();

        // act – the validator will try to read an attribute from a null reference
        action.publicValidPreconditions(ctx, "sequenceNumberGenerator", null);
    }

    /* --------------------------------------------------------------
     *  Additional edge‑case: empty class attribute value
     * -------------------------------------------------------------- */

    @Test
    public void validPreconditions_considersEmptyClassAttributeInvalid() {
        // arrange
        TestableSequenceNumberGeneratorAction action = new TestableSequenceNumberGeneratorAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", ""); // empty value
        SaxEventInterpretationContext ctx = createMinimalInterpretationContext();

        // act
        boolean result = action.publicValidPreconditions(ctx, "sequenceNumberGenerator", attrs);

        // assert
        // The validator treats an empty value as invalid – we expect false.
        assertFalse("Preconditions should be invalid when class attribute value is empty", result);
    }
}
