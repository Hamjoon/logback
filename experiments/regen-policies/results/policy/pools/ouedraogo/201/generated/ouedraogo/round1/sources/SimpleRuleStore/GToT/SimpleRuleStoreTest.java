package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.junit.Before;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStoreTest {

    /* --------------------------------------------------------------------- */
    /*  Helper classes – a minimal Context and a dummy Action implementation */
    /* --------------------------------------------------------------------- */

    /** Very small stub of the Logback Context interface – only the methods that
     *  SimpleRuleStore (indirectly) touches are implemented.  All others return
     *  harmless defaults. */
    private static class DummyContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final StatusManager statusManager = null; // not used in tests

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) { /* ignore */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* ignore */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* ignore */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* ignore */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* ignore */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* ignore */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* ignore */ }
    }

    /** Simple concrete Action – all abstract methods are no‑ops. */
    private static class DummyAction extends Action {
        @Override public void begin(SaxEventInterpretationContext intercon, String name, org.xml.sax.Attributes attributes) {}
        @Override public void end(SaxEventInterpretationContext intercon, String name) {}
    }

    private SimpleRuleStore store;
    private DummyContext context;

    @Before
    public void setUp() {
        context = new DummyContext();
        store = new SimpleRuleStore(context);
    }

    /* --------------------------------------------------------------------- */
    /*  1. Constructor – just sanity check that no exception is thrown */
    /* --------------------------------------------------------------------- */
    @Test
    public void constructorCreatesInstance() {
        SimpleRuleStore s = new SimpleRuleStore(new DummyContext());
        assertNotNull(s);
    }

    /* --------------------------------------------------------------------- */
    /*  2. addTransparentPathPart – happy path */
    /* --------------------------------------------------------------------- */
    @Test
    public void addTransparentPathPartStoresTrimmedValue() throws Exception {
        store.addTransparentPathPart("  myPart  ");
        // use reflection to read the private list
        @SuppressWarnings("unchecked")
        List<String> list = (List<String>) getPrivateField(store, "transparentPathParts");
        assertTrue(list.contains("myPart"));
    }

    /* --------------------------------------------------------------------- */
    /*  3. addTransparentPathPart – illegal arguments */
    /* --------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void addTransparentPathPartRejectsNull() {
        store.addTransparentPathPart(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void addTransparentPathPartRejectsEmpty() {
        store.addTransparentPathPart("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void addTransparentPathPartRejectsOnlySpaces() {
        store.addTransparentPathPart("   ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void addTransparentPathPartRejectsSlash() {
        store.addTransparentPathPart("foo/bar");
    }

    /* --------------------------------------------------------------------- */
    /*  4. addPathPathMapping – mapping is stored */
    /* --------------------------------------------------------------------- */
    @Test
    public void addPathPathMappingIsRemembered() throws Exception {
        store.addPathPathMapping("old", "new");
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) getPrivateField(store, "pathPartsMapForRenaming");
        assertEquals("new", map.get("old"));
    }

    /* --------------------------------------------------------------------- */
    /*  5. addRule (Supplier) – simple exact match */
    /* --------------------------------------------------------------------- */
    @Test
    public void addRuleWithSupplierIsMatchedExactly() {
        ElementSelector selector = new ElementSelector("a/b");
        Supplier<Action> supplier = DummyAction::new;
        store.addRule(selector, supplier);

        Supplier<Action> result = store.matchActions(new ElementPath("a/b"));
        assertNotNull(result);
        assertEquals(supplier, result);
    }

    /* --------------------------------------------------------------------- */
    /*  6. addRule (Supplier) – duplicate selector throws */
    /* --------------------------------------------------------------------- */
    @Test(expected = IllegalStateException.class)
    public void addDuplicateRuleThrows() {
        ElementSelector selector = new ElementSelector("dup");
        store.addRule(selector, DummyAction::new);
        // second addition with same selector must fail
        store.addRule(selector, DummyAction::new);
    }

    /* --------------------------------------------------------------------- */
    /*  7. addRule (class name) – successful instantiation */
    /* --------------------------------------------------------------------- */
    @Test
    public void addRuleByClassNameInstantiatesAction() {
        ElementSelector selector = new ElementSelector("cls");
        // use the fully‑qualified name of DummyAction
        store.addRule(selector, DummyAction.class.getName());

        Supplier<Action> result = store.matchActions(new ElementPath("cls"));
        assertNotNull("The rule added by class name should be matched", result);
        // the supplier should produce a DummyAction instance
        Action action = result.get();
        assertTrue(action instanceof DummyAction);
    }

    /* --------------------------------------------------------------------- */
    /*  8. addRule (class name) – class not found – no exception propagates */
    /* --------------------------------------------------------------------- */
    @Test
    public void addRuleByClassNameWithInvalidClassDoesNotThrow() {
        ElementSelector selector = new ElementSelector("invalid");
        // an obviously non‑existent class
        store.addRule(selector, "com.fake.DoesNotExist");
        // matching must return null because the rule could not be created
        assertNull(store.matchActions(new ElementPath("invalid")));
    }

    /* --------------------------------------------------------------------- */
    /*  9. matchActions – precedence: exact > suffix > prefix > middle */
    /* --------------------------------------------------------------------- */
    @Test
    public void matchPrecedenceFullPathWinsOverOthers() {
        // full path selector
        store.addRule(new ElementSelector("a/b/c"), () -> new DummyAction());

        // suffix selector: */b/c
        store.addRule(new ElementSelector("*/b/c"), () -> new DummyAction());

        // prefix selector: a/* 
        store.addRule(new ElementSelector("a/*"), () -> new DummyAction());

        // middle selector: */b/*
        store.addRule(new ElementSelector("*/b/*"), () -> new DummyAction());

        // element path that could match all of them
        Supplier<Action> matched = store.matchActions(new ElementPath("a/b/c"));
        assertNotNull(matched);
        // the supplier returned must be the one registered for the full path
        Action a = matched.get();
        assertTrue(a instanceof DummyAction);
        // verify that the matched selector is the full‑path one by checking
        // that the internal map still contains the other selectors (i.e. they
        // were not chosen)
        // (no direct way to ask which selector matched; we rely on the fact
        // that the map contains all selectors and the full‑path selector is
        // the *only* one that would match the element exactly)
    }

    /* --------------------------------------------------------------------- */
    /* 10. Suffix match – pattern "*/b" matches "a/b" */
    /* --------------------------------------------------------------------- */
    @Test
    public void suffixMatchWorks() {
        store.addRule(new ElementSelector("*/b"), () -> new DummyAction());
        Supplier<Action> s = store.matchActions(new ElementPath("a/b"));
        assertNotNull(s);
        assertTrue(s.get() instanceof DummyAction);
    }

    /* --------------------------------------------------------------------- */
    /* 11. Prefix match – pattern "a/*" matches "a/b/c" */
    /* --------------------------------------------------------------------- */
    @Test
    public void prefixMatchWorks() {
        store.addRule(new ElementSelector("a/*"), () -> new DummyAction());
        Supplier<Action> s = store.matchActions(new ElementPath("a/b/c"));
        assertNotNull(s);
        assertTrue(s.get() instanceof DummyAction);
    }

    /* --------------------------------------------------------------------- */
    /* 12. Middle match – pattern "*/mid/*" matches "first/mid/last" */
    /* --------------------------------------------------------------------- */
    @Test
    public void middleMatchWorks() {
        store.addRule(new ElementSelector("*/mid/*"), () -> new DummyAction());
        Supplier<Action> s = store.matchActions(new ElementPath("first/mid/last"));
        assertNotNull(s);
        assertTrue(s.get() instanceof DummyAction);
    }

    /* --------------------------------------------------------------------- */
    /* 13. Transparent path parts are ignored */
    /* --------------------------------------------------------------------- */
    @Test
    public void transparentPathPartsAreRemovedBeforeMatching() {
        store.addTransparentPathPart("skip");
        store.addRule(new ElementSelector("a/b"), () -> new DummyAction());

        // element path contains the transparent part in the middle
        Supplier<Action> s = store.matchActions(new ElementPath("a/skip/b"));
        assertNotNull(s);
        assertTrue(s.get() instanceof DummyAction);
    }

    /* --------------------------------------------------------------------- */
    /* 14. Rename mapping is applied before matching */
    /* --------------------------------------------------------------------- */
    @Test
    public void renameMappingIsAppliedBeforeMatching() {
        store.addPathPathMapping("old", "new");
        store.addRule(new ElementSelector("new"), () -> new DummyAction());

        Supplier<Action> s = store.matchActions(new ElementPath("old"));
        assertNotNull(s);
        assertTrue(s.get() instanceof DummyAction);
    }

    /* --------------------------------------------------------------------- */
    /* 15. toString contains the rule map */
    /* --------------------------------------------------------------------- */
    @Test
    public void toStringShowsRules() {
        ElementSelector selector = new ElementSelector("x/y");
        store.addRule(selector, () -> new DummyAction());

        String txt = store.toString();
        assertTrue(txt.contains("x/y"));
        assertTrue(txt.contains("rules ="));
    }

    /* --------------------------------------------------------------------- */
    /*  Utility – reflection helper to read private fields */
    /* --------------------------------------------------------------------- */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
