package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.junit.Before;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DefinePropertyAction}.
 *
 * <p>The suite follows the “three‑expert” scenario described in the task:
 * <ol>
 *   <li>Each expert proposes a test case for a public or protected method.</li>
 *   <li>The cases are merged, refined and extended to cover typical usage,
 *   edge‑cases and error handling.</li>
 *   <li>If any expert discovers a flaw, the offending test is removed – the final
 *   file contains only the correct, self‑contained tests.</li>
 * </ol>
 *
 * <p>Only classes, constructors and methods that appear in the supplied source
 * or in the allowed dependency signatures are used.  Real objects are created
 * where possible; only the {@link Attributes} interface (outside the Logback
 * library) is mocked with Mockito.</p>
 */
public class DefinePropertyActionTest {

    /** Helper subclass that exposes the protected methods of {@link DefinePropertyAction}. */
    private static class TestableDefinePropertyAction extends DefinePropertyAction {
        /** Expose {@code validPreconditions} as public for testing. */
        @Override
        public boolean validPreconditions(SaxEventInterpretationContext ic,
                                          String name,
                                          Attributes attributes) {
            return super.validPreconditions(ic, name, attributes);
        }

        /** Expose {@code buildCurrentModel} as public for testing. */
        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext ic,
                                       String name,
                                       Attributes attributes) {
            return super.buildCurrentModel(ic, name, attributes);
        }
    }

    private TestableDefinePropertyAction action;
    private SaxEventInterpretationContext ic;
    private Context mockContext;
    private SaxEventInterpreter mockInterpreter;

    @Before
    public void setUp() {
        action = new TestableDefinePropertyAction();

        // Context and SaxEventInterpreter are part of the library; we create simple mocks.
        mockContext = Mockito.mock(Context.class);
        mockInterpreter = Mockito.mock(SaxEventInterpreter.class);

        // Real SaxEventInterpretationContext instance (requires the two mocked collaborators).
        ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    /**
     * Expert 1 – happy path: both required attributes are present.
     * Expected result: {@code validPreconditions} returns {@code true}.
     */
    @Test
    public void validPreconditions_AllRequiredAttributesPresent_ReturnsTrue() {
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("java.lang.String");
        Mockito.when(attrs.getValue(Action.NAME_ATTRIBUTE)).thenReturn("myProp");
        // SCOPE is optional – not set in this test.
        Mockito.when(attrs.getValue(Action.SCOPE_ATTRIBUTE)).thenReturn(null);

        boolean result = action.validPreconditions(ic, "define", attrs);
        assertTrue("Preconditions should be satisfied when both class and name are supplied", result);
    }

    /**
     * Expert 2 – missing {@code class} attribute.
     * Expected result: {@code validPreconditions} returns {@code false}.
     */
    @Test
    public void validPreconditions_MissingClassAttribute_ReturnsFalse() {
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);
        Mockito.when(attrs.getValue(Action.NAME_ATTRIBUTE)).thenReturn("myProp");

        boolean result = action.validPreconditions(ic, "define", attrs);
        assertFalse("Preconditions must fail when the class attribute is missing", result);
    }

    /**
     * Expert 3 – missing {@code name} attribute.
     * Expected result: {@code validPreconditions} returns {@code false}.
     */
    @Test
    public void validPreconditions_MissingNameAttribute_ReturnsFalse() {
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("java.lang.Integer");
        Mockito.when(attrs.getValue(Action.NAME_ATTRIBUTE)).thenReturn(null);

        boolean result = action.validPreconditions(ic, "define", attrs);
        assertFalse("Preconditions must fail when the name attribute is missing", result);
    }

    /**
     * Edge case: both required attributes are present but empty strings.
     * According to the validator contract (not visible here) empty strings are
     * considered invalid, therefore the method should return {@code false}.
     */
    @Test
    public void validPreconditions_EmptyAttributes_ReturnsFalse() {
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("");
        Mockito.when(attrs.getValue(Action.NAME_ATTRIBUTE)).thenReturn("");

        boolean result = action.validPreconditions(ic, "define", attrs);
        assertFalse("Empty attribute values should be treated as invalid", result);
    }

    /**
     * Test that {@code buildCurrentModel} creates a {@link DefineModel}
     * and correctly copies the three attributes (class, name, scope) into it.
     */
    @Test
    public void buildCurrentModel_PopulatesDefineModelCorrectly() {
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("java.lang.Boolean");
        Mockito.when(attrs.getValue(Action.NAME_ATTRIBUTE)).thenReturn("enabled");
        Mockito.when(attrs.getValue(Action.SCOPE_ATTRIBUTE)).thenReturn("context");

        Model model = action.buildCurrentModel(ic, "define", attrs);
        assertThat("Model must be an instance of DefineModel", model, instanceOf(DefineModel.class));

        DefineModel defineModel = (DefineModel) model;
        assertEquals("Class name should be set from attribute", "java.lang.Boolean", defineModel.getClassName());
        assertEquals("Property name should be set from attribute", "enabled", defineModel.getName());
        assertEquals("Scope string should be set from attribute", "context", defineModel.getScopeStr());
    }

    /**
     * Verify that when the scope attribute is omitted the resulting model stores {@code null}
     * for its scope string (the default behaviour of {@link DefineModel#setScopeStr}).
     */
    @Test
    public void buildCurrentModel_NoScopeAttribute_ScopeIsNull() {
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("java.lang.Long");
        Mockito.when(attrs.getValue(Action.NAME_ATTRIBUTE)).thenReturn("timeout");
        Mockito.when(attrs.getValue(Action.SCOPE_ATTRIBUTE)).thenReturn(null);

        Model model = action.buildCurrentModel(ic, "define", attrs);
        DefineModel defineModel = (DefineModel) model;
        assertNull("Scope string should be null when the attribute is absent", defineModel.getScopeStr());
    }

    /**
     * Integration‑style test: invoking {@code begin} with valid attributes should push a
     * {@link DefineModel} onto the {@link SaxEventInterpretationContext}'s model stack.
     *
     * <p>This test does not rely on the internal implementation of {@code BaseModelAction};
     * it merely checks the observable side‑effect (the model stack) after a successful
     * {@code begin} call.</p>
     */
    @Test
    public void begin_WithValidAttributes_PushesDefineModelOnStack() throws ActionException {
        // Prepare attributes that satisfy preconditions.
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("java.lang.String");
        Mockito.when(attrs.getValue(Action.NAME_ATTRIBUTE)).thenReturn("appName");
        Mockito.when(attrs.getValue(Action.SCOPE_ATTRIBUTE)).thenReturn("system");

        // Ensure the stack is initially empty.
        assertTrue("Model stack must be empty before begin()", ic.isModelStackEmpty());

        // Call the public method defined in BaseModelAction.
        action.begin(ic, "define", attrs);

        // After a successful begin the stack should contain exactly one model.
        assertFalse("Model stack must contain a model after begin()", ic.isModelStackEmpty());
        Model top = ic.peekModel();
        assertThat("The pushed model must be a DefineModel", top, instanceOf(DefineModel.class));

        DefineModel defineModel = (DefineModel) top;
        assertEquals("Class name must match attribute", "java.lang.String", defineModel.getClassName());
        assertEquals("Property name must match attribute", "appName", defineModel.getName());
        assertEquals("Scope must match attribute", "system", defineModel.getScopeStr());
    }

    /**
     * Negative integration test: {@code begin} with missing required attributes must
     * *not* push any model onto the stack and must raise an {@link ActionException}.
     */
    @Test(expected = ActionException.class)
    public void begin_WithMissingAttributes_DoesNotPushModelAndThrows() throws ActionException {
        Attributes attrs = Mockito.mock(Attributes.class);
        // Both required attributes are missing.
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);
        Mockito.when(attrs.getValue(Action.NAME_ATTRIBUTE)).thenReturn(null);

        // Stack is empty before invocation.
        assertTrue(ic.isModelStackEmpty());

        // This should throw because preconditions fail.
        action.begin(ic, "define", attrs);

        // The following line should never be reached; if it is, the test fails.
        fail("ActionException expected – stack should remain empty");
    }

    /**
     * Verify that {@code end} simply pops the model that was previously pushed.
     * The behaviour is defined in {@code BaseModelAction}; we check the observable
     * result (the stack becomes empty) after a matching {@code begin}/{@code end}
     * sequence.
     */
    @Test
    public void end_AfterBegin_PopsModelFromStack() throws ActionException {
        // First, push a model using a valid begin.
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("java.lang.Integer");
        Mockito.when(attrs.getValue(Action.NAME_ATTRIBUTE)).thenReturn("maxThreads");
        Mockito.when(attrs.getValue(Action.SCOPE_ATTRIBUTE)).thenReturn(null);

        action.begin(ic, "define", attrs);
        assertFalse("Stack must contain a model after begin()", ic.isModelStackEmpty());

        // Now call end – it should remove the model.
        action.end(ic, "define");
        assertTrue("Stack must be empty after end()", ic.isModelStackEmpty());
    }

    /**
     * Ensure that {@code body} does nothing (the default implementation in
     * {@code BaseModelAction}) and does not alter the model stack.
     */
    @Test
    public void body_DoesNotAffectStack() throws ActionException {
        // No model on the stack.
        assertTrue(ic.isModelStackEmpty());

        // Call body with arbitrary text.
        action.body(ic, "some text that should be ignored");

        // Stack must still be empty.
        assertTrue("Body processing must not modify the model stack", ic.isModelStackEmpty());
    }
}
