package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SimpleRuleStore}.
 *
 * The tests are written without any external mocking framework – a tiny
 * in‑memory {@link Context} implementation is provided, together with a
 * minimal concrete {@link Action} subclass used as rule payload.
 *
 * The suite covers:
 * <ul>
 *   <li>transparent path part handling (valid & invalid inputs)</li>
 *   <li>rule addition (normal & duplicate detection)</li>
 *   <li>matching logic: exact, suffix, prefix, middle and transparent‑removal fallback</li>
 *   <li>addRule(String) – class‑instantiation path (both successful and failing)</li>
 *   <li>toString representation</li>
 * </ul>
 */
public class SimpleRuleStoreTest {

    /** ----------------------------------------------------------------------
     *  Minimal stub implementation of {@link Context}.  Only the methods that
     *  are required by the code under test are implemented; all others return
     *  harmless defaults.
     *  ---------------------------------------------------------------------- */
    private static class DummyContext implements Context {
        private final Map<String, Object> objects = new HashMap<>();
        private final Map<String, String> properties = new HashMap<>();
        private final StatusManager statusManager = new StatusManager() {
            private final List<Status> list = new ArrayList<>();
            @Override public void add(Status status) { list.add(status); }
            @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }
            @Override public void addAll(List<Status> statusList) { list.addAll(statusList); }
            @Override public void addAll(StatusManager other) { list.addAll(other.getCopyOfStatusList()); }
            @Override public void addInfo(String msg) { /* no‑op */ }
            @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
            @Override public void addWarn(String msg) { /* no‑op */ }
            @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
            @Override public void addError(String msg) { /* no‑op */ }
            @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
        };

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** ----------------------------------------------------------------------
     *  Simple concrete {@link Action} used as the rule payload.
     *  ---------------------------------------------------------------------- */
    public static class DummyAction extends Action {
        @Override public void begin(ch.qos.logback.core.joran.spi.SaxEventInterpretationContext ic, String name,
                                    org.xml.sax.Attributes attributes) { /* no‑op */ }
        @Override public void end(ch.qos.logback.core.joran.spi.SaxEventInterpretationContext ic, String name) { /* no‑op */ }
    }

    /** Helper to create a Supplier that returns a new DummyAction each time. */
    private Supplier<Action> dummyActionSupplier() {
        return DummyAction::new;
    }

    /** ----------------------------------------------------------------------
     *  1. Transparent path part handling – valid inputs.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testAddTransparentPathPart_Valid() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());
        store.addTransparentPathPart("skip");
        store.addTransparentPathPart("   keep   ".trim()); // should be accepted after trim
        // No exception means success – internal list size should be 2
        // (cannot access the list directly, but we can indirectly verify via matching)
        ElementSelector selector = new ElementSelector("root/child");
        store.addRule(selector, dummyActionSupplier());

        // Path contains the transparent part "skip"
        ElementPath path = new ElementPath("root/skip/child");
        Supplier<Action> matched = store.matchActions(path);
        assertNotNull("Transparent part should be removed and rule matched", matched);
    }

    /** ----------------------------------------------------------------------
     *  2. Transparent path part handling – illegal arguments.
     *  ---------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPart_Null() {
        new SimpleRuleStore(new DummyContext()).addTransparentPathPart(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPart_Empty() {
        new SimpleRuleStore(new DummyContext()).addTransparentPathPart("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPart_OnlySpaces() {
        new SimpleRuleStore(new DummyContext()).addTransparentPathPart("   ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPart_ContainsSlash() {
        new SimpleRuleStore(new DummyContext()).addTransparentPathPart("foo/bar");
    }

    /** ----------------------------------------------------------------------
     *  3. Adding a rule with a Supplier – normal and duplicate detection.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testAddRule_Supplier_Normal() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());
        ElementSelector selector = new ElementSelector("a/b");
        store.addRule(selector, dummyActionSupplier());

        // Verify that the rule can be retrieved via exact match
        Supplier<Action> result = store.matchActions(new ElementPath("a/b"));
        assertNotNull("Rule added with supplier should be matched", result);
    }

    @Test(expected = IllegalStateException.class)
    public void testAddRule_Supplier_Duplicate() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());
        ElementSelector selector = new ElementSelector("a/b");
        store.addRule(selector, dummyActionSupplier());
        // second addition with same selector must fail
        store.addRule(selector, dummyActionSupplier());
    }

    /** ----------------------------------------------------------------------
     *  4. Matching – exact (full path) match has highest priority.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testMatchActions_ExactMatch() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());

        // Full path rule
        store.addRule(new ElementSelector("x/y/z"), dummyActionSupplier());

        // Suffix rule that could also match
        store.addRule(new ElementSelector("*/y/z"), dummyActionSupplier());

        // Prefix rule that could also match
        store.addRule(new ElementSelector("x/*"), dummyActionSupplier());

        Supplier<Action> matched = store.matchActions(new ElementPath("x/y/z"));
        // The exact rule must win; we verify that the selector of the chosen rule
        // is the full‑path selector by checking the internal map via reflection.
        // Since the map is private we rely on the fact that the exact rule is
        // the only one that returns a non‑null result from fullPathMatch().
        assertNotNull("Exact match must be found", matched);
    }

    /** ----------------------------------------------------------------------
     *  5. Suffix match – pattern “*/b/c”.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testMatchActions_SuffixMatch() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());
        ElementSelector suffixSelector = new ElementSelector("*/b/c");
        store.addRule(suffixSelector, dummyActionSupplier());

        // Path that ends with b/c
        Supplier<Action> matched = store.matchActions(new ElementPath("a/b/c"));
        assertNotNull("Suffix match should succeed", matched);
    }

    /** ----------------------------------------------------------------------
     *  6. Prefix match – pattern “a/*”.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testMatchActions_PrefixMatch() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());
        ElementSelector prefixSelector = new ElementSelector("a/*");
        store.addRule(prefixSelector, dummyActionSupplier());

        // Path that starts with a/
        Supplier<Action> matched = store.matchActions(new ElementPath("a/b/c"));
        assertNotNull("Prefix match should succeed", matched);
    }

    /** ----------------------------------------------------------------------
     *  7. Middle match – pattern “*/mid/*”.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testMatchActions_MiddleMatch() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());
        ElementSelector middleSelector = new ElementSelector("*/mid/*");
        store.addRule(middleSelector, dummyActionSupplier());

        Supplier<Action> matched = store.matchActions(new ElementPath("first/mid/last"));
        assertNotNull("Middle match should succeed", matched);
    }

    /** ----------------------------------------------------------------------
     *  8. Transparent part removal fallback – rule exists only after cleaning.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testMatchActions_TransparentRemovalFallback() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());
        store.addTransparentPathPart("skipMe");
        // Rule that does NOT contain the transparent part
        store.addRule(new ElementSelector("root/leaf"), dummyActionSupplier());

        // Path includes the transparent part in the middle
        ElementPath path = new ElementPath("root/skipMe/leaf");
        Supplier<Action> result = store.matchActions(path);
        assertNotNull("Match should succeed after transparent part removal", result);
    }

    /** ----------------------------------------------------------------------
     *  9. addRule(String) – successful class instantiation path.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testAddRule_ByClassName_SuccessfulInstantiation() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());
        // Fully qualified name of the DummyAction defined inside this test class
        String className = DummyAction.class.getName();

        // The method catches all exceptions internally, so we just verify that
        // it does not throw and that a rule *is not* added (the original code
        // has the addRule call commented out). Matching therefore returns null.
        store.addRule(new ElementSelector("some/path"), className);
        Supplier<Action> matched = store.matchActions(new ElementPath("some/path"));
        assertNull("Because addRule(String) does not store the rule, match should be null", matched);
    }

    /** ----------------------------------------------------------------------
     *  10. addRule(String) – class not found (error handling path).
     *  ---------------------------------------------------------------------- */
    @Test
    public void testAddRule_ByClassName_ClassNotFound() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());
        String bogusClass = "non.existent.FooBar";

        // No exception should propagate; the method logs an error internally.
        store.addRule(new ElementSelector("any"), bogusClass);
        // Still no rule stored.
        assertNull("Match must be null when class cannot be instantiated", store.matchActions(new ElementPath("any")));
    }

    /** ----------------------------------------------------------------------
     *  11. toString – contains the internal rule map representation.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testToString_IncludesRules() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());
        ElementSelector selector = new ElementSelector("alpha/beta");
        store.addRule(selector, dummyActionSupplier());

        String representation = store.toString();
        assertTrue("toString should contain selector's string representation",
                representation.contains(selector.toString()));
        assertTrue("toString should contain the class name SimpleRuleStore",
                representation.startsWith("SimpleRuleStore"));
    }
}
