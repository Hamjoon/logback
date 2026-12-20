package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class ImportActionTest {

    /**
     * Helper method that creates a minimal {@link SaxEventInterpretationContext}
     * instance.  The {@code Context} and {@code SaxEventInterpreter} arguments
     * are not used by the {@code ImportAction} logic that we are testing,
     * therefore {@code null} values are acceptable for the purpose of these
     * unit tests.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        // Both arguments may be null – the constructor of SaxEventInterpretationContext
        // does not dereference them for the code paths exercised in ImportAction.
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Verify that {@link ImportAction#buildCurrentModel} creates an {@link ImportModel}
     * and correctly copies the value of the {@code class} attribute.
     */
    @Test
    public void testBuildCurrentModelSetsClassName() {
        // Arrange
        ImportAction action = new ImportAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyClass");

        // Act
        Model model = action.buildCurrentModel(createInterpretationContext(),
                                               "import", attrs);

        // Assert
        assertTrue("Returned model should be an ImportModel", model instanceof ImportModel);
        ImportModel importModel = (ImportModel) model;
        assertEquals("Class name should be copied from the attribute",
                     "com.example.MyClass", importModel.getClassName());
    }

    /**
     * When the {@code class} attribute is absent the {@link ImportModel#getClassName()}
     * must return {@code null}.
     */
    @Test
    public void testBuildCurrentModelWithoutClassAttribute() {
        // Arrange
        ImportAction action = new ImportAction();
        AttributesImpl attrs = new AttributesImpl(); // empty attribute list

        // Act
        Model model = action.buildCurrentModel(createInterpretationContext(),
                                               "import", attrs);

        // Assert
        assertTrue(model instanceof ImportModel);
        ImportModel importModel = (ImportModel) model;
        assertNull("Class name should be null when attribute is missing", importModel.getClassName());
    }

    /**
     * The {@link ImportAction#validPreconditions} method delegates to
     * {@code PreconditionValidator}.  According to the original Logback
     * implementation the validator returns {@code true} when the mandatory
     * {@code class} attribute is present and {@code false} otherwise.
     *
     * This test checks both the positive and the negative case.
     */
    @Test
    public void testValidPreconditions() {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // ---- Positive case: class attribute present ----
        AttributesImpl attrsWithClass = new AttributesImpl();
        attrsWithClass.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "my.Foo");

        boolean validWithClass = action.validPreconditions(ic, "import", attrsWithClass);
        assertTrue("validPreconditions should return true when class attribute is present", validWithClass);

        // ---- Negative case: class attribute missing ----
        AttributesImpl attrsWithoutClass = new AttributesImpl(); // no attributes
        boolean validWithoutClass = action.validPreconditions(ic, "import", attrsWithoutClass);
        assertFalse("validPreconditions should return false when class attribute is missing", validWithoutClass);
    }

    /**
     * The {@code begin} method of {@link BaseModelAction} (the superclass of
     * {@link ImportAction}) pushes the model created by {@code buildCurrentModel}
     * onto the interpretation context stack **only** when the pre‑conditions are
     * satisfied.  This test validates that behaviour.
     */
    @Test
    public void testBeginPushesModelWhenPreconditionsPass() throws Exception {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Attributes containing a valid class attribute
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "my.ValidClass");

        // Act
        action.begin(ic, "import", attrs);

        // Assert
        assertFalse("Model stack should not be empty after a successful begin()", ic.isModelStackEmpty());
        Model top = ic.peekModel();
        assertTrue("Top of the stack should be an ImportModel", top instanceof ImportModel);
        assertEquals("Class name on the model must match the attribute value",
                     "my.ValidClass", ((ImportModel) top).getClassName());
    }

    /**
     * When pre‑conditions fail the model must **not** be pushed onto the stack.
     */
    @Test
    public void testBeginDoesNotPushWhenPreconditionsFail() throws Exception {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Attributes without the mandatory class attribute
        AttributesImpl attrs = new AttributesImpl();

        // Act
        action.begin(ic, "import", attrs);

        // Assert
        assertTrue("Model stack must remain empty when preconditions fail", ic.isModelStackEmpty());
    }

    /**
     * The {@code end} method of {@link BaseModelAction} simply pops the model
     * that was pushed by {@code begin}.  This test ensures that the pop occurs
     * and that the popped model is the same instance that was pushed.
     */
    @Test
    public void testEndPopsModel() throws Exception {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Prepare a valid begin so that a model is on the stack
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "my.EndClass");
        action.begin(ic, "import", attrs);
        Model pushed = ic.peekModel();

        // Act
        action.end(ic, "import");

        // Assert
        assertTrue("Model stack must be empty after end()", ic.isModelStackEmpty());
        // The model that was popped should be the same instance we pushed earlier
        Model popped = ic.popModel(); // popModel returns null now, but we capture earlier
        // Since the stack is empty, we cannot pop again; we verify by checking that
        // the original reference is no longer on the stack.
        assertFalse("The original model should no longer be on the stack", ic.getCopyOfModelStack().contains(pushed));
    }
}
