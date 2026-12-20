package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 tests for {@link SimpleRuleStore}.
 *
 * <p>The test class creates a minimal {@link Context} implementation
 * ( {@link SimpleContext} ) because the library does not provide a concrete
 * class that can be instantiated directly.  A tiny {@link DummyAction}
 * subclass is used for the {@code Supplier<Action>} based rule registration.
 *
 * <p>All public methods of {@code SimpleRuleStore} are exercised, including
 * the matching algorithm (full, suffix, prefix, middle), transparent part
 * handling, renaming, duplicate‑rule protection and {@code toString()}.
 */
public class SimpleRuleStoreTest {

    // ----------------------------------------------------------------------
    // Helper classes
    // ----------------------------------------------------------------------

    /**
     * Minimal {@link Context} implementation required by SimpleRuleStore.
     * Only the methods used by the test are implemented; the rest return
     * {@code null} or simple defaults.
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final StatusManager statusManager = new StatusManager() {
            @Override public void add(Status status) {}
            @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        };

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /**
     * Very small concrete {@link Action} used for rule registration.
     */
    private static class DummyAction extends Action {
        private final String name;

        DummyAction(String name) {
            this.name = name;
        }

        @Override public void begin(ch.qos.logback.core.joran.spi.SaxEventInterpretationContext intercon,
                                    String name, org.xml.sax.Attributes attributes) {}
        @Override public void end(ch.qos.logback.core.joran.spi.SaxEventInterpretationContext intercon,
                                  String name) {}
        @Override public String toString() { return "DummyAction[" + name + "]"; }
    }

    // ----------------------------------------------------------------------
    // Test fixtures
    // ----------------------------------------------------------------------
    private SimpleContext context = new SimpleContext();

    private SimpleRuleStore createStore() {
        return new SimpleRuleStore(context);
    }

    // ----------------------------------------------------------------------
    // Tests for addTransparentPathPart
    // ----------------------------------------------------------------------
    @Test
    public void testAddTransparentPathPart_Valid() {
        SimpleRuleStore store = createStore();
        store.addTransparentPathPart("  ignoreMe  "); // leading/trailing spaces trimmed
        // internal state is not exposed, but we can verify that a later match
        // works as expected (see transparent‑part matching test).
        store.addRule(new ElementSelector("a/ignoreMe/c"),
                () -> new DummyAction("full"));
        Supplier<Action> sup = store.matchActions(new ElementPath("a/ignoreMe/c"));
        assertNotNull(sup);
        assertEquals("DummyAction[full]", sup.get().toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPart_Null() {
        SimpleRuleStore store = createStore();
        store.addTransparentPathPart(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPart_Empty() {
        SimpleRuleStore store = createStore();
        store.addTransparentPathPart("   ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPart_ContainsSlash() {
        SimpleRuleStore store = createStore();
        store.addTransparentPathPart("foo/bar");
    }

    // ----------------------------------------------------------------------
    // Tests for addPathPathMapping (renaming)
    // ----------------------------------------------------------------------
    @Test
    public void testAddPathPathMapping_RenameWorks() {
        SimpleRuleStore store = createStore();
        store.addPathPathMapping("x", "y"); // rename x → y

        // rule uses the renamed name "y"
        store.addRule(new ElementSelector("a/y/c"),
                () -> new DummyAction("renamed"));

        // original path contains "x"
        Supplier<Action> sup = store.matchActions(new ElementPath("a/x/c"));
        assertNotNull(sup);
        assertEquals("DummyAction[renamed]", sup.get().toString());
    }

    // ----------------------------------------------------------------------
    // Tests for addRule (Supplier) and duplicate detection
    // ----------------------------------------------------------------------
    @Test
    public void testAddRule_SupplierAndDuplicateDetection() {
        SimpleRuleStore store = createStore();
        ElementSelector selector = new ElementSelector("a/b/c");
        Supplier<Action> sup = () -> new DummyAction("first");
        store.addRule(selector, sup);

        // duplicate should throw IllegalStateException
        try {
            store.addRule(selector, () -> new DummyAction("second"));
            fail("Expected IllegalStateException for duplicate selector");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("already has an associated action supplier"));
        }
    }

    // ----------------------------------------------------------------------
    // Tests for matching algorithm (full, suffix, prefix, middle)
    // ----------------------------------------------------------------------
    @Test
    public void testMatchActions_Priorities() {
        SimpleRuleStore store = createStore();

        // Full path rule
        store.addRule(new ElementSelector("a/b/c"),
                () -> new DummyAction("full"));

        // Suffix rule: */b/c
        store.addRule(new ElementSelector(Arrays.asList("*", "b", "c")),
                () -> new DummyAction("suffix"));

        // Prefix rule: a/b/*
        store.addRule(new ElementSelector(Arrays.asList("a", "b", "*")),
                () -> new DummyAction("prefix"));

        // Middle rule: */b/*
        store.addRule(new ElementSelector(Arrays.asList("*", "b", "*")),
                () -> new DummyAction("middle"));

        // 1. Exact match → full
        Supplier<Action> s1 = store.matchActions(new ElementPath("a/b/c"));
        assertNotNull(s1);
        assertEquals("DummyAction[full]", s1.get().toString());

        // 2. No exact match, suffix match (*/b/c) → suffix
        Supplier<Action> s2 = store.matchActions(new ElementPath("x/b/c"));
        assertNotNull(s2);
        assertEquals("DummyAction[suffix]", s2.get().toString());

        // 3. No suffix, prefix match (a/b/*) → prefix
        Supplier<Action> s3 = store.matchActions(new ElementPath("a/b/z"));
        assertNotNull(s3);
        assertEquals("DummyAction[prefix]", s3.get().toString());

        // 4. Only middle match (* / b / *) → middle
        Supplier<Action> s4 = store.matchActions(new ElementPath("x/b/z"));
        assertNotNull(s4);
        assertEquals("DummyAction[middle]", s4.get().toString());

        // 5. No rule matches → null
        assertNull(store.matchActions(new ElementPath("no/match/here")));
    }

    // ----------------------------------------------------------------------
    // Tests for transparent parts combined with matching
    // ----------------------------------------------------------------------
    @Test
    public void testTransparentParts_AreRemovedBeforeMatching() {
        SimpleRuleStore store = createStore();

        // Declare "ignore" as a transparent part
        store.addTransparentPathPart("ignore");

        // Rule that would match after "ignore" is stripped
        store.addRule(new ElementSelector("a/b/c"),
                () -> new DummyAction("afterTransparent"));

        // Path contains the transparent part
        Supplier<Action> sup = store.matchActions(new ElementPath("a/ignore/b/c"));
        assertNotNull(sup);
        assertEquals("DummyAction[afterTransparent]", sup.get().toString());
    }

    // ----------------------------------------------------------------------
    // Tests for toString()
    // ----------------------------------------------------------------------
    @Test
    public void testToString_IncludesRulesMap() {
        SimpleRuleStore store = createStore();
        store.addRule(new ElementSelector("a/b/c"),
                () -> new DummyAction("full"));
        String s = store.toString();
        assertTrue(s.contains("SimpleRuleStore"));
        assertTrue(s.contains("a/b/c"));
    }

    // ----------------------------------------------------------------------
    // Additional internal‑method behaviour verification via public API
    // ----------------------------------------------------------------------
    @Test
    public void testFullPathMatch_OnlyExact() {
        SimpleRuleStore store = createStore();
        store.addRule(new ElementSelector("x/y"), () -> new DummyAction("exact"));
        // Different path length – should not match
        assertNull(store.matchActions(new ElementPath("x")));
        // Exact match
        Supplier<Action> sup = store.matchActions(new ElementPath("x/y"));
        assertNotNull(sup);
        assertEquals("DummyAction[exact]", sup.get().toString());
    }

    @Test
    public void testSuffixMatch_SelectsLongestTail() {
        SimpleRuleStore store = createStore();
        // Two suffix candidates: */b/c and */a/b/c (longer tail)
        store.addRule(new ElementSelector(Arrays.asList("*", "b", "c")),
                () -> new DummyAction("short"));
        store.addRule(new ElementSelector(Arrays.asList("*", "a", "b", "c")),
                () -> new DummyAction("long"));
        // Path matches both; longest tail (4 parts) should win
        Supplier<Action> sup = store.matchActions(new ElementPath("x/a/b/c"));
        assertNotNull(sup);
        assertEquals("DummyAction[long]", sup.get().toString());
    }

    @Test
    public void testPrefixMatch_SelectsLongestPrefix() {
        SimpleRuleStore store = createStore();
        // Two prefixes: a/* and a/b/*
        store.addRule(new ElementSelector(Arrays.asList("a", "*")),
                () -> new DummyAction("shortPrefix"));
        store.addRule(new ElementSelector(Arrays.asList("a", "b", "*")),
                () -> new DummyAction("longPrefix"));
        // Path "a/b/c" matches both, longest (3 parts) wins
        Supplier<Action> sup = store.matchActions(new ElementPath("a/b/c"));
        assertNotNull(sup);
        assertEquals("DummyAction[full]", sup.get().toString()); // full match overrides prefix
        // Remove full rule to test prefix alone
        SimpleRuleStore store2 = createStore();
        store2.addRule(new ElementSelector(Arrays.asList("a", "*")),
                () -> new DummyAction("shortPrefix"));
        store2.addRule(new ElementSelector(Arrays.asList("a", "b", "*")),
                () -> new DummyAction("longPrefix"));
        Supplier<Action> sup2 = store2.matchActions(new ElementPath("a/b/c"));
        assertNotNull(sup2);
        assertEquals("DummyAction[longPrefix]", sup2.get().toString());
    }

    @Test
    public void testMiddleMatch_StarBothEnds() {
        SimpleRuleStore store = createStore();
        // Middle pattern * / mid / *
        store.addRule(new ElementSelector(Arrays.asList("*", "mid", "*")),
                () -> new DummyAction("middle"));
        // Path contains "mid" somewhere not at ends
        Supplier<Action> sup = store.matchActions(new ElementPath("x/mid/y"));
        assertNotNull(sup);
        assertEquals("DummyAction[middle]", sup.get().toString());

        // Path where "mid" is at start – should NOT match middle (needs both ends '*')
        assertNull(store.matchActions(new ElementPath("mid/y")));
    }

    // ----------------------------------------------------------------------
    // Test for addRule(String, actionClassName) – the method swallows
    // instantiation errors and does not register the rule.  We verify that
    // no exception propagates and that the store remains empty.
    // ----------------------------------------------------------------------
    @Test
    public void testAddRule_WithClassName_DoesNotThrowAndRegistersNothing() {
        SimpleRuleStore store = createStore();
        // Use a non‑existent class name to trigger OptionHelper error handling
        store.addRule(new ElementSelector("does/not/matter"), "com.example.NonExistentAction");
        // No rule should have been added; match should return null
        assertNull(store.matchActions(new ElementPath("does/not/matter")));
    }
}
