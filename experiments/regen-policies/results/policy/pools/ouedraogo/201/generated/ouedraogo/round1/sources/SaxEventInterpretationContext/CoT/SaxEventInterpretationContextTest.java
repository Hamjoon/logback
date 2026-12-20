package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.spi.ScanException;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.*;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.ScanException;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class SaxEventInterpretationContextTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes used only by the tests                                 */
    /* --------------------------------------------------------------------- */

    /** Very small {@link Context} implementation that stores properties
     *  in a map and records statuses in a list. */
    private static class SimpleContext implements Context {

        private final Map<String, String> props = new HashMap<>();
        private final List<Status> statuses = new ArrayList<>();

        @Override public StatusManager getStatusManager() {
            return new StatusManager() {
                @Override public void add(Status status) { statuses.add(status); }
                @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
                @Override public void addInfo(String msg) { add(new SimpleStatus(msg, Status.INFO)); }
                @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(msg, Status.INFO, ex)); }
                @Override public void addWarn(String msg) { add(new SimpleStatus(msg, Status.WARN)); }
                @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(msg, Status.WARN, ex)); }
                @Override public void addError(String msg) { add(new SimpleStatus(msg, Status.ERROR)); }
                @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(msg, Status.ERROR, ex)); }
                @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
            };
        }

        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public String getProperty(String key) { return props.get(key); }
        @Override public void putProperty(String key, String value) { props.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(props); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }

        // -----------------------------------------------------------------
        // PropertyContainer default methods are fine; we only need the three
        // abstract ones which are already implemented above.
        // -----------------------------------------------------------------
        @Override public void addSubstitutionProperty(String key, String value) { /* no‑op */ }
    }

    /** Minimal {@link Status} implementation used by SimpleContext. */
    private static class SimpleStatus implements Status {
        private final String message;
        private final int level;
        private final Throwable throwable;

        SimpleStatus(String message, int level) {
            this(message, level, null);
        }

        SimpleStatus(String message, int level, Throwable throwable) {
            this.message = message;
            this.level = level;
            this.throwable = throwable;
        }

        @Override public String getMessage() { return message; }
        @Override public int getLevel() { return level; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public String getOrigin() { return "SimpleStatus"; }
    }

    /* --------------------------------------------------------------------- */
    /* 1.  List of public methods (extracted from the source)                */
    /* --------------------------------------------------------------------- */
    // public SaxEventInterpreter getSaxEventInterpreter()
    // public Model peekModel()
    // public void pushModel(Model m)
    // public boolean isModelStackEmpty()
    // public Model popModel()
    // public Stack<Model> getCopyOfModelStack()
    // public void addSubstitutionProperty(String key, String value)
    // public String getProperty(String key)
    // public Map<String,String> getCopyOfPropertyMap()
    // public String subst(String value)

    /* --------------------------------------------------------------------- */
    /* 2.  Basic test cases for each public method                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetSaxEventInterpreter_returnsConstructorArgument() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpreter interpreter = null; // we deliberately pass null – the class does not validate it
        SaxEventInterpretationContext sic = new SaxEventInterpretationContext(ctx, interpreter);
        assertNull(sic.getSaxEventInterpreter());
    }

    @Test
    public void testModelStackPushPeekPopAndEmptyChecks() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext sic = new SaxEventInterpretationContext(ctx, null);

        assertTrue("Stack should be empty initially", sic.isModelStackEmpty());
        assertNull("peekModel should return null on empty stack", sic.peekModel());

        Model m1 = new Model();
        sic.pushModel(m1);

        assertFalse("Stack should not be empty after push", sic.isModelStackEmpty());
        assertSame("peekModel should return the pushed model", m1, sic.peekModel());

        Model popped = sic.popModel();
        assertSame("popModel should return the same model that was pushed", m1, popped);
        assertTrue("Stack should be empty after pop", sic.isModelStackEmpty());
    }

    @Test
    public void testGetCopyOfModelStack_returnsIndependentCopy() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext sic = new SaxEventInterpretationContext(ctx, null);

        Model m1 = new Model();
        Model m2 = new Model();
        sic.pushModel(m1);
        sic.pushModel(m2);

        Stack<Model> copy = sic.getCopyOfModelStack();

        // The copy must contain the same elements in the same order
        assertEquals(2, copy.size());
        assertEquals(m1, copy.get(0));
        assertEquals(m2, copy.get(1));

        // Modifying the copy must not affect the original stack
        copy.pop();
        assertEquals(2, sic.getCopyOfModelStack().size());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddSubstitutionProperty_throwsUnsupportedOperationException() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext sic = new SaxEventInterpretationContext(ctx, null);
        sic.addSubstitutionProperty("key", "value");
    }

    @Test
    public void testGetProperty_delegatesToContext() {
        SimpleContext ctx = new SimpleContext();
        ctx.putProperty("myKey", "myValue");
        SaxEventInterpretationContext sic = new SaxEventInterpretationContext(ctx, null);
        assertEquals("myValue", sic.getProperty("myKey"));
        assertNull("unknown key should return null", sic.getProperty("unknown"));
    }

    @Test
    public void testGetCopyOfPropertyMap_returnsNullAsPerImplementation() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext sic = new SaxEventInterpretationContext(ctx, null);
        assertNull(sic.getCopyOfPropertyMap());
    }

    @Test
    public void testSubst_nullInputReturnsNull() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext sic = new SaxEventInterpretationContext(ctx, null);
        assertNull(sic.subst(null));
    }

    @Test
    public void testSubst_withoutVariablesReturnsSameString() {
        SimpleContext ctx = new SimpleContext();
        SaxEventInterpretationContext sic = new SaxEventInterpretationContext(ctx, null);
        String input = "plain text";
        assertSame(input, sic.subst(input));
    }

    @Test
    public void testSubst_withVariableSubstitutedFromContext() throws ScanException {
        SimpleContext ctx = new SimpleContext();
        ctx.putProperty("host", "localhost");
        SaxEventInterpretationContext sic = new SaxEventInterpretationContext(ctx, null);

        String input = "http://${host}:8080";
        String expected = "http://localhost:8080";

        // OptionHelper.substVars will resolve ${host} using the PropertyContainer (the context)
        String actual = sic.subst(input);
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------------- */
    /* 3.  Edge‑case / exception handling tests                               */
    /* --------------------------------------------------------------------- */

    /**
     * Force {@link OptionHelper#substVars(String, PropertyContainer, Context)} to throw
     * a {@link ScanException}.  We achieve this by providing a {@link PropertyContainer}
     * implementation whose {@code getProperty} method throws an {@link IllegalArgumentException}
     * for a specific key; the static {@code substVars} method catches both {@code ScanException}
     * and {@code IllegalArgumentException} and returns the original string.
     */
    private static class BadPropertyContainer implements PropertyContainer {
        @Override public void addSubstitutionProperty(String key, String value) { }
        @Override public String getProperty(String key) {
            if ("bad".equals(key)) {
                throw new IllegalArgumentException("bad key");
            }
            return null;
        }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
    }

    @Test
    public void testSubst_whenOptionHelperThrows_returnsOriginalAndLogsError() {
        // Prepare a context that returns a BadPropertyContainer via getCopyOfPropertyMap()
        SimpleContext ctx = new SimpleContext() {
            @Override public Map<String, String> getCopyOfPropertyMap() {
                // not used directly – we need the substitution to go through BadPropertyContainer
                return super.getCopyOfPropertyMap();
            }
        };

        // Create a SaxEventInterpretationContext that uses the BadPropertyContainer as its
        // "this" (PropertyContainer) for substitution.  The easiest way is to subclass the class
        // just for the test so that we can expose the container.
        SaxEventInterpretationContext sic = new SaxEventInterpretationContext(ctx, null) {
            @Override public String getProperty(String key) {
                // delegate to the bad container to trigger the exception
                return new BadPropertyContainer().getProperty(key);
            }
        };

        String problematic = "value-${bad}";
        String result = sic.subst(problematic);
        // Because an exception is caught, the original string must be returned unchanged
        assertEquals(problematic, result);

        // Verify that an error status was recorded in the context's StatusManager
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertFalse("An error status should have been added", statuses.isEmpty());
        boolean containsOurMessage = statuses.stream()
                .anyMatch(s -> s.getMessage().contains("Problem while parsing"));
        assertTrue("Error status should contain the expected message", containsOurMessage);
    }

    /* --------------------------------------------------------------------- */
    /* 4.  All tests are now combined in this single test class                */
    /* --------------------------------------------------------------------- */
}
