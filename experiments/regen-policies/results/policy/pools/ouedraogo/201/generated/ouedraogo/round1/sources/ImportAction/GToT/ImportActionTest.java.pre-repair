package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ImportAction}.
 *
 * The suite validates:
 *   1. The public (inherited) contract of {@code BaseModelAction} – not directly
 *      exercised here because {@code ImportAction} does not override those methods.
 *   2. The two protected methods introduced/overridden by {@code ImportAction}:
 *        • {@code validPreconditions(...)}
 *        • {@code buildCurrentModel(...)}
 *
 * Because the methods are protected we expose them through a tiny concrete
 * subclass {@link TestableImportAction}.  All objects are created via real
 * constructors – no Mockito or other mocking frameworks are used, complying
 * with the restriction in the task description.
 */
public class ImportActionTest {

    /* --------------------------------------------------------------------- */
    /*  Helper / Stub classes                                               */
    /* --------------------------------------------------------------------- */

    /**
     * Minimal {@link Context} implementation – only the methods required by
     * {@link SaxEventInterpretationContext} are supplied.  The implementation
     * does nothing; it merely satisfies the type system.
     */
    private static class DummyContext implements Context {
        @Override public void setName(String name) {}
        @Override public String getName() { return null; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return false; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public StatusManager getStatusManager() { return null; }
    }

    /**
     * Concrete subclass exposing the protected methods of {@link ImportAction}
     * for testing purposes.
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

    /* --------------------------------------------------------------------- */
    /*  Factory methods                                                     */
    /* --------------------------------------------------------------------- */

    private SaxEventInterpretationContext newInterpretationContext() {
        // Both arguments may be null – they are not used by the methods under test.
        return new SaxEventInterpretationContext(new DummyContext(), null);
    }

    private Attributes attributesWithClass(String className) {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", className);
        return attrs;
    }

    private Attributes emptyAttributes() {
        return new AttributesImpl(); // no attributes at all
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for validPreconditions(...)                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void validPreconditions_returnsTrueWhenClassAttributeIsPresent() {
        TestableImportAction action = new TestableImportAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();
        Attributes attrs = attributesWithClass("com.example.MyConfig");

        boolean result = action.callValidPreconditions(ctx, "import", attrs);
        assertTrue("Preconditions should be satisfied when a non‑empty class attribute is supplied", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenClassAttributeIsMissing() {
        TestableImportAction action = new TestableImportAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();
        Attributes attrs = emptyAttributes();

        boolean result = action.callValidPreconditions(ctx, "import", attrs);
        assertFalse("Preconditions should fail when the class attribute is absent", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenClassAttributeIsEmpty() {
        TestableImportAction action = new TestableImportAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();
        Attributes attrs = attributesWithClass(""); // empty value

        boolean result = action.callValidPreconditions(ctx, "import", attrs);
        assertFalse("Preconditions should fail when the class attribute is empty", result);
    }

    @Test(expected = NullPointerException.class)
    public void validPreconditions_throwsNPEWhenAttributesIsNull() {
        TestableImportAction action = new TestableImportAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // The method dereferences the Attributes argument; a NPE is the expected
        // behaviour for a null argument (defensive programming check).
        action.callValidPreconditions(ctx, "import", null);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for buildCurrentModel(...)                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void buildCurrentModel_returnsImportModelWithCorrectClassName() {
        TestableImportAction action = new TestableImportAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();
        String expectedClass = "com.example.AnotherConfig";
        Attributes attrs = attributesWithClass(expectedClass);

        Model model = action.callBuildCurrentModel(ctx, "import", attrs);

        assertTrue("Returned model should be an instance of ImportModel", model instanceof ImportModel);
        ImportModel importModel = (ImportModel) model;
        assertEquals("Class name stored in ImportModel must match the attribute value",
                     expectedClass, importModel.getClassName());
    }

    @Test
    public void buildCurrentModel_classNameIsNullWhenAttributeIsMissing() {
        TestableImportAction action = new TestableImportAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();
        Attributes attrs = emptyAttributes(); // no CLASS_ATTRIBUTE

        Model model = action.callBuildCurrentModel(ctx, "import", attrs);
        assertTrue(model instanceof ImportModel);
        ImportModel importModel = (ImportModel) model;

        // According to the implementation, getValue returns null → setClassName(null)
        assertNull("Class name should be null when the attribute is missing", importModel.getClassName());
    }

    @Test(expected = NullPointerException.class)
    public void buildCurrentModel_throwsNPEWhenAttributesIsNull() {
        TestableImportAction action = new TestableImportAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // The implementation calls attributes.getValue(..) → NPE expected.
        action.callBuildCurrentModel(ctx, "import", null);
    }

    /* --------------------------------------------------------------------- */
    /*  Additional sanity checks (not strictly required but useful)        */
    /* --------------------------------------------------------------------- */

    @Test
    public void buildCurrentModel_returnsDistinctInstancesOnEachCall() {
        TestableImportAction action = new TestableImportAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();
        Attributes attrs = attributesWithClass("A");

        Model first = action.callBuildCurrentModel(ctx, "import", attrs);
        Model second = action.callBuildCurrentModel(ctx, "import", attrs);

        assertNotSame("Each invocation must create a fresh ImportModel instance", first, second);
    }
}
