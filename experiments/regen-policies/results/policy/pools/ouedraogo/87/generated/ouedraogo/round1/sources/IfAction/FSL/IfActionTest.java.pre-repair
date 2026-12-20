package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link IfAction}.
 *
 * The tests exercise the two protected members:
 *
 * <ul>
 *   <li>{@code validPreconditions(..)} – verifies that the {@code condition}
 *   attribute is required and that the method returns {@code true} only when the
 *   attribute is present.</li>
 *   <li>{@code buildCurrentModel(..)} – verifies that an {@link IfModel} is
 *   created and that its {@code condition} property is set according to the
 *   supplied {@link org.xml.sax.Attributes}.</li>
 * </ul>
 *
 * Because the methods are {@code protected}, a small concrete subclass
 * {@code TestableIfAction} is used to expose them as {@code public} helpers.
 * No mocking frameworks are used; only real objects from the public API are
 * instantiated (e.g. {@link AttributesImpl} for {@code Attributes} and a
 * minimal {@code DummyContext} for {@code Context}).
 */
public class IfActionTest {

    /**
     * Minimal {@code Context} implementation required only to satisfy the
     * constructor of {@link SaxEventInterpretationContext}.  All methods are
     * no‑ops because the tests never query the context.
     */
    private static class DummyContext implements ch.qos.logback.core.Context {
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addJoranInfo(String msg) {}
        @Override public void addJoranInfo(String msg, Throwable ex) {}
        @Override public void addJoranWarn(String msg) {}
        @Override public void addJoranWarn(String msg, Throwable ex) {}
        @Override public void addJoranError(String msg) {}
        @Override public void addJoranError(String msg, Throwable ex) {}
        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
        @Override public void setStatusManager(ch.qos.logback.core.status.StatusManager sm) {}
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public java.util.Map<String, Object> getObjectMap() { return null; }
        @Override public void reset() {}
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void deregister(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public java.util.List<ch.qos.logback.core.spi.LifeCycle> getLifeCycleList() { return null; }
        @Override public void addListener(ch.qos.logback.core.spi.ContextListener listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.ContextListener listener) {}
        @Override public java.util.List<ch.qos.logback.core.spi.ContextListener> getCopyOfListenerList() { return null; }
        @Override public void addTurboFilter(ch.qos.logback.core.filter.TurboFilter turboFilter) {}
        @Override public void removeTurboFilter(ch.qos.logback.core.filter.TurboFilter turboFilter) {}
        @Override public java.util.List<ch.qos.logback.core.filter.TurboFilter> getTurboFilterListCopy() { return null; }
        @Override public void fireOnResetEvent() {}
        @Override public void fireOnStartEvent() {}
        @Override public void fireOnStopEvent() {}
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
        @Override public void setEvaluationExceptionHandler(ch.qos.logback.core.spi.EvaluationExceptionHandler handler) {}
        @Override public ch.qos.logback.core.spi.EvaluationExceptionHandler getEvaluationExceptionHandler() { return null; }
        @Override public void setMaximumCallerDataDepth(int depth) {}
        @Override public int getMaximumCallerDataDepth() { return 0; }
        @Override public void setFrameworkPackages(String[] packages) {}
        @Override public String[] getFrameworkPackages() { return new String[0]; }
        @Override public void setProperty(String key, String value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public void putObject(String key, Object value, boolean inherit) {}
        @Override public Object getObject(String key, boolean inherit) { return null; }
        @Override public void addListener(ch.qos.logback.core.spi.ContextListener listener, boolean notify) {}
        @Override public void removeListener(ch.qos.logback.core.spi.ContextListener listener, boolean notify) {}
        @Override public void fireOnResetEvent(boolean notify) {}
        @Override public void fireOnStartEvent(boolean notify) {}
        @Override public void fireOnStopEvent(boolean notify) {}
    }

    /**
     * Helper subclass that makes the two protected methods of {@link IfAction}
     * publicly accessible for testing.
     */
    private static class TestableIfAction extends IfAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                               String name,
                                               AttributesImpl attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                           String name,
                                           AttributesImpl attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Creates a {@link SaxEventInterpretationContext} with a dummy {@code Context}
     * and a {@code null} {@link SaxEventInterpreter}.  The interpreter is not
     * required for the methods under test.
     */
    private SaxEventInterpretationContext newInterpretationContext() {
        return new SaxEventInterpretationContext(new DummyContext(), null);
    }

    // -----------------------------------------------------------------------
    // validPreconditions tests
    // -----------------------------------------------------------------------

    @Test
    public void validPreconditions_returnsTrueWhenConditionAttributeIsPresent() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ic = newInterpretationContext();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", "true");

        // Act
        boolean result = action.callValidPreconditions(ic, "if", attrs);

        // Assert
        assertTrue("validPreconditions should be true when 'condition' attribute is supplied", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenConditionAttributeIsMissing() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ic = newInterpretationContext();
        AttributesImpl attrs = new AttributesImpl(); // no attributes added

        // Act
        boolean result = action.callValidPreconditions(ic, "if", attrs);

        // Assert
        assertFalse("validPreconditions should be false when 'condition' attribute is missing", result);
    }

    @Test
    public void validPreconditions_handlesEmptyConditionValue() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ic = newInterpretationContext();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", ""); // empty string

        // Act
        boolean result = action.callValidPreconditions(ic, "if", attrs);

        // Assert
        // An empty value is still a present attribute, therefore the validator
        // should consider the pre‑condition valid.
        assertTrue("validPreconditions should be true when 'condition' attribute is present even if empty", result);
    }

    // -----------------------------------------------------------------------
    // buildCurrentModel tests
    // -----------------------------------------------------------------------

    @Test
    public void buildCurrentModel_returnsIfModelInstance() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ic = newInterpretationContext();
        AttributesImpl attrs = new AttributesImpl();

        // Act
        Model model = action.callBuildCurrentModel(ic, "if", attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of IfModel", model instanceof IfModel);
    }

    @Test
    public void buildCurrentModel_setsConditionFromAttributes() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ic = newInterpretationContext();
        AttributesImpl attrs = new AttributesImpl();
        String expectedCondition = "level == DEBUG";
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", expectedCondition);

        // Act
        Model model = action.callBuildCurrentModel(ic, "if", attrs);
        assertTrue("Returned model must be an IfModel", model instanceof IfModel);
        IfModel ifModel = (IfModel) model;

        // Assert
        assertEquals("Condition should be copied from the attribute",
                     expectedCondition,
                     ifModel.getCondition());
    }

    @Test
    public void buildCurrentModel_setsNullConditionWhenAttributeMissing() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ic = newInterpretationContext();
        AttributesImpl attrs = new AttributesImpl(); // no condition attribute

        // Act
        Model model = action.callBuildCurrentModel(ic, "if", attrs);
        assertTrue("Returned model must be an IfModel", model instanceof IfModel);
        IfModel ifModel = (IfModel) model;

        // Assert
        assertNull("Condition should be null when attribute is missing", ifModel.getCondition());
    }

    @Test
    public void buildCurrentModel_handlesEmptyConditionString() {
        // Arrange
        TestableIfAction action = new TestableIfAction();
        SaxEventInterpretationContext ic = newInterpretationContext();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", IfAction.CONDITION_ATTRIBUTE, "CDATA", "");

        // Act
        Model model = action.callBuildCurrentModel(ic, "if", attrs);
        assertTrue(model instanceof IfModel);
        IfModel ifModel = (IfModel) model;

        // Assert
        assertEquals("Condition should be the empty string when attribute value is empty",
                     "",
                     ifModel.getCondition());
    }
}
