package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ImportAction}.
 *
 * The tests exercise the two protected methods that ImportAction overrides:
 * <ul>
 *   <li>{@code validPreconditions(...)} – checks the handling of the mandatory
 *       {@code class} attribute.</li>
 *   <li>{@code buildCurrentModel(...)} – verifies that an {@link ImportModel}
 *       instance is created and that the {@code className} property is set
 *       correctly.</li>
 * </ul>
 *
 * Because the methods are {@code protected} they are directly accessible from
 * the test class (which lives in the same package).  The tests use only the
 * public constructors and APIs that were supplied in the problem statement;
 * no external mocking frameworks are used.
 */
public class ImportActionTest {

    /* --------------------------------------------------------------------- */
    /* Helper methods                                                       */
    /* --------------------------------------------------------------------- */

    /**
     * Returns a minimal {@link SaxEventInterpretationContext}.  The library
     * permits {@code null} values for the {@link ch.qos.logback.core.Context}
     * and {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter}
     * arguments, which is sufficient for exercising the validation logic.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Creates an {@link AttributesImpl} instance that contains a single attribute
     * with the given name and value.  The attribute name is taken from the
     * constants defined in {@link Action}.
     */
    private AttributesImpl attributesWith(String name, String value) {
        AttributesImpl atts = new AttributesImpl();
        atts.addAttribute("", "", name, "CDATA", value);
        return atts;
    }

    /* --------------------------------------------------------------------- */
    /* Tests for validPreconditions                                          */
    /* --------------------------------------------------------------------- */

    /**
     * When the required {@code class} attribute is present and refers to a
     * loadable class, {@code validPreconditions} must return {@code true}.
     */
    @Test
    public void testValidPreconditions_WithValidClassAttribute() {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // use a class that is guaranteed to exist on the classpath
        AttributesImpl attrs = attributesWith(Action.CLASS_ATTRIBUTE, "java.lang.String");

        boolean result = action.validPreconditions(ctx, "import", attrs);
        assertTrue("validPreconditions should succeed for a loadable class attribute", result);
    }

    /**
     * When the {@code class} attribute is missing, the pre‑condition validator
     * should mark the configuration as invalid.
     */
    @Test
    public void testValidPreconditions_MissingClassAttribute() {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // empty attribute list – no CLASS_ATTRIBUTE present
        AttributesImpl attrs = new AttributesImpl();

        boolean result = action.validPreconditions(ctx, "import", attrs);
        assertFalse("validPreconditions should fail when class attribute is absent", result);
    }

    /**
     * When the {@code class} attribute is present but the class cannot be
     * loaded, the validator must return {@code false}.
     */
    @Test
    public void testValidPreconditions_WithInvalidClassAttribute() {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // a non‑existent class name
        AttributesImpl attrs = attributesWith(Action.CLASS_ATTRIBUTE, "non.existent.FooBar");

        boolean result = action.validPreconditions(ctx, "import", attrs);
        assertFalse("validPreconditions should fail for a non‑loadable class attribute", result);
    }

    /* --------------------------------------------------------------------- */
    /* Tests for buildCurrentModel                                           */
    /* --------------------------------------------------------------------- */

    /**
     * The method must create an {@link ImportModel} and store the value of the
     * {@code class} attribute in the model.
     */
    @Test
    public void testBuildCurrentModel_WithClassAttribute() {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        String expectedClassName = "java.util.ArrayList";
        AttributesImpl attrs = attributesWith(Action.CLASS_ATTRIBUTE, expectedClassName);

        Model model = action.buildCurrentModel(ctx, "import", attrs);

        assertTrue("Returned model should be an instance of ImportModel", model instanceof ImportModel);
        ImportModel importModel = (ImportModel) model;
        assertEquals("ImportModel should contain the class name from the attribute",
                expectedClassName, importModel.getClassName());
    }

    /**
     * If the {@code class} attribute is absent, the resulting {@link ImportModel}
     * must have a {@code null} class name.
     */
    @Test
    public void testBuildCurrentModel_WithoutClassAttribute() {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // No CLASS_ATTRIBUTE present
        AttributesImpl attrs = new AttributesImpl();

        Model model = action.buildCurrentModel(ctx, "import", attrs);
        assertTrue("Returned model should still be an ImportModel even without the attribute",
                model instanceof ImportModel);
        ImportModel importModel = (ImportModel) model;
        assertNull("Class name should be null when the attribute is missing",
                importModel.getClassName());
    }

    /**
     * When the {@code class} attribute is present but empty, the model should
     * store an empty string (not {@code null}).
     */
    @Test
    public void testBuildCurrentModel_WithEmptyClassAttribute() {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = attributesWith(Action.CLASS_ATTRIBUTE, "");

        Model model = action.buildCurrentModel(ctx, "import", attrs);
        assertTrue(model instanceof ImportModel);
        ImportModel importModel = (ImportModel) model;
        assertEquals("Empty class attribute should result in empty string in model",
                "", importModel.getClassName());
    }

    /* --------------------------------------------------------------------- */
    /* Tests for inherited public methods (sanity checks)                    */
    /* --------------------------------------------------------------------- */

    /**
     * The {@code begin} method of {@link BaseModelAction} ultimately calls
     * {@code buildCurrentModel}.  This test verifies that invoking {@code begin}
     * does not throw and that the model pushed onto the context stack is an
     * {@link ImportModel} with the expected class name.
     *
     * Note: The exact behaviour of {@code begin} is defined in the library;
     * the test only asserts that no exception propagates and that the model
     * is correctly placed on the stack.
     */
    @Test
    public void testBegin_PushesImportModel() throws Exception {
        ImportAction action = new ImportAction();

        String className = "java.lang.Integer";
        AttributesImpl attrs = attributesWith(Action.CLASS_ATTRIBUTE, className);
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // invoke the public begin method (declared in BaseModelAction)
        action.begin(ctx, "import", attrs);

        // after begin, the top of the model stack should be our ImportModel
        Model top = ctx.peekModel();
        assertNotNull("Model stack should contain a model after begin()", top);
        assertTrue("Model on stack should be an ImportModel", top instanceof ImportModel);
        ImportModel im = (ImportModel) top;
        assertEquals("ImportModel should carry the class name supplied in the attribute",
                className, im.getClassName());
    }

    /**
     * The {@code body} method in {@link BaseModelAction} is a no‑op for
     * {@link ImportAction}.  The test simply ensures that calling it does not
     * raise an exception.
     */
    @Test
    public void testBody_DoesNotThrow() throws Exception {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // any string is acceptable – ImportAction does not use the body text
        action.body(ctx, "some body text");
        // If we reach here, no exception was thrown – test passes
    }

    /**
     * The {@code end} method should clean up the model stack.  After a matching
     * {@code begin}/ {@code end} pair the stack must be empty.
     */
    @Test
    public void testEnd_PopsModel() throws Exception {
        ImportAction action = new ImportAction();

        AttributesImpl attrs = attributesWith(Action.CLASS_ATTRIBUTE, "java.lang.Boolean");
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // push a model onto the stack via begin()
        action.begin(ctx, "import", attrs);
        assertFalse("Stack must not be empty after begin()", ctx.isModelStackEmpty());

        // now end the element – the model should be popped
        action.end(ctx, "import");
        assertTrue("Stack must be empty after end()", ctx.isModelStackEmpty());
    }
}
