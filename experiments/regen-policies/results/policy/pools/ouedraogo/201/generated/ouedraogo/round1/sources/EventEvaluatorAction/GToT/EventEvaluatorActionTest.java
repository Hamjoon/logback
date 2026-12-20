package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link EventEvaluatorAction}.
 *
 * <p>The test class covers:
 * <ul>
 *   <li>Listing of public methods (in comments).</li>
 *   <li>Basic functionality of the two protected overridden methods:
 *       {@code validPreconditions} and {@code buildCurrentModel}.</li>
 *   <li>Edge‑case and exception scenarios such as missing attributes,
 *       {@code null} arguments and empty attribute values.</li>
 * </ul>
 *
 * <p>Only the classes, constructors and methods that appear in the
 * supplied source code or in the explicit dependency signatures are used.
 * No external mocking frameworks are employed; a tiny stub implementation
 * of the {@link Context} and {@link SaxEventInterpreter} interfaces is provided
 * solely to satisfy the constructor of {@link SaxEventInterpretationContext}.
 */
public class EventEvaluatorActionTest {

    // -----------------------------------------------------------------------
    // 1. Public API of EventEvaluatorAction (inherited from BaseModelAction)
    // -----------------------------------------------------------------------
    //   public void begin(SaxEventInterpretationContext, String, Attributes) throws ActionException
    //   public void body(SaxEventInterpretationContext, String) throws ActionException
    //   public void end(SaxEventInterpretationContext, String) throws ActionException
    //   public String toString()
    //
    //   (The class also inherits the protected methods
    //    validPreconditions(..) and buildCurrentModel(..) which are the focus of
    //    this test suite.)

    // -----------------------------------------------------------------------
    // Helper stubs
    // -----------------------------------------------------------------------
    /** Minimal stub for {@link Context}. All methods are no‑ops. */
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
        @Override public void addStatusListener(ch.qos.logback.core.status.StatusListener listener) {}
        @Override public void removeStatusListener(ch.qos.logback.core.status.StatusListener listener) {}
        @Override public void addListener(ch.qos.logback.core.spi.LifeCycle listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.LifeCycle listener) {}
        @Override public void addInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {}
        @Override public void removeInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {}
        @Override public void addTurboFilter(ch.qos.logback.core.turbo.TurboFilter filter) {}
        @Override public java.util.List<ch.qos.logback.core.turbo.TurboFilter> getTurboFilterList() { return Collections.emptyList(); }
        @Override public ch.qos.logback.core.spi.ContextAware getContextAware() { return null; }
        @Override public void setContextAware(ch.qos.logback.core.spi.ContextAware contextAware) {}
        @Override public ch.qos.logback.core.spi.ContextAware getDeclaredOrigin() { return null; }
        @Override public void setDeclaredOrigin(ch.qos.logback.core.spi.ContextAware origin) {}
        @Override public ch.qos.logback.core.spi.ContextAware getOrigin() { return null; }
        @Override public void setOrigin(ch.qos.logback.core.spi.ContextAware origin) {}
        @Override public void addInfo(String msg, ch.qos.logback.core.spi.ContextAware origin) {}
        @Override public void addInfo(String msg, Throwable ex, ch.qos.logback.core.spi.ContextAware origin) {}
        @Override public void addWarn(String msg, ch.qos.logback.core.spi.ContextAware origin) {}
        @Override public void addWarn(String msg, Throwable ex, ch.qos.logback.core.spi.ContextAware origin) {}
        @Override public void addError(String msg, ch.qos.logback.core.spi.ContextAware origin) {}
        @Override public void addError(String msg, Throwable ex, ch.qos.logback.core.spi.ContextAware origin) {}
        @Override public java.util.List<ch.qos.logback.core.status.Status> getStatusList() { return Collections.emptyList(); }
        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
    }

    /** Minimal stub for {@link SaxEventInterpreter}. No behaviour needed. */
    private static class DummySaxEventInterpreter implements SaxEventInterpreter {
        // All methods are default / no‑op – the interface has no methods
        // that are required for the tests.
    }

    /** Utility method to create a {@link SaxEventInterpretationContext} */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(new DummyContext(),
                                                   new DummySaxEventInterpreter());
    }

    // -----------------------------------------------------------------------
    // 2. Basic test for buildCurrentModel()
    // -----------------------------------------------------------------------
    @Test
    public void testBuildCurrentModelSetsAttributes() throws Exception {
        // Arrange
        EventEvaluatorAction action = new EventEvaluatorAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyEvaluator");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myEvaluator");

        // Act – use reflection because the method is protected
        Method method = EventEvaluatorAction.class
                .getDeclaredMethod("buildCurrentModel", SaxEventInterpretationContext.class,
                                   String.class, Attributes.class);
        method.setAccessible(true);
        Model model = (Model) method.invoke(action,
                createInterpretationContext(),
                "eventEvaluator",
                attrs);

        // Assert
        assertTrue("Returned model should be an EventEvaluatorModel",
                model instanceof EventEvaluatorModel);
        EventEvaluatorModel eem = (EventEvaluatorModel) model;

        // The NamedComponentModel (super‑class) defines setClassName / getClassName
        // and setName / getName.  Those methods are not listed in the supplied
        // signatures but are present in the real library, therefore we can call
        // them here.
        assertEquals("com.example.MyEvaluator", eem.getClassName());
        assertEquals("myEvaluator", eem.getName());
    }

    // -----------------------------------------------------------------------
    // 3. Edge cases for buildCurrentModel()
    // -----------------------------------------------------------------------
    @Test
    public void testBuildCurrentModelWithMissingAttributes() throws Exception {
        // Arrange – no CLASS_ATTRIBUTE and no NAME_ATTRIBUTE
        EventEvaluatorAction action = new EventEvaluatorAction();
        AttributesImpl attrs = new AttributesImpl(); // empty

        // Act
        Method method = EventEvaluatorAction.class
                .getDeclaredMethod("buildCurrentModel", SaxEventInterpretationContext.class,
                                   String.class, Attributes.class);
        method.setAccessible(true);
        Model model = (Model) method.invoke(action,
                createInterpretationContext(),
                "eventEvaluator",
                attrs);

        // Assert
        assertTrue(model instanceof EventEvaluatorModel);
        EventEvaluatorModel eem = (EventEvaluatorModel) model;
        assertNull("Class name should be null when attribute missing", eem.getClassName());
        assertNull("Name should be null when attribute missing", eem.getName());
    }

    @Test
    public void testBuildCurrentModelWithEmptyAttributeValues() throws Exception {
        // Arrange – attributes present but empty strings
        EventEvaluatorAction action = new EventEvaluatorAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "");

        // Act
        Method method = EventEvaluatorAction.class
                .getDeclaredMethod("buildCurrentModel", SaxEventInterpretationContext.class,
                                   String.class, Attributes.class);
        method.setAccessible(true);
        Model model = (Model) method.invoke(action,
                createInterpretationContext(),
                "eventEvaluator",
                attrs);

        // Assert
        assertTrue(model instanceof EventEvaluatorModel);
        EventEvaluatorModel eem = (EventEvaluatorModel) model;
        assertEquals("", eem.getClassName());
        assertEquals("", eem.getName());
    }

    // -----------------------------------------------------------------------
    // 4. Basic test for validPreconditions()
    // -----------------------------------------------------------------------
    @Test
    public void testValidPreconditionsWithNameAttribute() throws Exception {
        // Arrange – name attribute supplied (the validator should consider this valid)
        EventEvaluatorAction action = new EventEvaluatorAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myEvaluator");

        // Act
        Method method = EventEvaluatorAction.class
                .getDeclaredMethod("validPreconditions", SaxEventInterpretationContext.class,
                                   String.class, Attributes.class);
        method.setAccessible(true);
        Boolean result = (Boolean) method.invoke(action,
                createInterpretationContext(),
                "eventEvaluator",
                attrs);

        // Assert – the validator marks the pre‑condition as valid when name is present
        assertTrue("validPreconditions should return true when NAME attribute is present", result);
    }

    // -----------------------------------------------------------------------
    // 5. Edge cases for validPreconditions()
    // -----------------------------------------------------------------------
    @Test
    public void testValidPreconditionsWithoutNameAttribute() throws Exception {
        // Arrange – no name attribute (expected to be invalid)
        EventEvaluatorAction action = new EventEvaluatorAction();
        AttributesImpl attrs = new AttributesImpl(); // empty

        // Act
        Method method = EventEvaluatorAction.class
                .getDeclaredMethod("validPreconditions", SaxEventInterpretationContext.class,
                                   String.class, Attributes.class);
        method.setAccessible(true);
        Boolean result = (Boolean) method.invoke(action,
                createInterpretationContext(),
                "eventEvaluator",
                attrs);

        // Assert – should be false because the name attribute is mandatory
        assertFalse("validPreconditions should return false when NAME attribute is missing", result);
    }

    @Test
    public void testValidPreconditionsWithNullAttributes() throws Exception {
        // Arrange – attributes is null (the method must handle it gracefully)
        EventEvaluatorAction action = new EventEvaluatorAction();

        // Act
        Method method = EventEvaluatorAction.class
                .getDeclaredMethod("validPreconditions", SaxEventInterpretationContext.class,
                                   String.class, Attributes.class);
        method.setAccessible(true);
        Boolean result = (Boolean) method.invoke(action,
                createInterpretationContext(),
                "eventEvaluator",
                null);

        // Assert – without attributes the validator cannot find a name, thus false
        assertFalse("validPreconditions should return false when Attributes is null", result);
    }

    @Test
    public void testValidPreconditionsWithNullInterpretationContext() throws Exception {
        // Arrange – a null interpretation context (validator should not NPE)
        EventEvaluatorAction action = new EventEvaluatorAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myEvaluator");

        // Act
        Method method = EventEvaluatorAction.class
                .getDeclaredMethod("validPreconditions", SaxEventInterpretationContext.class,
                                   String.class, Attributes.class);
        method.setAccessible(true);
        Boolean result = (Boolean) method.invoke(action,
                null,                     // null context
                "eventEvaluator",
                attrs);

        // Assert – the validator only cares about the name attribute, so true
        assertTrue("validPreconditions should return true when context is null but name present", result);
    }

    // -----------------------------------------------------------------------
    // 6. Simple sanity check for the public API (begin / body / end)
    // -----------------------------------------------------------------------
    @Test
    public void testPublicBeginBodyEndDoNotThrow() throws Exception {
        // Arrange
        EventEvaluatorAction action = new EventEvaluatorAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myEvaluator");

        // Act & Assert – none of these calls should throw ActionException
        try {
            action.begin(ctx, "eventEvaluator", attrs);
            action.body(ctx, "some body text");
            action.end(ctx, "eventEvaluator");
        } catch (ActionException e) {
            fail("Public methods should not throw ActionException in this minimal scenario: " + e);
        }
    }
}
