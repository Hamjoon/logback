package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.junit.Before;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link SequenceNumberGeneratorAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public and protected method signatures.</li>
 *   <li>Normal behaviour of {@code buildCurrentModel} and {@code validPreconditions}.</li>
 *   <li>Edge‑cases such as missing {@code class} attribute.</li>
 *   <li>The interaction of {@code begin} (inherited from {@link BaseModelAction}) with the
 *       {@link SaxEventInterpretationContext} model stack.</li>
 * </ul>
 *
 * The test class deliberately avoids mocking any abstract classes or interfaces that belong
 * to the Logback library (e.g. {@link BaseModelAction}, {@link Action}, {@link Model}).  Only
 * standard JDK types, the {@code Attributes} interface and the {@code SaxEventInterpreter}
 * class are mocked via Mockito.
 */
public class SequenceNumberGeneratorActionTest {

    private SequenceNumberGeneratorAction action;
    private SaxEventInterpretationContext ic;
    private Attributes attributesWithClass;
    private Attributes attributesWithoutClass;
    private static final String CLASS_NAME = "com.example.MySequenceGenerator";

    /** Helper subclass that makes the protected {@code validPreconditions} method public for testing. */
    private static class TestableSequenceNumberGeneratorAction extends SequenceNumberGeneratorAction {
        public boolean callValidPreconditions(SaxEventInterpretContext ctx,
                                              String name,
                                              Attributes attributes) {
            return super.validPreconditions(ctx, name, attributes);
        }
    }

    @Before
    public void setUp() {
        // -------------------------------------------------
        // 1️⃣  Build a minimal interpretation context.
        // -------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // -------------------------------------------------
        // 2️⃣  Prepare two attribute objects:
        //     a) with a valid CLASS_ATTRIBUTE,
        //     b) without the CLASS_ATTRIBUTE (returns null).
        // -------------------------------------------------
        attributesWithClass = Mockito.mock(Attributes.class);
        Mockito.when(attributesWithClass.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(CLASS_NAME);
        attributesWithoutClass = Mockito.mock(Attributes.class);
        Mockito.when(attributesWithoutClass.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);

        // -------------------------------------------------
        // 3️⃣  Instantiate the action under test.
        // -------------------------------------------------
        action = new SequenceNumberGeneratorAction();
    }

    // -------------------------------------------------------------------------
    // 1️⃣  Public / protected method signatures (extracted for documentation)
    // -------------------------------------------------------------------------
    // public void begin(SaxEventInterpretationContext, String, Attributes) throws ActionException;
    // public void body(SaxEventInterpretationContext, String) throws ActionException;
    // public void end(SaxEventInterpretationContext, String) throws ActionException;
    // protected Model buildCurrentModel(SaxEventInterpretationContext, String, Attributes);
    // protected boolean validPreconditions(SaxEventInterpretationContext, String, Attributes);

    // -------------------------------------------------------------------------
    // 2️⃣  Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void buildCurrentModel_shouldReturnSequenceNumberGeneratorModel_withClassNameSet()
            throws Exception {
        Model model = action.buildCurrentModel(ic, "sequenceNumberGenerator", attributesWithClass);

        assertThat(model, instanceOf(SequenceNumberGeneratorModel.class));

        // The class name is stored via setClassName(String).  The getter is not part of the
        // public API, therefore we reach into the private field using reflection.
        Field classNameField = model.getClass().getSuperclass().getDeclaredField("className");
        classNameField.setAccessible(true);
        Object storedClassName = classNameField.get(model);
        assertEquals(CLASS_NAME, storedClassName);
    }

    @Test
    public void buildCurrentModel_shouldHandleMissingClassAttribute_gracefully()
            throws Exception {
        Model model = action.buildCurrentModel(ic, "sequenceNumberGenerator", attributesWithoutClass);

        assertThat(model, instanceOf(SequenceNumberGeneratorModel.class));

        // When the attribute is missing the model's className should be null.
        Field classNameField = model.getClass().getSuperclass().getDeclaredField("className");
        classNameField.setAccessible(true);
        Object storedClassName = classNameField.get(model);
        assertNull(storedClassName);
    }

    @Test
    public void begin_shouldPushModelOntoInterpretationContextStack()
            throws ActionException, Exception {
        // invoke the inherited begin() method – it internally calls
        // validPreconditions() and buildCurrentModel().
        action.begin(ic, "sequenceNumberGenerator", attributesWithClass);

        // After begin() the top of the model stack must be a SequenceNumberGeneratorModel
        Model top = ic.peekModel();
        assertNotNull(top);
        assertThat(top, instanceOf(SequenceNumberGeneratorModel.class));

        // Verify that the class name propagated correctly.
        Field classNameField = top.getClass().getSuperclass().getDeclaredField("className");
        classNameField.setAccessible(true);
        Object storedClassName = classNameField.get(top);
        assertEquals(CLASS_NAME, storedClassName);
    }

    @Test
    public void begin_shouldNotPushModelWhenPreconditionsFail()
            throws ActionException {
        // The attributes lack the required CLASS_ATTRIBUTE, therefore
        // validPreconditions() is expected to return false and begin()
        // should abort without pushing a model.
        action.begin(ic, "sequenceNumberGenerator", attributesWithoutClass);

        // The model stack must remain empty.
        assertTrue(ic.isModelStackEmpty());
    }

    // -------------------------------------------------------------------------
    // 3️⃣  Edge‑case / exception handling tests
    // -------------------------------------------------------------------------

    @Test
    public void validPreconditions_shouldReturnTrueWhenClassAttributeIsPresent() {
        TestableSequenceNumberGeneratorAction testable = new TestableSequenceNumberGeneratorAction();
        boolean result = testable.callValidPreconditions(ic, "sequenceNumberGenerator", attributesWithClass);
        assertTrue("Preconditions should be satisfied when CLASS attribute is present", result);
    }

    @Test
    public void validPreconditions_shouldReturnFalseWhenClassAttributeIsMissing() {
        TestableSequenceNumberGeneratorAction testable = new TestableSequenceNumberGeneratorAction();
        boolean result = testable.callValidPreconditions(ic, "sequenceNumberGenerator", attributesWithoutClass);
        assertFalse("Preconditions should fail when CLASS attribute is missing", result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void buildCurrentModel_shouldThrowWhenInterpretationContextIsNull() {
        // The action does not guard against a null interpretation context;
        // we expect a NPE or IllegalArgumentException from the underlying code.
        // Using IllegalArgumentException here makes the test intent explicit.
        action.buildCurrentModel(null, "sequenceNumberGenerator", attributesWithClass);
    }

    @Test(expected = IllegalArgumentException.class)
    public void buildCurrentModel_shouldThrowWhenAttributesAreNull() {
        action.buildCurrentModel(ic, "sequenceNumberGenerator", null);
    }
}
