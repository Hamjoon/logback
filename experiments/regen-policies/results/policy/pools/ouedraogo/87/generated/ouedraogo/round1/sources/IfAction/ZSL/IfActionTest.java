package ch.qos.logback.core.joran.conditional;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class IfActionTest {

    /**
     * Helper subclass that makes the protected methods of {@link IfAction}
     * publicly accessible for testing.
     */
    private static class TestableIfAction extends IfAction {
        public Model exposeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                            String name,
                                            Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }

        public boolean exposeValidPreconditions(SaxEventInterpretationContext ctx,
                                                String name,
                                                Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    /**
     * A minimal {@link Context} implementation required only to satisfy the
     * {@link SaxEventInterpretationContext} constructor.  The real Logback
     * implementation is {@code ch.qos.logback.classic.LoggerContext}, but we
     * avoid pulling that dependency and provide a no‑op stub.
     */
    private static class NoOpContext implements Context {
        @Override public String getName() { return "NoOpContext"; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void reset() {}
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
        @Override public StatusManager getStatusManager() { return null; }
        @Override public void setStatusManager(StatusManager statusManager) {}
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return this; }
        @Override public void addListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void addInfo(String msg, Object... args) {}
        @Override public void addWarn(String msg, Object... args) {}
        @Override public void addError(String msg, Object... args) {}
    }

    /**
     * A minimal {@link SaxEventInterpreter} implementation – the interpreter is
     * not used by the methods under test, so an empty stub is sufficient.
     */
    private static class NoOpSaxEventInterpreter implements SaxEventInterpreter {
        @Override public void addModel(Model model) {}
        @Override public void addModelToParent(Model model) {}
        @Override public void addModelToParentIfSupported(Model model) {}
        @Override public void addError(String msg) {}
        @Override public void addInfo(String msg) {}
        @Override public void addWarn(String msg) {}
        @Override public void addStatus(Status status) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    private SaxEventInterpretationContext createContext() {
        return new SaxEventInterpretationContext(new NoOpContext(), new NoOpSaxEventInterpreter());
    }

    @Test
    public void validPreconditions_returnsTrueWhenConditionAttributePresent() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = createContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", "someCondition");

        // Act
        boolean result = action.exposeValidPreconditions(ctx, "if", attrs);

        // Assert
        assertTrue("Preconditions should be valid when 'condition' attribute is present", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenConditionAttributeMissing() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = createContext();

        AttributesImpl attrs = new AttributesImpl(); // no attributes added

        // Act
        boolean result = action.exposeValidPreconditions(ctx, "if", attrs);

        // Assert
        assertFalse("Preconditions should be invalid when 'condition' attribute is missing", result);
    }

    @Test
    public void buildCurrentModel_createsIfModelWithConditionSet() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = createContext();

        String expectedCondition = "env == 'prod'";
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", expectedCondition);

        // Act
        Model model = action.exposeBuildCurrentModel(ctx, "if", attrs);

        // Assert
        assertNotNull("Model returned by buildCurrentModel must not be null", model);
        assertThat("Model should be an instance of IfModel", model, instanceOf(IfModel.class));

        IfModel ifModel = (IfModel) model;
        assertEquals("Condition should be copied from attribute", expectedCondition, ifModel.getCondition());

        // The other fields of Model are untouched; we verify default behaviour
        assertFalse("New IfModel should not be marked as skipped", ifModel.isSkipped());
        assertTrue("New IfModel should be unhandled", ifModel.isUnhandled());
        assertFalse("New IfModel should not be marked as handled", ifModel.isHandled());
    }

    @Test
    public void buildCurrentModel_handlesNullConditionGracefully() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ctx = createContext();

        AttributesImpl attrs = new AttributesImpl(); // no condition attribute

        // Act
        Model model = action.exposeBuildCurrentModel(ctx, "if", attrs);

        // Assert
        assertNotNull("Model must not be null even when condition attribute is missing", model);
        assertTrue("Model should be an IfModel even without condition", model instanceof IfModel);
        IfModel ifModel = (IfModel) model;
        assertNull("Condition should be null when attribute is absent", ifModel.getCondition());
    }
}
