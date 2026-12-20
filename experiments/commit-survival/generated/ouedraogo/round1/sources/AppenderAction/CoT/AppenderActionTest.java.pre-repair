package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.spi.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class AppenderActionTest {

    /** --------------------------------------------------------------------
     *  Helper classes – very small stand‑ins for Logback interfaces that are
     *  required to instantiate a {@link SaxEventInterpretationContext}.
     *  -------------------------------------------------------------------- */
    private static class SimpleStatus implements Status {
        private final String message;

        SimpleStatus(String message) {
            this.message = message;
        }

        @Override public String getMessage() { return message; }
        @Override public int getLevel() { return 0; }
        @Override public long getTimeStamp() { return System.currentTimeMillis(); }
        @Override public Throwable getThrowable() { return null; }
        @Override public String getThreadName() { return Thread.currentThread().getName(); }
        @Override public String getCallerData() { return null; }
        @Override public StackTraceElement[] getCallerStackTraceElementArray() { return new StackTraceElement[0]; }
    }

    private static class SimpleStatusManager implements StatusManager {
        @Override public void add(Status status) { /* no‑op */ }
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
        @Override public boolean contains(Status status) { return false; }
    }

    /** Very small {@link Context} implementation – only the methods used by the
     *  classes under test are supplied. All other methods return harmless defaults.
     */
    private static class SimpleContext implements Context {
        private final StatusManager statusManager = new SimpleStatusManager();

        @Override public String getName() { return "testContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public Object getObject(String key) { return null; }
        @Override public Object putObject(String key, Object value) { return null; }
        @Override public void removeObject(String key) { /* no‑op */ }
        @Override public void addStatus(Status status) { /* no‑op */ }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public void reset() { /* no‑op */ }
        @Override public void start() { /* no‑op */ }
        @Override public void stop() { /* no‑op */ }
        @Override public boolean isStarted() { return true; }
    }

    /** --------------------------------------------------------------------
     *  Utility to invoke protected methods via reflection.
     *  -------------------------------------------------------------------- */
    private static Object invokeProtected(Object target, String methodName,
                                           Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    /** --------------------------------------------------------------------
     *  1. List of public methods of {@link AppenderAction}
     *
     *  The class itself does not declare any public methods, but it inherits
     *  the following public API from {@link BaseModelAction}:
     *
     *  - void begin(SaxEventInterpretationContext ic, String name, Attributes attributes) throws ActionException
     *  - void body(SaxEventInterpretationContext ic, String body) throws ActionException
     *  - void end(SaxEventInterpretationContext ic, String name) throws ActionException
     *  -------------------------------------------------------------------- */

    /** --------------------------------------------------------------------
     *  2. Basic test for the {@code begin} method.
     *  -------------------------------------------------------------------- */
    @Test
    public void testBeginCreatesAppenderModel() throws Exception {
        // Arrange
        AppenderAction action = new AppenderAction();
        SimpleContext context = new SimpleContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(context, null);

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "my.package.MyAppender");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myAppender");

        // Act
        action.begin(ic, "appender", attrs);

        // Assert – the model stack must contain an AppenderModel with the supplied values
        Model top = ic.peekModel();
        assertNotNull("Model stack should contain a model after begin()", top);
        assertTrue("Model should be an instance of AppenderModel", top instanceof AppenderModel);

        // Use reflection to read the values set by buildCurrentModel
        Method getClassName = top.getClass().getMethod("getClassName");
        Method getName = top.getClass().getMethod("getName");
        String className = (String) getClassName.invoke(top);
        String name = (String) getName.invoke(top);

        assertEquals("my.package.MyAppender", className);
        assertEquals("myAppender", name);
    }

    /** --------------------------------------------------------------------
     *  3. Basic test for the {@code body} method – the default implementation in
     *     {@link BaseModelAction} does nothing, therefore invoking it must not
     *     throw an exception.
     *  -------------------------------------------------------------------- */
    @Test
    public void testBodyDoesNotThrow() throws Exception {
        AppenderAction action = new AppenderAction();
        SimpleContext context = new SimpleContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(context, null);

        // No special setup required – just call the method
        action.body(ic, "some text");
        // If no exception is thrown the test passes
    }

    /** --------------------------------------------------------------------
     *  4. Basic test for the {@code end} method – after a successful {@code begin},
     *     the model should be popped from the stack.
     *  -------------------------------------------------------------------- */
    @Test
    public void testEndPopsModel() throws Exception {
        AppenderAction action = new AppenderAction();
        SimpleContext context = new SimpleContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(context, null);

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "my.package.MyAppender");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myAppender");

        action.begin(ic, "appender", attrs);
        assertFalse("Model stack must not be empty after begin()", ic.isModelStackEmpty());

        action.end(ic, "appender");
        assertTrue("Model stack must be empty after end()", ic.isModelStackEmpty());
    }

    /** --------------------------------------------------------------------
     *  5. Edge‑case tests for the protected {@code validPreconditions} method.
     *     The method is exercised via reflection.
     *  -------------------------------------------------------------------- */
    @Test
    public void testValidPreconditionsWhenAllAttributesPresent() throws Exception {
        AppenderAction action = new AppenderAction();
        SimpleContext context = new SimpleContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(context, null);

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "my.package.MyAppender");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myAppender");

        Boolean result = (Boolean) invokeProtected(action, "validPreconditions",
                new Class[]{SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class},
                ic, "appender", attrs);
        assertTrue("validPreconditions should return true when both attributes are present", result);
    }

    @Test
    public void testValidPreconditionsMissingClassAttribute() throws Exception {
        AppenderAction action = new AppenderAction();
        SimpleContext context = new SimpleContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(context, null);

        AttributesImpl attrs = new AttributesImpl();
        // Only name attribute is added
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myAppender");

        Boolean result = (Boolean) invokeProtected(action, "validPreconditions",
                new Class[]{SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class},
                ic, "appender", attrs);
        assertFalse("validPreconditions should return false when class attribute is missing", result);
    }

    @Test
    public void testValidPreconditionsMissingNameAttribute() throws Exception {
        AppenderAction action = new AppenderAction();
        SimpleContext context = new SimpleContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(context, null);

        AttributesImpl attrs = new AttributesImpl();
        // Only class attribute is added
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "my.package.MyAppender");

        Boolean result = (Boolean) invokeProtected(action, "validPreconditions",
                new Class[]{SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class},
                ic, "appender", attrs);
        assertFalse("validPreconditions should return false when name attribute is missing", result);
    }

    /** --------------------------------------------------------------------
     *  6. Edge‑case tests for the protected {@code buildCurrentModel} method.
     *     Again accessed via reflection.
     *  -------------------------------------------------------------------- */
    @Test
    public void testBuildCurrentModelSetsBothAttributes() throws Exception {
        AppenderAction action = new AppenderAction();
        SimpleContext context = new SimpleContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(context, null);

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "my.package.MyAppender");
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myAppender");

        Model model = (Model) invokeProtected(action, "buildCurrentModel",
                new Class[]{SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class},
                ic, "appender", attrs);

        assertNotNull("buildCurrentModel must return a non‑null model", model);
        assertTrue("Returned model must be an AppenderModel", model instanceof AppenderModel);

        // Verify that the attributes were stored
        Method getClassName = model.getClass().getMethod("getClassName");
        Method getName = model.getClass().getMethod("getName");
        assertEquals("my.package.MyAppender", getClassName.invoke(model));
        assertEquals("myAppender", getName.invoke(model));
    }

    @Test
    public void testBuildCurrentModelMissingClassAttribute() throws Exception {
        AppenderAction action = new AppenderAction();
        SimpleContext context = new SimpleContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(context, null);

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myAppender");

        Model model = (Model) invokeProtected(action, "buildCurrentModel",
                new Class[]{SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class},
                ic, "appender", attrs);

        assertNotNull(model);
        assertTrue(model instanceof AppenderModel);

        Method getClassName = model.getClass().getMethod("getClassName");
        assertNull("Class name should be null when CLASS_ATTRIBUTE is missing", getClassName.invoke(model));
    }

    @Test
    public void testBuildCurrentModelMissingNameAttribute() throws Exception {
        AppenderAction action = new AppenderAction();
        SimpleContext context = new SimpleContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(context, null);

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "my.package.MyAppender");

        Model model = (Model) invokeProtected(action, "buildCurrentModel",
                new Class[]{SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class},
                ic, "appender", attrs);

        assertNotNull(model);
        assertTrue(model instanceof AppenderModel);

        Method getName = model.getClass().getMethod("getName");
        assertNull("Name should be null when NAME_ATTRIBUTE is missing", getName.invoke(model));
    }
}
