package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;
import static org.junit.Assert.*;

public class SimpleRuleStoreTest {

    /* --------------------------------------------------------------
     * Minimal stub implementation of the Context interface – only the
     * methods required for construction and for OptionHelper.instantiateByClassName
     * are needed. All other methods return dummy values.
     * -------------------------------------------------------------- */
    private static class MinimalContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "minimal";

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /* --------------------------------------------------------------
     * Simple concrete Action implementation used in the tests.
     * -------------------------------------------------------------- */
    private static class TestAction extends Action {
        @Override public void begin(SaxEventInterpretationContext intercon, String name,
                                    org.xml.sax.Attributes attributes) {}
        @Override public void end(SaxEventInterpretationContext intercon, String name) {}
    }

    /* --------------------------------------------------------------
     * Helper to create a Supplier that returns a fresh TestAction.
     * -------------------------------------------------------------- */
    private Supplier<Action> testActionSupplier() {
        return TestAction::new;
    }

    /* --------------------------------------------------------------
     * 1. Constructor – context must be stored.
     * -------------------------------------------------------------- */
    @Test
    public void testConstructorStoresContext() {
        MinimalContext ctx = new MinimalContext();
        SimpleRuleStore store = new SimpleRuleStore(ctx);
        assertSame("Context passed to constructor should be stored", ctx, store.getContext());
    }

    /* --------------------------------------------------------------
     * 2. addTransparentPathPart – normal usage.
     * -------------------------------------------------------------- */
    @Test
    public void testAddTransparentPathPartValid() {
        SimpleRuleStore store = new SimpleRuleStore(new MinimalContext());
        store.addTransparentPathPart("skipMe");
        // The part is stored internally; we verify its effect via matchActions later.
        ElementSelector selector = new ElementSelector("a/b");
        store.addRule(selector, testActionSupplier());

        // ElementPath that contains the transparent part should still match after removal.
        ElementPath path = new ElementPath(Arrays.asList("skipMe", "a", "b"));
        Supplier<Action> supplier = store.matchActions(path);
        assertNotNull("Transparent part should be stripped and rule matched", supplier);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPartNullThrows() {
        SimpleRuleStore store = new SimpleRuleStore(new MinimalContext());
        store.addTransparentPathPart(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPartEmptyThrows() {
        SimpleRuleStore store = new SimpleRuleStore(new MinimalContext());
        store.addTransparentPathPart("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPartOnlySpacesThrows() {
        SimpleRuleStore store = new SimpleRuleStore(new MinimalContext());
        store.addTransparentPathPart("   ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPartContainsSlashThrows() {
        SimpleRuleStore store = new SimpleRuleStore(new MinimalContext());
        store.addTransparentPathPart("foo/bar");
    }

    /* --------------------------------------------------------------
     * 3. addRule(Supplier) – normal addition and duplicate detection.
     * -------------------------------------------------------------- */
    @Test
    public void testAddRuleWithSupplierSuccess() {
        SimpleRuleStore store = new SimpleRuleStore(new MinimalContext());
        ElementSelector selector = new ElementSelector("x/y");
        store.addRule(selector, testActionSupplier());

        ElementPath path = new ElementPath("x/y");
        Supplier<Action> supplier = store.matchActions(path);
        assertNotNull("Rule added via supplier must be found", supplier);
        assertTrue("Supplier must produce a TestAction instance",
                supplier.get() instanceof TestAction);
    }

    @Test
    public void testAddRuleWithSupplierDuplicateThrows() {
        SimpleRuleStore store = new SimpleRuleStore(new MinimalContext());
        ElementSelector selector = new ElementSelector("dup/path");
        store.addRule(selector, testActionSupplier());

        try {
            store.addRule(selector, testActionSupplier());
            fail("Adding a duplicate selector must throw IllegalStateException");
        } catch (IllegalStateException e) {
            // expected
        }
    }

    /* --------------------------------------------------------------
     * 4. addRule(String) – valid class name should not throw.
     * -------------------------------------------------------------- */
    @Test
    public void testAddRuleWithClassNameValid() {
        SimpleRuleStore store = new SimpleRuleStore(new MinimalContext());
        ElementSelector selector = new ElementSelector("class/name");
        // Fully‑qualified name of the concrete TestAction defined above.
        String className = TestAction.class.getName();
        // The method catches all exceptions internally, so we only verify that it does not explode.
        store.addRule(selector, className);
        // No further observable state (the code that would store the rule is commented out),
        // but the test passes if no exception propagates.
    }

    /* --------------------------------------------------------------
     * 5. matchActions – each matching strategy.
     * -------------------------------------------------------------- */
    @Test
    public void testMatchActionsFullPath() {
        SimpleRuleStore store = new SimpleRuleStore(new MinimalContext());
        ElementSelector selector = new ElementSelector("full/match");
        store.addRule(selector, testActionSupplier());

        ElementPath path = new ElementPath("full/match");
        Supplier<Action> supplier = store.matchActions(path);
        assertNotNull("Full‑path match must succeed", supplier);
    }

    @Test
    public void testMatchActionsSuffix() {
        SimpleRuleStore store = new SimpleRuleStore(new MinimalContext());
        // Suffix pattern: */suffix/part
        ElementSelector selector = new ElementSelector("*/suffix/part");
        store.addRule(selector, testActionSupplier());

        ElementPath path = new ElementPath("any/prefix/suffix/part");
        Supplier<Action> supplier = store.matchActions(path);
        assertNotNull("Suffix match must succeed", supplier);
    }

    @Test
    public void testMatchActionsPrefix() {
        SimpleRuleStore store = new SimpleRuleStore(new MinimalContext());
        // Prefix pattern: prefix/*
        ElementSelector selector = new ElementSelector("prefix/*");
        store.addRule(selector, testActionSupplier());

        ElementPath path = new ElementPath("prefix/anything/else");
        Supplier<Action> supplier = store.matchActions(path);
        assertNotNull("Prefix match must succeed", supplier);
    }

    @Test
    public void testMatchActionsMiddle() {
        SimpleRuleStore store = new SimpleRuleStore(new MinimalContext());
        // Middle pattern: */mid/* (both ends are Kleene stars)
        ElementSelector selector = new ElementSelector("*/mid/*");
        store.addRule(selector, testActionSupplier());

        ElementPath path = new ElementPath("start/mid/end");
        Supplier<Action> supplier = store.matchActions(path);
        assertNotNull("Middle match must succeed", supplier);
    }

    @Test
    public void testMatchActionsTransparentPathRemoval() {
        SimpleRuleStore store = new SimpleRuleStore(new MinimalContext());
        store.addTransparentPathPart("skip");

        // Rule that matches after the transparent part is stripped.
        ElementSelector selector = new ElementSelector("a/b");
        store.addRule(selector, testActionSupplier());

        ElementPath path = new ElementPath(Arrays.asList("skip", "a", "b"));
        Supplier<Action> supplier = store.matchActions(path);
        assertNotNull("Match should succeed after transparent part removal", supplier);
    }

    @Test
    public void testMatchActionsNoMatchReturnsNull() {
        SimpleRuleStore store = new SimpleRuleStore(new MinimalContext());
        // No rules added.
        ElementPath path = new ElementPath("nothing/here");
        Supplier<Action> supplier = store.matchActions(path);
        assertNull("When no rule matches, null must be returned", supplier);
    }

    /* --------------------------------------------------------------
     * 6. toString – basic sanity check.
     * -------------------------------------------------------------- */
    @Test
    public void testToStringContainsClassNameAndRules() {
        SimpleRuleStore store = new SimpleRuleStore(new MinimalContext());
        ElementSelector selector = new ElementSelector("sample");
        store.addRule(selector, testActionSupplier());

        String str = store.toString();
        assertNotNull("toString must not return null", str);
        assertTrue("toString should contain class name", str.contains("SimpleRuleStore"));
        assertTrue("toString should contain the selector representation",
                str.contains(selector.toString()));
    }
}
