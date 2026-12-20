package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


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

public class SimpleRuleStoreTest {

    /** --------------------------------------------------------------------
     *  Minimal stub implementations required for the tests.
     *  --------------------------------------------------------------------
     */

    /** A very small {@link Context} implementation – only the methods that are
     *  used by {@link SimpleRuleStore} (i.e. {@code setContext}/ {@code getContext})
     *  need to return sensible defaults. */
    private static class StubContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "stub"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return getExecutorService(); }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Simple concrete {@link Action} so that we can create a {@link Supplier}
     *  for it. All abstract methods are no‑ops – they are never invoked by the
     *  rule‑store logic under test. */
    private static class DummyAction extends Action {
        @Override public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) { }
        @Override public void end(SaxEventInterpretationContext intercon, String name) { }
    }

    /** Helper to build an {@link ElementPath} from a var‑args list of parts. */
    private static ElementPath path(String... parts) {
        return new ElementPath(Arrays.asList(parts));
    }

    /** Helper to build an {@link ElementSelector} from a var‑args list of parts. */
    private static ElementSelector selector(String... parts) {
        return new ElementSelector(Arrays.asList(parts));
    }

    /** --------------------------------------------------------------------
     *  1. Tests for {@code addTransparentPathPart}
     *  --------------------------------------------------------------------
     */

    @Test
    public void testAddTransparentPathPart_Valid() {
        SimpleRuleStore store = new SimpleRuleStore(new StubContext());
        store.addTransparentPathPart("ignore");
        // No exception – we also verify that the internal list contains the part
        assertTrue(store.transparentPathParts.contains("ignore"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPart_Null() {
        SimpleRuleStore store = new SimpleRuleStore(new StubContext());
        store.addTransparentPathPart(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPart_Empty() {
        SimpleRuleStore store = new SimpleRuleStore(new StubContext());
        store.addTransparentPathPart("   ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPart_ContainsSlash() {
        SimpleRuleStore store = new SimpleRuleStore(new StubContext());
        store.addTransparentPathPart("foo/bar");
    }

    /** --------------------------------------------------------------------
     *  2. Tests for {@code addPathPathMapping} together with rename logic.
     *  --------------------------------------------------------------------
     */

    @Test
    public void testPathRenaming() {
        SimpleRuleStore store = new SimpleRuleStore(new StubContext());

        // rule expects the *renamed* part
        Supplier<Action> sup = DummyAction::new;
        store.addRule(selector("root", "newName"), sup);

        // map original -> new
        store.addPathPathMapping("oldName", "newName");

        // element path uses the original name
        ElementPath path = path("root", "oldName");
        Supplier<Action> result = store.matchActions(path);
        assertSame("Renamed path part should lead to the rule being found", sup, result);
    }

    /** --------------------------------------------------------------------
     *  3. Full‑path match has highest priority.
     *  --------------------------------------------------------------------
     */

    @Test
    public void testFullPathMatchWinsOverOthers() {
        SimpleRuleStore store = new SimpleRuleStore(new StubContext());

        Supplier<Action> fullSup = () -> new DummyAction();
        Supplier<Action> suffixSup = () -> new DummyAction();
        Supplier<Action> prefixSup = () -> new DummyAction();

        // Full match selector
        store.addRule(selector("a", "b", "c"), fullSup);
        // Suffix selector */b/c
        store.addRule(selector(SimpleRuleStore.KLEENE_STAR, "b", "c"), suffixSup);
        // Prefix selector a/*
        store.addRule(selector("a", SimpleRuleStore.KLEENE_STAR), prefixSup);

        ElementPath path = path("a", "b", "c");
        Supplier<Action> matched = store.matchActions(path);
        assertSame("Exact full‑path rule must be selected", fullSup, matched);
    }

    /** --------------------------------------------------------------------
     *  4. Suffix match – longest tail wins.
     *  --------------------------------------------------------------------
     */

    @Test
    public void testSuffixMatchPrefersLongestTail() {
        SimpleRuleStore store = new SimpleRuleStore(new StubContext());

        Supplier<Action> shortSup = () -> new DummyAction();   // */c
        Supplier<Action> longSup = () -> new DummyAction();    // */b/c

        store.addRule(selector(SimpleRuleStore.KLEENE_STAR, "c"), shortSup);
        store.addRule(selector(SimpleRuleStore.KLEENE_STAR, "b", "c"), longSup);

        ElementPath path = path("x", "b", "c");
        Supplier<Action> matched = store.matchActions(path);
        assertSame("Longer suffix (*/b/c) must be chosen", longSup, matched);
    }

    /** --------------------------------------------------------------------
     *  5. Prefix match – longest prefix wins.
     *  --------------------------------------------------------------------
     */

    @Test
    public void testPrefixMatchPrefersLongestPrefix() {
        SimpleRuleStore store = new SimpleRuleStore(new StubContext());

        Supplier<Action> shortSup = () -> new DummyAction();   // a/*
        Supplier<Action> longSup = () -> new DummyAction();    // a/b/*

        store.addRule(selector("a", SimpleRuleStore.KLEENE_STAR), shortSup);
        store.addRule(selector("a", "b", SimpleRuleStore.KLEENE_STAR), longSup);

        ElementPath path = path("a", "b", "c", "d");
        Supplier<Action> matched = store.matchActions(path);
        assertSame("Longer prefix (a/b/*) must be chosen", longSup, matched);
    }

    /** --------------------------------------------------------------------
     *  6. Middle match – longest middle part wins.
     *  --------------------------------------------------------------------
     */

    @Test
    public void testMiddleMatchPrefersLongestMiddle() {
        SimpleRuleStore store = new SimpleRuleStore(new StubContext());

        Supplier<Action> shortSup = () -> new DummyAction();   // */c/*
        Supplier<Action> longSup = () -> new DummyAction();    // */c/d/*

        store.addRule(selector(SimpleRuleStore.KLEENE_STAR, "c", SimpleRuleStore.KLEENE_STAR), shortSup);
        store.addRule(selector(SimpleRuleStore.KLEENE_STAR, "c", "d", SimpleRuleStore.KLEENE_STAR), longSup);

        ElementPath path = path("x", "c", "d", "y");
        Supplier<Action> matched = store.matchActions(path);
        assertSame("Longer middle selector (* /c/d/*) must be chosen", longSup, matched);
    }

    /** --------------------------------------------------------------------
     *  7. Transparent path parts are removed before matching.
     *  --------------------------------------------------------------------
     */

    @Test
    public void testTransparentPathPartsAreIgnoredDuringMatch() {
        SimpleRuleStore store = new SimpleRuleStore(new StubContext());

        // Rule that would match "a/b"
        Supplier<Action> sup = () -> new DummyAction();
        store.addRule(selector("a", "b"), sup);

        // Declare "ignore" as transparent
        store.addTransparentPathPart("ignore");

        // Path contains the transparent part in the middle
        ElementPath path = path("a", "ignore", "b");
        Supplier<Action> matched = store.matchActions(path);
        assertSame("Transparent part should be stripped, allowing match", sup, matched);
    }

    /** --------------------------------------------------------------------
     *  8. toString contains expected substrings.
     *  --------------------------------------------------------------------
     */

    @Test
    public void testToStringContainsRulesAndClassName() {
        SimpleRuleStore store = new SimpleRuleStore(new StubContext());

        Supplier<Action> sup = () -> new DummyAction();
        store.addRule(selector("x", "y"), sup);

        String str = store.toString();
        assertThat(str, Matchers.containsString("SimpleRuleStore"));
        assertThat(str, Matchers.containsString("x"));
        assertThat(str, Matchers.containsString("y"));
    }

    /** --------------------------------------------------------------------
     *  9. Adding a rule with an already‑used selector throws IllegalStateException.
     *  --------------------------------------------------------------------
     */

    @Test(expected = IllegalStateException.class)
    public void testAddRuleDuplicateSelectorThrows() {
        SimpleRuleStore store = new SimpleRuleStore(new StubContext());

        Supplier<Action> first = () -> new DummyAction();
        Supplier<Action> second = () -> new DummyAction();

        ElementSelector sel = selector("dup", "selector");
        store.addRule(sel, first);
        // second attempt with same selector – should fail
        store.addRule(sel, second);
    }

    /** --------------------------------------------------------------------
     *  10. matchActions returns null when nothing matches.
     *  --------------------------------------------------------------------
     */

    @Test
    public void testMatchActionsReturnsNullWhenNoRuleMatches() {
        SimpleRuleStore store = new SimpleRuleStore(new StubContext());

        // No rules have been added
        ElementPath path = path("nothing", "matches");
        assertNull("When no rule matches, null must be returned", store.matchActions(path));
    }
}
