package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ImportAction}.
 *
 * <p>The tests cover the two protected methods that contain the
 * actual logic of this class:</p>
 *
 * <ul>
 *   <li>{@code validPreconditions(...)} – verifies that the required
 *       {@code class} attribute is present and non‑empty.</li>
 *   <li>{@code buildCurrentModel(...)} – creates an {@link ImportModel}
 *       and populates its {@code className} property from the XML
 *       attribute.</li>
 * </ul>
 *
 * <p>Because the methods are {@code protected}, a small test‑specific
 * subclass {@code TestableImportAction} is used to expose them.  No
 * mocking of Logback classes is performed – real objects are created
 * via the public constructors that are part of the supplied API.</p>
 */
public class ImportActionTest {

    /**
     * Minimal concrete {@link Context} implementation required by
     * {@link SaxEventInterpretationContext}.  The real Logback {@code Context}
     * class is a concrete class with a public no‑arg constructor, so we can
     * safely instantiate it directly.  If the library version used in the
     * execution environment does not provide a public constructor, this
     * class can be replaced by {@code null} because the methods under test
     * never touch the context.
     */
    private static class SimpleContext extends Context {
        public SimpleContext() {
            super();
        }
    }

    /**
     * Minimal concrete {@link SaxEventInterpreter} implementation.
     * The interpreter is never consulted by the protected methods we test,
     * therefore an empty stub is sufficient.
     */
    private static class DummySaxEventInterpreter extends SaxEventInterpreter {
        public DummySaxEventInterpreter() {
            super();
        }
    }

    /**
     * Testable wrapper that exposes the protected methods of {@link ImportAction}.
     */
    private static class TestableImportAction extends ImportAction {
        Model exposeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                      String name,
                                      Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }

        boolean exposeValidPreconditions(SaxEventInterpretationContext ctx,
                                          String name,
                                          Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    /** Helper to create a fresh interpretation context for every test. */
    private SaxEventInterpretationContext newInterpretationContext() {
        Context ctx = new SimpleContext();
        SaxEventInterpreter interpreter = new DummySaxEventInterpreter();
        return new SaxEventInterpretationContext(ctx, interpreter);
    }

    /** Helper to create an {@link Attributes} instance with the given class attribute. */
    private Attributes attributesWithClass(String classValue) {
        AttributesImpl attrs = new AttributesImpl();
        // The constant Action.CLASS_ATTRIBUTE is defined as "class"
        attrs.addAttribute("", Action.CLASS_ATTRIBUTE, Action.CLASS_ATTRIBUTE,
                "CDATA", classValue);
        return attrs;
    }

    /** Helper to create an empty {@link Attributes} instance (no attributes). */
    private Attributes emptyAttributes() {
        return new AttributesImpl();
    }

    /** --------------------------------------------------------------------- */
    /**                     TESTS FOR validPreconditions()                     */
    /** --------------------------------------------------------------------- */

    @Test
    public void validPreconditions_returnsTrue_whenClassAttributePresentAndNonEmpty() {
        TestableImportAction action = new TestableImportAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        Attributes attrs = attributesWithClass("com.example.MyConfig");

        boolean result = action.exposeValidPreconditions(ctx, "import", attrs);
        assertTrue("Preconditions should be valid when a non‑empty class attribute is supplied", result);
    }

    @Test
    public void validPreconditions_returnsFalse_whenClassAttributeMissing() {
        TestableImportAction action = new TestableImportAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        Attributes attrs = emptyAttributes();

        boolean result = action.exposeValidPreconditions(ctx, "import", attrs);
        assertFalse("Preconditions should be invalid when the class attribute is missing", result);
    }

    @Test
    public void validPreconditions_returnsFalse_whenClassAttributeEmpty() {
        TestableImportAction action = new TestableImportAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        Attributes attrs = attributesWithClass("");

        boolean result = action.exposeValidPreconditions(ctx, "import", attrs);
        assertFalse("Preconditions should be invalid when the class attribute is empty", result);
    }

    @Test
    public void validPreconditions_handlesNullAttributesGracefully() {
        TestableImportAction action = new TestableImportAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // According to the contract of Action, attributes should never be null,
        // but we verify that the implementation does not throw NPE.
        boolean result = action.exposeValidPreconditions(ctx, "import", null);
        assertFalse("Preconditions should be false when attributes are null (defensive check)", result);
    }

    /** --------------------------------------------------------------------- */
    /**                     TESTS FOR buildCurrentModel()                     */
    /** --------------------------------------------------------------------- */

    @Test
    public void buildCurrentModel_createsImportModel_withClassNameSet() {
        TestableImportAction action = new TestableImportAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        String expectedClassName = "com.example.SomeClass";
        Attributes attrs = attributesWithClass(expectedClassName);

        Model model = action.exposeBuildCurrentModel(ctx, "import", attrs);

        assertNotNull("Model returned by buildCurrentModel must not be null", model);
        assertTrue("Model should be an instance of ImportModel", model instanceof ImportModel);

        ImportModel importModel = (ImportModel) model;
        assertEquals("ImportModel must contain the class name supplied in the attribute",
                expectedClassName, importModel.getClassName());
    }

    @Test
    public void buildCurrentModel_returnsImportModelEvenWhenClassAttributeAbsent() {
        TestableImportAction action = new TestableImportAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        Attributes attrs = emptyAttributes();

        Model model = action.exposeBuildCurrentModel(ctx, "import", attrs);

        assertNotNull("Model must never be null even if attributes are missing", model);
        assertTrue("Model should still be an ImportModel", model instanceof ImportModel);

        ImportModel importModel = (ImportModel) model;
        assertNull("Class name should be null when the attribute is missing",
                importModel.getClassName());
    }

    @Test
    public void buildCurrentModel_doesNotModifyInterpretationContextStack() {
        TestableImportAction action = new TestableImportAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // Ensure the model stack is initially empty
        assertTrue("Model stack should start empty", ctx.isModelStackEmpty());

        Attributes attrs = attributesWithClass("com.example.Foo");
        action.exposeBuildCurrentModel(ctx, "import", attrs);

        // The method under test should not push anything onto the stack;
        // this is the responsibility of BaseModelAction.begin().
        assertTrue("Model stack must remain unchanged after buildCurrentModel",
                ctx.isModelStackEmpty());
    }

    /** --------------------------------------------------------------------- */
    /**                     END‑TO‑END BEHAVIOUR (optional)                    */
    /** --------------------------------------------------------------------- */

    @Test
    public void begin_throwsActionException_whenPreconditionsFail() {
        // This test exercises the public `begin` method inherited from BaseModelAction.
        // It confirms that an ActionException is thrown if the class attribute is missing.
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        Attributes attrs = emptyAttributes(); // missing class attribute

        try {
            action.begin(ctx, "import", attrs);
            fail("Expected ActionException because preconditions are not satisfied");
        } catch (ActionException ex) {
            // Expected path – the message should contain the element name.
            assertThat(ex.getMessage(), Matchers.containsString("import"));
        }
    }

    @Test
    public void begin_pushesImportModelOntoStack_whenPreconditionsPass() throws ActionException {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        String className = "com.example.Bar";
        Attributes attrs = attributesWithClass(className);

        // Preconditions are satisfied, so begin() should push a model.
        action.begin(ctx, "import", attrs);

        assertFalse("Model stack should contain a model after successful begin()", ctx.isModelStackEmpty());

        Model top = ctx.peekModel();
        assertTrue("Top of the stack must be an ImportModel", top instanceof ImportModel);
        assertEquals(className, ((ImportModel) top).getClassName());

        // Cleanup – pop the model to keep the context tidy for other tests.
        ctx.popModel();
    }
}
