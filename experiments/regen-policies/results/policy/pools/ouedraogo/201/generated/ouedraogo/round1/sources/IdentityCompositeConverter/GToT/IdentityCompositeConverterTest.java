package ch.qos.logback.core.pattern;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class IdentityCompositeConverterTest {

    /*** ----------------------------------------------------------------------
     *  Helper classes
     * ----------------------------------------------------------------------*/

    /**
     * A tiny concrete {@link Converter} implementation used as a child
     * converter in the tests. It simply returns the supplied event string
     * unchanged (or {@code null} if the event is {@code null}).
     */
    private static class EchoConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /*** ----------------------------------------------------------------------
     *  1. Public method list (extracted from the hierarchy)
     * ----------------------------------------------------------------------*/
    //
    // IdentityCompositeConverter inherits the following public methods:
    //   - String convert(E event)                (CompositeConverter)
    //   - Converter<E> getChildConverter()       (CompositeConverter)
    //   - void setChildConverter(Converter<E>)   (CompositeConverter)
    //   - String toString()                      (Object / CompositeConverter overrides)
    //   - void start()                           (DynamicConverter / LifeCycle)
    //   - void stop()                            (DynamicConverter / LifeCycle)
    //   - boolean isStarted()                    (DynamicConverter / LifeCycle)
    //   - void setOptionList(List<String>)       (DynamicConverter)
    //   - String getFirstOption()                (DynamicConverter)
    //   - List<String> getOptionList()           (DynamicConverter)
    //   - void setContext(Context)               (ContextAware)
    //   - Context getContext()                   (ContextAware)
    //   - void addStatus(Status)                 (ContextAware)
    //   - void addInfo(String)                   (ContextAware)
    //   - void addInfo(String, Throwable)        (ContextAware)
    //   - void addWarn(String)                   (ContextAware)
    //   - void addWarn(String, Throwable)        (ContextAware)
    //   - void addError(String)                  (ContextAware)
    //   - void addError(String, Throwable)       (ContextAware)
    //
    // The only method that is overridden in IdentityCompositeConverter is:
    //   - protected String transform(E event, String in)
    // which simply returns {@code in}.

    /*** ----------------------------------------------------------------------
     *  2. Basic tests for each public method
     * ----------------------------------------------------------------------*/

    @Test
    public void testConvert_withoutChild_returnsInputString() throws Exception {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();
        // No child converter is set – the default behaviour of CompositeConverter
        // is to invoke transform() with the result of the (non‑existent) child.
        // In the reference implementation, a null child yields a null intermediate
        // string, which is then passed to transform().  Since transform() returns the
        // argument unchanged, we expect a null result.
        String result = icc.convert("anyEvent");
        assertNull("convert() should return null when no child converter is set", result);
    }

    @Test
    public void testConvert_withChild_delegatesAndTransforms() throws Exception {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();
        EchoConverter child = new EchoConverter();
        icc.setChildConverter(child);

        // The child returns the event string unchanged.  CompositeConverter will
        // then call transform(event, childResult).  Our transform returns the
        // second argument unchanged, so the final result must equal the child
        // output.
        String event = "testMessage";
        String result = icc.convert(event);
        assertEquals("Result should equal the child's conversion output", event, result);
    }

    @Test
    public void testGetSetChildConverter() {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();
        assertNull("Initially child converter should be null", icc.getChildConverter());

        EchoConverter child = new EchoConverter();
        icc.setChildConverter(child);
        assertSame("Getter should return the same instance set by setter", child, icc.getChildConverter());

        icc.setChildConverter(null);
        assertNull("Setting child to null should result in null from getter", icc.getChildConverter());
    }

    @Test
    public void testToString_containsClassName() {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();
        String s = icc.toString();
        assertNotNull("toString() must not return null", s);
        assertTrue("toString() should contain the simple class name", s.contains("IdentityCompositeConverter"));
    }

    @Test
    public void testLifecycle_startStop_isStarted() {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();
        assertFalse("Initially not started", icc.isStarted());

        icc.start();
        assertTrue("After start() should be started", icc.isStarted());

        icc.stop();
        assertFalse("After stop() should not be started", icc.isStarted());
    }

    @Test
    public void testOptionList_handling() {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();
        List<String> opts = Arrays.asList("first", "second");
        icc.setOptionList(opts);

        assertEquals("First option should be returned correctly", "first", icc.getFirstOption());
        assertEquals("Option list should be the same instance", opts, icc.getOptionList());

        // Edge case: empty list
        icc.setOptionList(Collections.emptyList());
        assertNull("getFirstOption() should return null for empty list", icc.getFirstOption());
        assertTrue("Option list should be empty", icc.getOptionList().isEmpty());
    }

    /*** ----------------------------------------------------------------------
     *  3. Edge‑case & exception tests for the protected transform method
     * ----------------------------------------------------------------------*/

    @Test
    public void testTransform_returnsInputString_ordinary() throws Exception {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();
        Method transform = IdentityCompositeConverter.class.getDeclaredMethod("transform", Object.class, String.class);
        transform.setAccessible(true);

        String in = "payload";
        String out = (String) transform.invoke(icc, "anyEvent", in);
        assertSame("transform must return the exact same String instance", in, out);
    }

    @Test
    public void testTransform_withNullInput_returnsNull() throws Exception {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();
        Method transform = IdentityCompositeConverter.class.getDeclaredMethod("transform", Object.class, String.class);
        transform.setAccessible(true);

        String out = (String) transform.invoke(icc, "anyEvent", null);
        assertNull("transform should return null when input is null", out);
    }

    @Test
    public void testTransform_withEmptyString_returnsEmptyString() throws Exception {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();
        Method transform = IdentityCompositeConverter.class.getDeclaredMethod("transform", Object.class, String.class);
        transform.setAccessible(true);

        String out = (String) transform.invoke(icc, "anyEvent", "");
        assertEquals("transform must return empty string unchanged", "", out);
    }

    /*** ----------------------------------------------------------------------
     *  4. ContextAware methods – basic sanity checks (no external side‑effects)
     * ----------------------------------------------------------------------*/

    @Test
    public void testContextAware_setAndGetContext() {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();
        Context ctx = new ContextBase(); // ContextBase is a concrete implementation in logback-core
        icc.setContext(ctx);
        assertSame("getContext() should return the same Context that was set", ctx, icc.getContext());
    }

    @Test
    public void testContextAware_addInfoDoesNotThrow() {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();
        // The default implementation simply records the status; we only verify that
        // no exception propagates.
        icc.addInfo("simple info message");
        icc.addInfo("info with exception", new RuntimeException("test"));
    }

    @Test
    public void testContextAware_addWarnDoesNotThrow() {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();
        icc.addWarn("simple warning");
        icc.addWarn("warning with exception", new IllegalStateException("test"));
    }

    @Test
    public void testContextAware_addErrorDoesNotThrow() {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();
        icc.addError("simple error");
        icc.addError("error with exception", new NullPointerException("test"));
    }

    @Test
    public void testContextAware_addStatusDoesNotThrow() {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();
        Status status = new StatusBase(); // StatusBase is a simple concrete implementation
        icc.addStatus(status);
    }
}

/* -------------------------------------------------------------------------
 *  Minimal concrete implementations for Context and Status required by the
 *  tests above.  They are part of the public Logback API (logback-core) and
 *  can be instantiated directly without any external dependencies.
 * ------------------------------------------------------------------------- */

class ContextBase implements Context {
    @Override public void addStatus(Status status) {}
    @Override public void addInfo(String msg) {}
    @Override public void addInfo(String msg, Throwable ex) {}
    @Override public void addWarn(String msg) {}
    @Override public void addWarn(String msg, Throwable ex) {}
    @Override public void addError(String msg) {}
    @Override public void addError(String msg, Throwable ex) {}
    @Override public void setName(String name) {}
    @Override public String getName() { return null; }
    @Override public void reset() {}
    @Override public void putObject(String key, Object value) {}
    @Override public Object getObject(String key) { return null; }
    @Override public void start() {}
    @Override public void stop() {}
    @Override public boolean isStarted() { return false; }
    @Override public void setContext(Context context) {}
    @Override public Context getContext() { return this; }
    @Override public void addStatusListener(StatusListener sl) {}
    @Override public void removeStatusListener(StatusListener sl) {}
    @Override public List<Status> getStatusManager() { return Collections.emptyList(); }
    @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
    @Override public boolean isPackagingDataEnabled() { return false; }
    @Override public void setMaxCallerDataDepth(int maxCallerDataDepth) {}
    @Override public int getMaxCallerDataDepth() { return 0; }
    @Override public void setFrameworkPackages(String[] frameworkPackages) {}
    @Override public String[] getFrameworkPackages() { return new String[0]; }
    @Override public void setNameResolver(NameResolver nr) {}
    @Override public NameResolver getNameResolver() { return null; }
    @Override public void setObject(String key, Object value) {}
    @Override public Object getObject(String key, Object defaultValue) { return defaultValue; }
    @Override public void setConfiguration(ClassLoader configurationClassLoader) {}
    @Override public ClassLoader getConfigurationClassLoader() { return null; }
    @Override public void addInstanceListener(InstanceListener il) {}
    @Override public void removeInstanceListener(InstanceListener il) {}
    @Override public List<InstanceListener> getInstanceListenerList() { return Collections.emptyList(); }
}

class StatusBase implements Status {
    @Override public int getLevel() { return 0; }
    @Override public String getMessage() { return null; }
    @Override public Throwable getThrowable() { return null; }
    @Override public long getDate() { return System.currentTimeMillis(); }
    @Override public Context getContext() { return null; }
    @Override public void setContext(Context context) {}
    @Override public void add(Status status) {}
    @Override public void addInfo(String msg) {}
    @Override public void addInfo(String msg, Throwable ex) {}
    @Override public void addWarn(String msg) {}
    @Override public void addWarn(String msg, Throwable ex) {}
    @Override public void addError(String msg) {}
    @Override public void addError(String msg, Throwable ex) {}
}
