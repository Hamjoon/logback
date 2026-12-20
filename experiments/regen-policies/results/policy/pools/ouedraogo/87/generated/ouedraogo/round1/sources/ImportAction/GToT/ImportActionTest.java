package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;


import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ImportAction}.
 *
 * The suite covers:
 * <ul>
 *   <li>Extraction of the public (inherited) API – only the two protected
 *       methods are overridden in {@code ImportAction} and therefore need
 *       direct testing.</li>
 *   <li>Normal use cases (class attribute present, correct value).</li>
 *   <li>Edge cases (missing class attribute, empty value, repeated calls).</li>
 *   <li>Exception‑free execution of the overridden methods.</li>
 * </ul>
 *
 * Because {@code validPreconditions} and {@code buildCurrentModel} are
 * <em>protected</em>, a small test‑specific subclass is used to expose them as
 * public methods. No mocking frameworks are used – only real objects that can be
 * constructed with the public API supplied in the description.
 */
public class ImportActionTest {

    /**
     * A thin wrapper that makes the protected methods of {@link ImportAction}
     * accessible for testing.
     */
    private static class TestableImportAction extends ImportAction {
        public boolean publicValidPreconditions(SaxEventInterpretationContext ctx,
                                                String name,
                                                Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        public Model publicBuildCurrentModel(SaxEventInterpretationContext ctx,
                                             String name,
                                             Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Helper that creates a {@link SaxEventInterpretationContext} with
     * {@code null} {@link Context} and {@link SaxEventInterpreter}. The
     * constructor of {@code SaxEventInterpretationContext} does not dereference
     * these arguments, so they can safely be {@code null} for the purpose of
     * these tests.
     */
    private static SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretContext(null, null);
    }

    /** Simple concrete subclass of {@link SaxEventInterpretationContext} that
     *  only forwards the constructor – it exists so we can instantiate the
     *  class without pulling in the full Logback implementation. */
    private static class SaxEventInterpretContext extends SaxEventInterpretationContext {
        public SaxEventInterpretContext(ch.qos.logback.core.Context context,
                                        SaxEventInterpreter interpreter) {
            super(context, interpreter);
        }
    }

    /* --------------------------------------------------------------------- *
     *  Normal use case tests
     * --------------------------------------------------------------------- */

    @Test
    public void buildCurrentModel_setsClassName_whenAttributePresent() {
        // arrange
        TestableImportAction action = new TestableImportAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyClass");
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // act
        Model model = action.publicBuildCurrentModel(ctx, "import", attrs);

        // assert
        assertTrue("Returned model must be an ImportModel", model instanceof ImportModel);
        ImportModel importModel = (ImportModel) model;
        assertEquals("Class name must be taken from the attribute",
                "com.example.MyClass", importModel.getClassName());
    }

    @Test
    public void buildCurrentModel_returnsNullClassName_whenAttributeMissing() {
        // arrange
        TestableImportAction action = new TestableImportAction();
        AttributesImpl attrs = new AttributesImpl(); // no CLASS_ATTRIBUTE
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // act
        Model model = action.publicBuildCurrentModel(ctx, "import", attrs);
        ImportModel importModel = (ImportModel) model;

        // assert
        assertNull("Class name should be null when attribute is missing",
                importModel.getClassName());
    }

    @Test
    public void buildCurrentModel_returnsDifferentInstances_onRepeatedCalls() {
        // arrange
        TestableImportAction action = new TestableImportAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "X");
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // act
        Model first = action.publicBuildCurrentModel(ctx, "import", attrs);
        Model second = action.publicBuildCurrentModel(ctx, "import", attrs);

        // assert
        assertNotSame("Each call must create a fresh ImportModel instance", first, second);
    }

    /* --------------------------------------------------------------------- *
     *  Edge‑case / pre‑condition tests
     * --------------------------------------------------------------------- */

    @Test
    public void validPreconditions_returnsTrue_whenClassAttributePresent() {
        // arrange
        TestableImportAction action = new TestableImportAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "some.Class");
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // act
        boolean ok = action.publicValidPreconditions(ctx, "import", attrs);

        // assert
        assertTrue("Preconditions should be satisfied when class attribute exists", ok);
    }

    @Test
    public void validPreconditions_returnsFalse_whenClassAttributeMissing() {
        // arrange
        TestableImportAction action = new TestableImportAction();
        AttributesImpl attrs = new AttributesImpl(); // empty
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // act
        boolean ok = action.publicValidPreconditions(ctx, "import", attrs);

        // assert
        assertFalse("Preconditions must fail when class attribute is absent", ok);
    }

    @Test
    public void validPreconditions_returnsTrue_whenClassAttributeEmptyString() {
        // Some implementations treat an empty value as a valid string; the
        // original Logback validator treats it as *present*, therefore we
        // expect true.
        TestableImportAction action = new TestableImportAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "");
        SaxEventInterpretationContext ctx = createInterpretationContext();

        boolean ok = action.publicValidPreconditions(ctx, "import", attrs);
        assertTrue("Empty class attribute should still satisfy pre‑conditions", ok);
    }

    /* --------------------------------------------------------------------- *
     *  Defensive / null handling tests
     * --------------------------------------------------------------------- */

    @Test
    public void buildCurrentModel_handlesNullAttributesGracefully() {
        TestableImportAction action = new TestableImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // The method expects a non‑null Attributes, but the implementation
        // calls getValue on it; passing null would cause NPE. Therefore we
        // verify that the method throws NPE rather than swallowing it.
        try {
            action.publicBuildCurrentModel(ctx, "import", null);
            fail("Expected NullPointerException when Attributes is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    @Test
    public void validPreconditions_handlesNullAttributesGracefully() {
        TestableImportAction action = new TestableImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // According to PreconditionValidator's contract, a missing attribute
        // collection should be considered invalid (i.e., return false) rather
        // than throwing NPE.
        boolean ok = action.publicValidPreconditions(ctx, "import", null);
        assertFalse("Null Attributes should make pre‑conditions invalid", ok);
    }
}
