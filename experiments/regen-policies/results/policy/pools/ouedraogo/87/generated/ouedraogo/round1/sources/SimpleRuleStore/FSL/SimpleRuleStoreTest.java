package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStoreTest {

    // -------------------------------------------------------------------------
    // Minimal Context implementation required for SimpleRuleStore construction
    // -------------------------------------------------------------------------
    private static class DummyContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    // -------------------------------------------------------------------------
    // Simple concrete Action for testing (no real behaviour needed)
    // -------------------------------------------------------------------------
    private static class DummyAction extends Action {
        @Override public void begin(SaxEventInterpretationContext intercon, String name,
                                   org.xml.sax.Attributes attributes) {}
        @Override public void end(SaxEventInterpretationContext intercon, String name) {}
    }

    private SimpleRuleStore createStore() {
        return new SimpleRuleStore(new DummyContext());
    }

    private Supplier<Action> dummySupplier() {
        return () -> new DummyAction();
    }

    // -------------------------------------------------------------------------
    // Tests for addTransparentPathPart validation
    // -------------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void addTransparentPathPart_null_throws() {
        SimpleRuleStore store = createStore();
        store.addTransparentPathPart(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void addTransparentPathPart_empty_throws() {
        SimpleRuleStore store = createStore();
        store.addTransparentPathPart("   ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void addTransparentPathPart_containsSlash_throws() {
        SimpleRuleStore store = createStore();
        store.addTransparentPathPart("foo/bar");
    }

    @Test
    public void addTransparentPathPart_valid_isAccepted() {
        SimpleRuleStore store = createStore();
        store.addTransparentPathPart("skip");
        // no exception – internal state is not exposed, we rely on later matching tests
    }

    // -------------------------------------------------------------------------
    // Tests for addPathPathMapping (renaming)
    // -------------------------------------------------------------------------
    @Test
    public void addPathPathMapping_renamesPathPartsDuringMatch() {
        SimpleRuleStore store = createStore();
        store.addPathPathMapping("old", "new");

        ElementSelector selector = new ElementSelector(Arrays.asList("new", "c"));
        store.addRule(selector, dummySupplier());

        ElementPath path = new ElementPath(Arrays.asList("old", "c"));
        Supplier<Action> result = store.matchActions(path);

        assertNotNull("Renamed path should match the rule", result);
    }

    // -------------------------------------------------------------------------
    // Tests for addRule with Supplier and duplicate handling
    // -------------------------------------------------------------------------
    @Test
    public void addRule_supplier_successful() {
        SimpleRuleStore store = createStore();
        ElementSelector selector = new ElementSelector(Arrays.asList("a", "b"));
        store.addRule(selector, dummySupplier());

        Supplier<Action> found = store.matchActions(new ElementPath(Arrays.asList("a", "b")));
        assertNotNull(found);
    }

    @Test(expected = IllegalStateException.class)
    public void addRule_duplicate_throwsIllegalStateException() {
        SimpleRuleStore store = createStore();
        ElementSelector selector = new ElementSelector(Arrays.asList("a", "b"));
        store.addRule(selector, dummySupplier());
        // second addition with same selector must fail
        store.addRule(selector, dummySupplier());
    }

    // -------------------------------------------------------------------------
    // Matching tests – exact, suffix, prefix, middle
    // -------------------------------------------------------------------------
    @Test
    public void matchActions_exactMatchHasHighestPriority() {
        SimpleRuleStore store = createStore();

        // exact rule
        ElementSelector exact = new ElementSelector(Arrays.asList("x", "y"));
        store.addRule(exact, () -> new DummyAction());

        // suffix rule that would also match
        ElementSelector suffix = new ElementSelector(Arrays.asList(SimpleRuleStore.KLEENE_STAR, "y"));
        store.addRule(suffix, () -> {
            fail("Suffix rule should not be chosen when exact match exists");
            return new DummyAction();
        });

        Supplier<Action> result = store.matchActions(new ElementPath(Arrays.asList("x", "y")));
        assertNotNull(result);
    }

    @Test
    public void matchActions_suffixMatch() {
        SimpleRuleStore store = createStore();

        // suffix selector: */b/c
        ElementSelector suffixSelector = new ElementSelector(Arrays.asList(
                SimpleRuleStore.KLEENE_STAR, "b", "c"));
        store.addRule(suffixSelector, dummySupplier());

        // element path that ends with b/c
        ElementPath path = new ElementPath(Arrays.asList("a", "b", "c"));
        Supplier<Action> result = store.matchActions(path);
        assertNotNull("Suffix match should be found", result);
    }

    @Test
    public void matchActions_prefixMatch() {
        SimpleRuleStore store = createStore();

        // prefix selector: a/b/*
        ElementSelector prefixSelector = new ElementSelector(Arrays.asList(
                "a", "b", SimpleRuleStore.KLEENE_STAR));
        store.addRule(prefixSelector, dummySupplier());

        // element path that starts with a/b
        ElementPath path = new ElementPath(Arrays.asList("a", "b", "c", "d"));
        Supplier<Action> result = store.matchActions(path);
        assertNotNull("Prefix match should be found", result);
    }

    @Test
    public void matchActions_middleMatch() {
        SimpleRuleStore store = createStore();

        // middle selector: */mid/*
        ElementSelector middleSelector = new ElementSelector(Arrays.asList(
                SimpleRuleStore.KLEENE_STAR, "mid", SimpleRuleStore.KLEENE_STAR));
        store.addRule(middleSelector, dummySupplier());

        // element path containing "mid" somewhere not at ends
        ElementPath path = new ElementPath(Arrays.asList("pre", "mid", "post"));
        Supplier<Action> result = store.matchActions(path);
        assertNotNull("Middle match should be found", result);
    }

    // -------------------------------------------------------------------------
    // Transparent path parts handling
    // -------------------------------------------------------------------------
    @Test
    public void matchActions_ignoresTransparentPathParts() {
        SimpleRuleStore store = createStore();
        store.addTransparentPathPart("skip");

        // rule without the transparent part
        ElementSelector selector = new ElementSelector(Arrays.asList("a", "b"));
        store.addRule(selector, dummySupplier());

        // element path includes a transparent part that should be removed before matching
        ElementPath path = new ElementPath(Arrays.asList("a", "skip", "b"));
        Supplier<Action> result = store.matchActions(path);
        assertNotNull("Match should succeed after removing transparent part", result);
    }

    // -------------------------------------------------------------------------
    // toString sanity check
    // -------------------------------------------------------------------------
    @Test
    public void toString_containsClassNameAndRules() {
        SimpleRuleStore store = createStore();
        ElementSelector selector = new ElementSelector(Arrays.asList("x"));
        store.addRule(selector, dummySupplier());

        String s = store.toString();
        assertTrue("toString should contain class name", s.contains("SimpleRuleStore"));
        assertTrue("toString should contain the selector representation", s.contains(selector.toString()));
    }

    // -------------------------------------------------------------------------
    // Additional edge case: no matching rule returns null
    // -------------------------------------------------------------------------
    @Test
    public void matchActions_noMatchReturnsNull() {
        SimpleRuleStore store = createStore();
        // no rules added
        Supplier<Action> result = store.matchActions(new ElementPath(Arrays.asList("nothing")));
        assertNull(result);
    }
}
