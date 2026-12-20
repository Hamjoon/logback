package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import org.junit.Test;

import java.util.*;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStoreTest {

    /** -----------------------------------------------------------------------
     *  Helper classes used only by the tests
     * ------------------------------------------------------------------------*/

    /** Minimal Context implementation – only needed to satisfy the constructor. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objects = new HashMap<>();
        private final Map<String, String> properties = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Minimal Action implementation – does nothing. */
    private static class DummyAction extends Action {
        @Override public void begin(ch.qos.logback.core.joran.spi.SaxEventInterpretationContext intercon, String name,
                                    org.xml.sax.Attributes attributes) {}
        @Override public void end(ch.qos.logback.core.joran.spi.SaxEventInterpretationContext intercon, String name) {}
    }

    /** -----------------------------------------------------------------------
     *  1. List of public methods (extracted from SimpleRuleStore)
     * ------------------------------------------------------------------------*/
    // public SimpleRuleStore(Context context)
    // public void addTransparentPathPart(String pathPart)
    // public void addRule(ElementSelector elementSelector, Supplier<Action> actionSupplier)
    // public void addRule(ElementSelector elementSelector, String actionClassName)
    // public Supplier<Action> matchActions(ElementPath elementPath)
    // public String toString()

    /** -----------------------------------------------------------------------
     *  2. Basic test cases for each public method
     * ------------------------------------------------------------------------*/

    @Test
    public void testConstructorSetsContext() {
        SimpleContext ctx = new SimpleContext();
        SimpleRuleStore store = new SimpleRuleStore(ctx);
        assertSame("Context should be stored", ctx, store.getContext());
    }

    @Test
    public void testAddTransparentPathPartNormal() {
        SimpleRuleStore store = new SimpleRuleStore(new SimpleContext());
        store.addTransparentPathPart("myPart");
        // No exception – internal list should contain the part
        // Use reflection to verify (since list is package‑private)
        assertTrue(store.transparentPathParts.contains("myPart"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPartNull() {
        SimpleRuleStore store = new SimpleRuleStore(new SimpleContext());
        store.addTransparentPathPart(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPartEmpty() {
        SimpleRuleStore store = new SimpleRuleStore(new SimpleContext());
        store.addTransparentPathPart("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPartOnlySpaces() {
        SimpleRuleStore store = new SimpleRuleStore(new SimpleContext());
        store.addTransparentPathPart("   ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPartContainsSlash() {
        SimpleRuleStore store = new SimpleRuleStore(new SimpleContext());
        store.addTransparentPathPart("foo/bar");
    }

    @Test
    public void testAddRuleWithSupplierNormal() {
        SimpleRuleStore store = new SimpleRuleStore(new SimpleContext());
        ElementSelector selector = new ElementSelector("a/b");
        Supplier<Action> supplier = DummyAction::new;
        store.addRule(selector, supplier);
        // Verify that the rule is stored by matching it
        Supplier<Action> matched = store.matchActions(new ElementPath("a/b"));
        assertNotNull("Should match the rule just added", matched);
        assertEquals(supplier, matched);
    }

    @Test(expected = IllegalStateException.class)
    public void testAddRuleWithSupplierDuplicate() {
        SimpleRuleStore store = new SimpleRuleStore(new SimpleContext());
        ElementSelector selector = new ElementSelector("a/b");
        Supplier<Action> supplier1 = DummyAction::new;
        Supplier<Action> supplier2 = DummyAction::new;
        store.addRule(selector, supplier1);
        // second addition with same selector must fail
        store.addRule(selector, supplier2);
    }

    @Test
    public void testMatchActionsNoMatchReturnsNull() {
        SimpleRuleStore store = new SimpleRuleStore(new SimpleContext());
        // No rules added
        Supplier<Action> result = store.matchActions(new ElementPath("non/existent"));
        assertNull("When no rule matches, result should be null", result);
    }

    @Test
    public void testToStringContainsRules() {
        SimpleRuleStore store = new SimpleRuleStore(new SimpleContext());
        ElementSelector selector = new ElementSelector("x/y");
        store.addRule(selector, DummyAction::new);
        String s = store.toString();
        assertTrue("toString should contain the selector string", s.contains("x/y"));
    }

    /** -----------------------------------------------------------------------
     *  3. Edge‑case & exception tests for matching logic
     * ------------------------------------------------------------------------*/

    @Test
    public void testFullPathMatchTakesPrecedence() {
        SimpleRuleStore store = new SimpleRuleStore(new SimpleContext());

        // Full path rule
        ElementSelector full = new ElementSelector("a/b");
        store.addRule(full, () -> new DummyAction());

        // Suffix rule that would also match
        ElementSelector suffix = new ElementSelector("*/b");
        store.addRule(suffix, () -> new DummyAction());

        Supplier<Action> matched = store.matchActions(new ElementPath("a/b"));
        // Should be the full‑path rule, not the suffix rule
        assertNotNull(matched);
        // We cannot directly compare Action instances because they are created lazily,
        // but we can verify that the selector used is the full‑path selector
        // by checking internal map via reflection (simplified here)
        // Instead, we verify that the matched supplier comes from the full selector:
        assertEquals(full, getSelectorForSupplier(store, matched));
    }

    @Test
    public void testSuffixMatchSelectsLongestTail() {
        SimpleRuleStore store = new SimpleRuleStore(new SimpleContext());

        // Two suffix selectors: */b   and */c/b
        ElementSelector shortSuffix = new ElementSelector("*/b");
        ElementSelector longSuffix = new ElementSelector("*/c/b");

        store.addRule(shortSuffix, () -> new DummyAction());
        store.addRule(longSuffix, () -> new DummyAction());

        Supplier<Action> matched = store.matchActions(new ElementPath("x/c/b"));
        assertNotNull(matched);
        // Expect the longer (*/c/b) to win
        assertEquals(longSuffix, getSelectorForSupplier(store, matched));
    }

    @Test
    public void testPrefixMatchSelectsLongestPrefix() {
        SimpleRuleStore store = new SimpleRuleStore(new SimpleContext());

        // Prefix selectors: a/*   and a/b/*
        ElementSelector shortPrefix = new ElementSelector("a/*");
        ElementSelector longPrefix = new ElementSelector("a/b/*");

        store.addRule(shortPrefix, () -> new DummyAction());
        store.addRule(longPrefix, () -> new DummyAction());

        Supplier<Action> matched = store.matchActions(new ElementPath("a/b/c"));
        assertNotNull(matched);
        // Expect the longer (a/b/*) to win
        assertEquals(longPrefix, getSelectorForSupplier(store, matched));
    }

    @Test
    public void testMiddleMatchSelectsLongestMiddle() {
        SimpleRuleStore store = new SimpleRuleStore(new SimpleContext());

        // Middle selectors: */c/*   and */c/d/*
        ElementSelector shortMiddle = new ElementSelector("*/c/*");
        ElementSelector longMiddle = new ElementSelector("*/c/d/*");

        store.addRule(shortMiddle, () -> new DummyAction());
        store.addRule(longMiddle, () -> new DummyAction());

        Supplier<Action> matched = store.matchActions(new ElementPath("x/c/d/y"));
        assertNotNull(matched);
        // Expect the longer (*/c/d/*) to win
        assertEquals(longMiddle, getSelectorForSupplier(store, matched));
    }

    @Test
    public void testTransparentPathPartIsRemovedBeforeMatching() {
        SimpleRuleStore store = new SimpleRuleStore(new SimpleContext());

        // Transparent part "skip"
        store.addTransparentPathPart("skip");

        // Rule that would match after "skip" is removed
        ElementSelector selector = new ElementSelector("a/b");
        store.addRule(selector, () -> new DummyAction());

        // ElementPath contains the transparent part in the middle
        Supplier<Action> matched = store.matchActions(new ElementPath("a/skip/b"));
        assertNotNull(matched);
        assertEquals(selector, getSelectorForSupplier(store, matched));
    }

    /** -----------------------------------------------------------------------
     *  4. Utility method to retrieve the selector associated with a supplier
     * ------------------------------------------------------------------------*/
    private ElementSelector getSelectorForSupplier(SimpleRuleStore store,
                                                   Supplier<Action> supplier) {
        // The store keeps a map <ElementSelector, Supplier>.  We inspect it via reflection.
        try {
            java.lang.reflect.Field rulesField = SimpleRuleStore.class.getDeclaredField("rules");
            rulesField.setAccessible(true);
            @SuppressWarnings("unchecked")
            HashMap<ElementSelector, Supplier<Action>> map = (HashMap<ElementSelector, Supplier<Action>>) rulesField.get(store);
            for (Map.Entry<ElementSelector, Supplier<Action>> e : map.entrySet()) {
                if (e.getValue() == supplier) {
                    return e.getKey();
                }
            }
            return null;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
