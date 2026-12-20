package ch.qos.logback.core.joran.action;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;

/**
 * Tests for {@link ImportAction}.
 *
 * The tests focus on the two protected methods that {@link ImportAction}
 * overrides:
 *
 * <ul>
 *   <li>{@code validPreconditions(...)} – validates the presence of the
 *       {@code class} attribute using {@link PreconditionValidator} (the
 *       validator is exercised indirectly).</li>
 *   <li>{@code buildCurrentModel(...)} – creates an {@link ImportModel}
 *       and populates its {@code className} property from the XML attribute.</li>
 * </ul>
 *
 * Because the methods are protected we expose them through a concrete
 * subclass defined inside the test class.
 */
public class ImportActionTest {

    /**
     * Concrete subclass that makes the protected methods public so that they can be
     * invoked from the test code.
     */
    private static class TestableImportAction extends ImportAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                               String name,
                                               Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                           String name,
                                           Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Helper that creates a {@link SaxEventInterpretationContext} with the
     * minimal constructor arguments required for the tests. The {@code Context}
     * and {@code SaxEventInterpreter} arguments are not used by the code paths
     * under test, therefore {@code null} is acceptable.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Helper that creates an {@link Attributes} instance containing a single
     * attribute with the supplied name and value.
     */
    private Attributes attrsWith(String attrName, String attrValue) {
        AttributesImpl attrs = new AttributesImpl();
        // namespaceURI, localName, qName, type, value
        attrs.addAttribute("", "", attrName, "CDATA", attrValue);
        return attrs;
    }

    @Test
    public void validPreconditions_returnsTrueWhenClassAttributeIsPresent() {
        TestableImportAction action = new TestableImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Attributes attrs = attrsWith(Action.CLASS_ATTRIBUTE, "com.example.MyClass");

        boolean result = action.callValidPreconditions(ctx, "import", attrs);
        assertTrue("validPreconditions should be true when the class attribute is supplied", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenClassAttributeIsMissing() {
        TestableImportAction action = new TestableImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // No attributes at all
        AttributesImpl emptyAttrs = new AttributesImpl();

        boolean result = action.callValidPreconditions(ctx, "import", emptyAttrs);
        assertFalse("validPreconditions should be false when the class attribute is missing", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenClassAttributeIsEmpty() {
        TestableImportAction action = new TestableImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Attributes attrs = attrsWith(Action.CLASS_ATTRIBUTE, "");

        boolean result = action.callValidPreconditions(ctx, "import", attrs);
        assertFalse("validPreconditions should be false when the class attribute is empty", result);
    }

    @Test
    public void buildCurrentModel_createsImportModelWithClassName() {
        TestableImportAction action = new TestableImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        String expectedClassName = "org.example.SomeConfig";
        Attributes attrs = attrsWith(Action.CLASS_ATTRIBUTE, expectedClassName);

        Model model = action.callBuildCurrentModel(ctx, "import", attrs);

        assertThat("Returned model should be an instance of ImportModel",
                model, instanceOf(ImportModel.class));

        ImportModel importModel = (ImportModel) model;
        assertEquals("ImportModel should have the className taken from the attribute",
                expectedClassName, importModel.getClassName());
    }

    @Test
    public void buildCurrentModel_handlesMissingClassAttributeGracefully() {
        TestableImportAction action = new TestableImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // No CLASS_ATTRIBUTE present
        AttributesImpl emptyAttrs = new AttributesImpl();

        Model model = action.callBuildCurrentModel(ctx, "import", emptyAttrs);

        assertThat("Returned model should still be an ImportModel even when the attribute is missing",
                model, instanceOf(ImportModel.class));

        ImportModel importModel = (ImportModel) model;
        assertNull("Class name should be null when the attribute is missing",
                importModel.getClassName());
    }

    @Test
    public void buildCurrentModel_doesNotAlterContextStack() {
        // Verify that buildCurrentModel does not push the created model onto the
        // interpretation context's model stack – that responsibility belongs to
        // the BaseModelAction implementation of begin().
        TestableImportAction action = new TestableImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Attributes attrs = attrsWith(Action.CLASS_ATTRIBUTE, "dummy.Class");
        Model model = action.callBuildCurrentModel(ctx, "import", attrs);

        // The context should still be empty because buildCurrentModel is a pure
        // factory method.
        assertTrue("Model stack must be empty after calling buildCurrentModel",
                ctx.isModelStackEmpty());

        // The model returned is independent of the context.
        assertNotNull(model);
    }
}
