package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Unit tests for {@link ImportAction}.
 *
 * The tests focus on the two overridden protected methods
 * {@code validPreconditions} and {@code buildCurrentModel} as well as
 * the public life‑cycle methods {@code begin} and {@code end} inherited
 * from {@link BaseModelAction}.
 *
 * The library classes are used directly – no subclassing or mocking
 * of abstract library types other than the required {@link Context}
 * and {@link SaxEventInterpreter} interfaces.
 */
public class ImportActionTest {

    /**
     * Helper subclass that makes the protected methods of {@link ImportAction}
     * visible for direct testing.
     */
    private static class TestableImportAction extends ImportAction {
        @Override
        public boolean validPreconditions(SaxEventInterpretationContext intercon, String name,
                                          Attributes attributes) {
            return super.validPreconditions(intercon, name, attributes);
        }

        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
                                       String localName, Attributes attributes) {
            return super.buildCurrentModel(interpretationContext, localName, attributes);
        }
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext} with mocked
     * {@link Context} and {@link SaxEventInterpreter}. The context is
     * sufficient for exercising {@link BaseModelAction} logic.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        return new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    /**
     * Returns an {@link Attributes} instance that contains the mandatory
     * {@code class} attribute required by {@link ImportAction}.
     */
    private Attributes attributesWithClass(String className) {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", className);
        return attrs;
    }

    /**
     * Returns an {@link Attributes} instance that does **not** contain the
     * {@code class} attribute – used to verify that pre‑condition validation fails.
     */
    private Attributes attributesWithoutClass() {
        return new AttributesImpl(); // empty attribute list
    }

    // -----------------------------------------------------------------------
    // Tests for validPreconditions(...)
    // -----------------------------------------------------------------------

    @Test
    public void validPreconditions_returnsTrueWhenClassAttributePresent() throws Exception {
        TestableImportAction action = new TestableImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes attrs = attributesWithClass("com.example.Foo");

        // The validator inside ImportAction checks for the presence of the
        // CLASS_ATTRIBUTE. With the attribute supplied we expect a true result.
        boolean result = action.validPreconditions(ctx, "import", attrs);
        assertTrue("Preconditions should be satisfied when class attribute is present", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenClassAttributeMissing() throws Exception {
        TestableImportAction action = new TestableImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes attrs = attributesWithoutClass();

        // Without the required CLASS_ATTRIBUTE the validator should mark the
        // pre‑conditions as invalid.
        boolean result = action.validPreconditions(ctx, "import", attrs);
        assertFalse("Preconditions should fail when class attribute is missing", result);
    }

    // -----------------------------------------------------------------------
    // Tests for buildCurrentModel(...)
    // -----------------------------------------------------------------------

    @Test
    public void buildCurrentModel_createsImportModelWithClassName() throws Exception {
        TestableImportAction action = new TestableImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        String expectedClass = "com.example.Bar";
        Attributes attrs = attributesWithClass(expectedClass);

        Model model = action.buildCurrentModel(ctx, "import", attrs);
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of ImportModel", model instanceof ImportModel);

        ImportModel importModel = (ImportModel) model;
        assertEquals("Class name should be copied from attribute",
                expectedClass, importModel.getClassName());
    }

    // -----------------------------------------------------------------------
    // Integration style tests exercising the full life‑cycle (begin / end)
    // -----------------------------------------------------------------------

    @Test
    public void beginPushesImportModelOntoContextStackWhenPreconditionsPass() throws Exception {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        String className = "com.example.Baz";
        Attributes attrs = attributesWithClass(className);

        // Preconditions are satisfied, therefore begin() should push a model.
        action.begin(ctx, "import", attrs);

        // The top of the model stack must be an ImportModel with the same class name.
        Model top = ctx.peekModel();
        assertNotNull("Model stack should contain a model after begin()", top);
        assertTrue("Top model should be ImportModel", top instanceof ImportModel);
        assertEquals(className, ((ImportModel) top).getClassName());

        // The stack should not be empty.
        assertFalse("Model stack must not be empty after begin()", ctx.isModelStackEmpty());
    }

    @Test
    public void beginDoesNotPushModelWhenPreconditionsFail() throws Exception {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes attrs = attributesWithoutClass(); // missing required class attribute

        // Begin should complete without throwing but must not push a model.
        action.begin(ctx, "import", attrs);

        assertTrue("Model stack must remain empty when preconditions fail",
                ctx.isModelStackEmpty());
    }

    @Test
    public void endPopsModelFromContextStack() throws Exception {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        String className = "com.example.Qux";
        Attributes attrs = attributesWithClass(className);

        // First push a model via begin()
        action.begin(ctx, "import", attrs);
        assertFalse("Stack should contain a model before end()", ctx.isModelStackEmpty());

        // Now invoke end(); it should pop the model.
        action.end(ctx, "import");

        assertTrue("Stack should be empty after end()", ctx.isModelStackEmpty());
    }

    @Test
    public void endDoesNotThrowWhenStackIsEmpty() throws Exception {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Directly call end() without a prior begin(); the contract of BaseModelAction
        // specifies that this situation should be tolerated (no exception).
        try {
            action.end(ctx, "import");
        } catch (ActionException e) {
            fail("end() should not throw ActionException when the model stack is empty");
        }

        assertTrue("Stack should still be empty", ctx.isModelStackEmpty());
    }
}
