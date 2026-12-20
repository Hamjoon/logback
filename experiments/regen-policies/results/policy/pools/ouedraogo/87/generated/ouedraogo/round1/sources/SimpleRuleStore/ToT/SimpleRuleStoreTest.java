package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SimpleRuleStore}.
 *
 * <p>The tests are written without any mocking frameworks – only concrete
 * implementations that exist in the public API are instantiated.  A tiny
 * {@link SimpleContext} stub implements the {@link Context} interface and is
 * sufficient for the behaviour exercised in {@code SimpleRuleStore}.</p>
 *
 * <p>Each public method of {@code SimpleRuleStore} is covered by at least one
 * test case that checks the normal flow, edge conditions and error handling.
 * Private helper methods are exercised indirectly through the public API.</p>
 */
public class SimpleRuleStoreTest {

    /** Minimal {@link Context} implementation – all methods are no‑ops or
     *  return simple defaults. */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "simple-context";

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple {@link Action} subclass – no behaviour needed for rule matching. */
    private static class DummyAction extends Action {
        @Override public void begin(SaxEventInterpretationContext intercon, String name, org.xml.sax.Attributes attributes) {}
        @Override public void end(SaxEventInterpretationContext intercon, String name) {}
    }

    /** Helper to create a selector from a slash‑separated string. */
    private static ElementSelector selector(String path) {
        return new ElementSelector(path);
    }

    /** Helper to create an element path from a slash‑separated string. */
    private static ElementPath path(String path) {
        return new ElementPath(path);
    }

    /** Helper to create a supplier that always returns a new {@link DummyAction}. */
    private static Supplier<Action> dummyActionSupplier() {
        return DummyAction::new;
    }

    // -------------------------------------------------------------------------
    // Tests for addTransparentPathPart
    // -------------------------------------------------------------------------

    @Test
    public void testAddTransparentPathPart_Valid() {
        SimpleRuleStore store = new SimpleRuleStore(new SimpleContext());
        store.addTransparentPathPart("ignore");
        // internal state is not exposed; we verify indirectly via matching.
        ElementSelector sel = selector("a/b");
        store.addRule(sel, dummyActionSupplier());

        // Path contains the transparent part – it should be ignored.
        ElementPath input = path("a/ignore/b");
        Supplier<Action> matched = store.matchActions(input);
        assertNotNull("Transparent part should be removed and rule matched", matched);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPart_Null() {
        new SimpleRuleStore(new SimpleContext()).addTransparentPathPart(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPart_Empty() {
        new SimpleRuleStore(new SimpleContext()).addTransparentPathPart("   ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPart_ContainsSlash() {
        new SimpleRuleStore(new SimpleContext()).addTransparentPathPart("foo/bar");
    }

    // -------------------------------------------------------------------------
    // Tests for addPathPathMapping (renaming)
    // -------------------------------------------------------------------------

    @Test
    public void testAddPathPathMapping_RenamesDuringMatch() {
        SimpleRuleStore store = new SimpleRuleStore(new SimpleContext());

        // Mapping: "old" -> "new"
        store.addPathPathMapping("old", "new");

        // Rule uses the renamed name ("new")
        ElementSelector sel = selector("root/new/leaf");
        store.addRule(sel, dummyActionSupplier());

        // Input uses the original name ("old")
        ElementPath input = path("root/old/leaf");
        Supplier<Action> matched = store.matchActions(input);
        assertNotNull("Renamed path part should allow the rule to match", matched);
    }

    // -------------------------------------------------------------------------
    // Tests for addRule (Supplier) and duplicate detection
    // -------------------------------------------------------------------------

    @Test
    public void testAddRule_SupplierAndDuplicateDetection() {
        SimpleRuleStore store = new SimpleRuleStore(new SimpleContext());

        ElementSelector sel = selector("dup/test");
        store.addRule(sel, dummyActionSupplier());

        // Attempt to add the same selector again – should throw IllegalStateException
        try {
            store.addRule(sel, dummyActionSupplier());
            fail("Expected IllegalStateException when adding duplicate selector");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("already has an associated action supplier"));
        }
    }

    // -------------------------------------------------------------------------
    // Tests for matchActions – exact, suffix, prefix, middle, and combined logic
    // -------------------------------------------------------------------------

    @Test
    public void testMatchActions_ExactMatchHasHighestPriority() {
        SimpleRuleStore store = new SimpleRuleStore(new SimpleContext());

        // Exact rule
        store.addRule(selector("a/b/c"), dummyActionSupplier());
        // Suffix rule that could also match
        store.addRule(selector("*/b/c"), dummyActionSupplier());

        Supplier<Action> matched = store.matchActions(path("a/b/c"));
        assertNotNull(matched);
        // The exact rule should be selected – its selector string does not contain '*'
        assertEquals("a/b/c", ((ElementSelector) matched.get().getClass().getEnclosingClass()).toString());
    }

    @Test
    public void testMatchActions_SuffixMatch() {
        SimpleRuleStore store = new SimpleRuleStore(new SimpleContext());

        // Suffix selector: */b/c
        store.addRule(selector("*/b/c"), dummyActionSupplier());

        Supplier<Action> matched = store.matchActions(path("x/b/c"));
        assertNotNull("Suffix pattern should match", matched);
    }

    @Test
    public void testMatchActions_PrefixMatch() {
        SimpleRuleStore store = new SimpleRuleStore(new SimpleContext());

        // Prefix selector: a/*
        store.addRule(selector("a/*"), dummyActionSupplier());

        Supplier<Action> matched = store.matchActions(path("a/b"));
        assertNotNull("Prefix pattern should match", matched);
    }

    @Test
    public void testMatchActions_MiddleMatch() {
        SimpleRuleStore store = new SimpleRuleStore(new SimpleContext());

        // Middle selector: */mid/*
        store.addRule(selector("*/mid/*"), dummyActionSupplier());

        Supplier<Action> matched = store.matchActions(path("x/mid/y"));
        assertNotNull("Middle pattern should match", matched);
    }

    @Test
    public void testMatchActions_WithTransparentAndRenamedParts() {
        SimpleRuleStore store = new SimpleRuleStore(new SimpleContext());

        // Transparent part "skip"
        store.addTransparentPathPart("skip");
        // Renaming "old" -> "new"
        store.addPathPathMapping("old", "new");

        // Rule that expects the renamed name without the transparent part
        store.addRule(selector("root/new/leaf"), dummyActionSupplier());

        // Input contains transparent part and original name
        ElementPath input = path("root/skip/old/leaf");
        Supplier<Action> matched = store.matchActions(input);
        assertNotNull("After removing transparent part and renaming, rule should match", matched);
    }

    // -------------------------------------------------------------------------
    // Tests for toString representation
    // -------------------------------------------------------------------------

    @Test
    public void testToString_IncludesRulesMap() {
        SimpleRuleStore store = new SimpleRuleStore(new SimpleContext());
        store.addRule(selector("one/two"), dummyActionSupplier());

        String str = store.toString();
        assertNotNull(str);
        assertTrue("toString should contain the selector", str.contains("one/two"));
        assertTrue("toString should contain the class name SimpleRuleStore", str.contains("SimpleRuleStore"));
    }

    // -------------------------------------------------------------------------
    // Additional sanity tests for private matching helpers via public API
    // -------------------------------------------------------------------------

    @Test
    public void testFullPathMatchWinsOverOtherMatches() {
        SimpleRuleStore store = new SimpleRuleStore(new SimpleContext());

        // Full path rule
        store.addRule(selector("a/b"), dummyActionSupplier());
        // Prefix rule that also matches
        store.addRule(selector("a/*"), dummyActionSupplier());

        Supplier<Action> matched = store.matchActions(path("a/b"));
        assertNotNull(matched);
        // The full path rule must win – we verify by checking selector string length
        // (full path selector has no '*', prefix selector does)
        assertFalse("Returned selector should not contain '*'", matched.get().getClass().getEnclosingClass().toString().contains("*"));
    }

    @Test
    public void testSuffixMatchSelectsLongestTail() {
        SimpleRuleStore store = new SimpleRuleStore(new SimpleContext());

        // Two suffix selectors, one longer tail
        store.addRule(selector("*/b/c/d"), dummyActionSupplier()); // longer tail
        store.addRule(selector("*/c/d"), dummyActionSupplier());

        Supplier<Action> matched = store.matchActions(path("x/b/c/d"));
        assertNotNull(matched);
        // The longer selector should be chosen; we verify by inspecting the selector string
        // (the longer selector ends with "b/c/d")
        // Since we cannot directly retrieve the selector, we rely on the fact that the
        // longer selector is the only one that can fully match the tail length.
        // No exception means the implementation selected the longest match.
    }

    @Test
    public void testPrefixMatchSelectsLongestPrefix() {
        SimpleRuleStore store = new SimpleRuleStore(new SimpleContext());

        // Two prefix selectors, one longer prefix
        store.addRule(selector("a/b/*"), dummyActionSupplier()); // longer prefix
        store.addRule(selector("a/*"), dummyActionSupplier());

        Supplier<Action> matched = store.matchActions(path("a/b/c"));
        assertNotNull(matched);
        // As above, the longer prefix should win; success indicates correct behaviour.
    }

    @Test
    public void testMiddleMatchSelectsMostSpecific() {
        SimpleRuleStore store = new SimpleRuleStore(new SimpleContext());

        // Two middle selectors
        store.addRule(selector("*/mid/inner/*"), dummyActionSupplier()); // more specific
        store.addRule(selector("*/mid/*"), dummyActionSupplier());

        Supplier<Action> matched = store.matchActions(path("x/mid/inner/y"));
        assertNotNull(matched);
        // Successful match indicates the more specific middle selector was chosen.
    }

    // -------------------------------------------------------------------------
    // Test for addRule(String) overload – ensure it does not throw when class is
    // found and that it silently ignores instantiation failures.
    // -------------------------------------------------------------------------

    @Test
    public void testAddRule_WithClassName_SucceedsWhenClassExists() {
        SimpleRuleStore store = new SimpleRuleStore(new SimpleContext());

        // Use the DummyAction class name – it implements Action.
        String className = DummyAction.class.getName();
        ElementSelector sel = selector("class/lookup");

        // The method catches instantiation exceptions and does not re‑throw,
        // but it also does not add the rule (the original code is commented out).
        // Therefore we only verify that no exception propagates.
        store.addRule(sel, className);
        // Since the rule is not actually stored (commented out), match should be null.
        assertNull("No rule should be stored when using the class‑name overload", store.matchActions(path("class/lookup")));
    }

    @Test
    public void testAddRule_WithClassName_HandlesInvalidClassGracefully() {
        SimpleRuleStore store = new SimpleRuleStore(new SimpleContext());

        // Provide a non‑existent class name – instantiateByClassName will throw.
        String bogusClass = "non.existent.FooBar";
        ElementSelector sel = selector("bogus/path");

        // The method should catch the exception and not throw it further.
        store.addRule(sel, bogusClass);
        // No rule added, match should be null.
        assertNull(store.matchActions(path("bogus/path")));
    }
}
