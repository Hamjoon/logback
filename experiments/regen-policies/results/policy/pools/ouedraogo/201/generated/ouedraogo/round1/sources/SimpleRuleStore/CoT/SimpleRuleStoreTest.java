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
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStoreTest {

    /* --------------------------------------------------------------------- *
     * Helper classes                                                       *
     * --------------------------------------------------------------------- */

    /**
     * Minimal {@link Context} implementation – only the methods that are
     * required by {@link SimpleRuleStore} and {@link DummyAction} are
     * provided. All other methods return default values.
     */
    private static class TestContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return this; }
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "test"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /**
     * Simple concrete {@link Action} implementation used as a test double.
     */
    private static class DummyAction extends Action {
        @Override public void begin(ch.qos.logback.core.joran.spi.SaxEventInterpretationContext intercon, String name,
                                     org.xml.sax.Attributes attributes) {}
        @Override public void end(ch.qos.logback.core.joran.spi.SaxEventInterpretationContext intercon, String name) {}
    }

    /**
     * Utility to create an {@link ElementSelector} from a slash‑separated string.
     */
    private static ElementSelector selectorOf(String path) {
        List<String> parts = new ArrayList<>();
        for (String p : path.split("/")) {
            parts.add(p);
        }
        return new ElementSelector(parts);
    }

    /**
     * Utility to create an {@link ElementPath} from a slash‑separated string.
     */
    private static ElementPath pathOf(String path) {
        List<String> parts = new ArrayList<>();
        for (String p : path.split("/")) {
            parts.add(p);
        }
        return new ElementPath(parts);
    }

    /* --------------------------------------------------------------------- *
     * 1.  Public method signatures (extracted for documentation)           *
     * --------------------------------------------------------------------- *
     *
     * public SimpleRuleStore(Context context)
     * public void addTransparentPathPart(String pathPart)
     * public void addPathPathMapping(String originalName, String modifiedName)
     * public void addRule(ElementSelector elementSelector, Supplier<Action> actionSupplier)
     * public void addRule(ElementSelector elementSelector, String actionClassName)
     * public Supplier<Action> matchActions(ElementPath elementPath)
     * public String toString()
     *
     */

    /* --------------------------------------------------------------------- *
     * 2.  Basic functionality tests                                        *
     * --------------------------------------------------------------------- */

    @Test
    public void testAddTransparentPathPart_valid() {
        SimpleRuleStore store = new SimpleRuleStore(new TestContext());
        store.addTransparentPathPart("skipMe");
        // No exception means success – internal list is private, we verify via behaviour later.
        // Adding the same part again should also succeed (duplicates are allowed).
        store.addTransparentPathPart("skipMe");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPart_null() {
        SimpleRuleStore store = new SimpleRuleStore(new TestContext());
        store.addTransparentPathPart(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPart_empty() {
        SimpleRuleStore store = new SimpleRuleStore(new TestContext());
        store.addTransparentPathPart("   ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPart_containsSlash() {
        SimpleRuleStore store = new SimpleRuleStore(new TestContext());
        store.addTransparentPathPart("bad/part");
    }

    @Test
    public void testAddPathPathMapping_basicRenaming() {
        SimpleRuleStore store = new SimpleRuleStore(new TestContext());
        store.addPathPathMapping("old", "new");

        // Rule for the renamed name
        ElementSelector selector = selectorOf("a/new/b");
        Supplier<Action> supplier = () -> new DummyAction();
        store.addRule(selector, supplier);

        // Match using the original name – should be renamed internally and succeed
        Supplier<Action> result = store.matchActions(pathOf("a/old/b"));
        assertNotNull("Renamed rule should be found", result);
        assertSame(supplier, result);
    }

    @Test
    public void testAddRule_andDuplicateDetection() {
        SimpleRuleStore store = new SimpleRuleStore(new TestContext());
        ElementSelector selector = selectorOf("x/y");
        Supplier<Action> supplier = () -> new DummyAction();

        store.addRule(selector, supplier);

        // Adding the same selector again must throw IllegalStateException
        try {
            store.addRule(selector, supplier);
            fail("Expected IllegalStateException for duplicate selector");
        } catch (IllegalStateException e) {
            // expected
        }
    }

    @Test
    public void testMatchExact() {
        SimpleRuleStore store = new SimpleRuleStore(new TestContext());
        ElementSelector selector = selectorOf("a/b");
        Supplier<Action> supplier = () -> new DummyAction();
        store.addRule(selector, supplier);

        Supplier<Action> result = store.matchActions(pathOf("a/b"));
        assertNotNull("Exact match should be found", result);
        assertSame(supplier, result);
    }

    @Test
    public void testMatchSuffix() {
        SimpleRuleStore store = new SimpleRuleStore(new TestContext());
        // Suffix pattern: */b
        ElementSelector selector = selectorOf("*/b");
        Supplier<Action> supplier = () -> new DummyAction();
        store.addRule(selector, supplier);

        Supplier<Action> result = store.matchActions(pathOf("x/b"));
        assertNotNull("Suffix match should be found", result);
        assertSame(supplier, result);
    }

    @Test
    public void testMatchPrefix() {
        SimpleRuleStore store = new SimpleRuleStore(new TestContext());
        // Prefix pattern: a/*
        ElementSelector selector = selectorOf("a/*");
        Supplier<Action> supplier = () -> new DummyAction();
        store.addRule(selector, supplier);

        Supplier<Action> result = store.matchActions(pathOf("a/y"));
        assertNotNull("Prefix match should be found", result);
        assertSame(supplier, result);
    }

    @Test
    public void testMatchMiddle() {
        SimpleRuleStore store = new SimpleRuleStore(new TestContext());
        // Middle pattern: */c/*
        ElementSelector selector = selectorOf("*/c/*");
        Supplier<Action> supplier = () -> new DummyAction();
        store.addRule(selector, supplier);

        Supplier<Action> result = store.matchActions(pathOf("x/c/y"));
        assertNotNull("Middle match should be found", result);
        assertSame(supplier, result);
    }

    @Test
    public void testTransparentPathParts_areIgnoredDuringMatching() {
        SimpleRuleStore store = new SimpleRuleStore(new TestContext());
        store.addTransparentPathPart("skip");

        // Rule without the transparent part
        ElementSelector selector = selectorOf("a/b");
        Supplier<Action> supplier = () -> new DummyAction();
        store.addRule(selector, supplier);

        // Path contains the transparent part – it should be removed before matching
        Supplier<Action> result = store.matchActions(pathOf("a/skip/b"));
        assertNotNull("Match should succeed after removing transparent part", result);
        assertSame(supplier, result);
    }

    @Test
    public void testRenamingAndTransparentPartsCombined() {
        SimpleRuleStore store = new SimpleRuleStore(new TestContext());
        store.addTransparentPathPart("t");
        store.addPathPathMapping("old", "new");

        // Rule uses the renamed name and does NOT contain the transparent part
        ElementSelector selector = selectorOf("a/new/b");
        Supplier<Action> supplier = () -> new DummyAction();
        store.addRule(selector, supplier);

        // Path contains both a transparent part and a name that needs renaming
        Supplier<Action> result = store.matchActions(pathOf("a/t/old/b"));
        assertNotNull("Combined transparent & renaming should resolve to rule", result);
        assertSame(supplier, result);
    }

    @Test
    public void testAddRuleWithInvalidClassName_doesNotThrowAndDoesNotMatch() {
        SimpleRuleStore store = new SimpleRuleStore(new TestContext());
        ElementSelector selector = selectorOf("a/b");
        // This class name does not exist – the method should swallow the exception.
        store.addRule(selector, "non.existent.FakeAction");

        // Since the rule could not be instantiated, match should return null.
        Supplier<Action> result = store.matchActions(pathOf("a/b"));
        assertNull("No rule should be stored when class instantiation fails", result);
    }

    @Test
    public void testToString_containsRulesInformation() {
        SimpleRuleStore store = new SimpleRuleStore(new TestContext());
        ElementSelector selector = selectorOf("x/y");
        Supplier<Action> supplier = () -> new DummyAction();
        store.addRule(selector, supplier);

        String str = store.toString();
        assertNotNull(str);
        assertThat(str, org.hamcrest.Matchers.containsString("SimpleRuleStore"));
        assertThat(str, org.hamcrest.Matchers.containsString(selector.toString()));
    }
}
