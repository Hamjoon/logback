package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ImportAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>pre‑condition validation (class attribute present / absent)</li>
 *   <li>model construction (class name set correctly / left {@code null})</li>
 *   <li>behaviour of the protected methods via a small test‑helper subclass</li>
 * </ul>
 */
public class ImportActionTest {

    /** Minimal {@link Context} implementation – only the methods required by the
     *  super‑classes are needed for the test, all of them are no‑ops. */
    private static class SimpleContext extends Context {
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public boolean isStopped() { return false; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
    }

    /** Stub {@link SaxEventInterpreter}.  The {@code ImportAction} does not
     *  interact with it, therefore an empty implementation is sufficient. */
    private static class DummyInterpreter implements SaxEventInterpreter {
        // all methods are default/no‑op – the real interface has many methods,
        // but for compilation we only need to implement the ones that are
        // abstract.  Assuming it is a functional interface with a single method:
        @Override public void interpret(SaxEventInterpretationContext context) {}
    }

    /** Helper subclass exposing the protected methods of {@link ImportAction}
     *  so that they can be invoked directly from the test code. */
    private static class TestableImportAction extends ImportAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ic,
                                        String name,
                                        AttributesImpl attrs) {
            return super.validPreconditions(ic, name, attrs);
        }

        Model callBuildCurrentModel(SaxEventInterpretationContext ic,
                                    String name,
                                    AttributesImpl attrs) {
            return super.buildCurrentModel(ic, name, attrs);
        }
    }

    private TestableImportAction action;
    private SaxEventInterpretationContext interpretationContext;

    @Before
    public void setUp() {
        action = new TestableImportAction();
        // The context and interpreter are not used by the methods under test,
        // but they must be non‑null for the constructor.
        Context ctx = new SimpleContext();
        SaxEventInterpreter interpreter = new DummyInterpreter();
        interpretationContext = new SaxEventInterpretationContext(ctx, interpreter);
    }

    /** --------------------------------------------------------------------
     *  validPreconditions – class attribute present
     *  -------------------------------------------------------------------- */
    @Test
    public void validPreconditions_WithClassAttribute_ReturnsTrue() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyConfig");

        boolean result = action.callValidPreconditions(interpretationContext,
                                                       "import",
                                                       attrs);
        assertTrue("Pre‑conditions should be valid when CLASS attribute is supplied", result);
    }

    /** --------------------------------------------------------------------
     *  validPreconditions – class attribute missing
     *  -------------------------------------------------------------------- */
    @Test
    public void validPreconditions_WithoutClassAttribute_ReturnsFalse() {
        AttributesImpl attrs = new AttributesImpl(); // empty – no CLASS attribute

        boolean result = action.callValidPreconditions(interpretationContext,
                                                       "import",
                                                       attrs);
        assertFalse("Pre‑conditions should be invalid when CLASS attribute is missing", result);
    }

    /** --------------------------------------------------------------------
     *  buildCurrentModel – class attribute supplied
     *  -------------------------------------------------------------------- */
    @Test
    public void buildCurrentModel_WithClassAttribute_SetsClassName() {
        String expectedClass = "org.example.Config";
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", expectedClass);

        Model model = action.callBuildCurrentModel(interpretationContext,
                                                   "import",
                                                   attrs);

        assertNotNull("Model must not be null", model);
        assertTrue("Model should be an instance of ImportModel", model instanceof ImportModel);
        ImportModel importModel = (ImportModel) model;
        assertEquals("Class name must be copied from the attribute",
                     expectedClass,
                     importModel.getClassName());
    }

    /** --------------------------------------------------------------------
     *  buildCurrentModel – class attribute absent
     *  -------------------------------------------------------------------- */
    @Test
    public void buildCurrentModel_WithoutClassAttribute_ClassNameIsNull() {
        AttributesImpl attrs = new AttributesImpl(); // no CLASS attribute

        Model model = action.callBuildCurrentModel(interpretationContext,
                                                   "import",
                                                   attrs);

        assertNotNull("Model must not be null", model);
        assertTrue("Model should be an instance of ImportModel", model instanceof ImportModel);
        ImportModel importModel = (ImportModel) model;
        assertNull("Class name should be null when attribute is missing",
                   importModel.getClassName());
    }

    /** --------------------------------------------------------------------
     *  Integration style test – using the public {@code begin} method.
     *  This ensures that the action correctly pushes the created model onto
     *  the interpretation context stack when pre‑conditions are satisfied.
     *  -------------------------------------------------------------------- */
    @Test
    public void begin_PushesImportModelWhenPreconditionsPass() throws ActionException {
        // Prepare attributes with a valid CLASS attribute.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "my.pkg.SomeClass");

        // Ensure the model stack is empty before the call.
        assertTrue("Stack should start empty", interpretationContext.isModelStackEmpty());

        // Call the public API.
        action.begin(interpretationContext, "import", attrs);

        // After a successful begin, the stack must contain exactly one model.
        assertFalse("Stack should contain a model after begin()", interpretationContext.isModelStackEmpty());
        Model top = interpretationContext.peekModel();
        assertTrue("Top model must be an ImportModel", top instanceof ImportModel);
        assertEquals("Class name must have been set by the action",
                     "my.pkg.SomeClass",
                     ((ImportModel) top).getClassName());

        // Clean up for completeness.
        interpretationContext.popModel();
        assertTrue("Stack should be empty after pop", interpretationContext.isModelStackEmpty());
    }

    /** --------------------------------------------------------------------
     *  Integration style test – begin should throw when pre‑conditions fail.
     *  -------------------------------------------------------------------- */
    @Test(expected = ActionException.class)
    public void begin_ThrowsWhenPreconditionsFail() throws ActionException {
        // No CLASS attribute – pre‑condition is false.
        AttributesImpl attrs = new AttributesImpl();

        // The BaseModelAction.begin implementation (inherited) should raise
        // an ActionException because validPreconditions returns false.
        action.begin(interpretationContext, "import", attrs);
    }
}
