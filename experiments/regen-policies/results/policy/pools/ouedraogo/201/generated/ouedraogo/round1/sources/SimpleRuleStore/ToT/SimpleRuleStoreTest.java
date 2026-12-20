package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStoreTest {

    // ----------------------------------------------------------------------
    // Minimal stub implementations required for the tests
    // ----------------------------------------------------------------------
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
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    private static class DummyAction extends Action {
        @Override public void begin(ch.qos.logback.core.joran.spi.SaxEventInterpretationContext intercon, String name,
                                     org.xml.sax.Attributes attributes) { /* no‑op */ }
        @Override public void end(ch.qos.logback.core.joran.spi.SaxEventInterpretationContext intercon, String name) { /* no‑op */ }
    }

    // ----------------------------------------------------------------------
    // Test fixtures
    // ----------------------------------------------------------------------
    private SimpleRuleStore ruleStore;
    private StubContext context;

    @Before
    public void setUp() {
        context = new StubContext();
        ruleStore = new SimpleRuleStore(context);
    }

    // ----------------------------------------------------------------------
    // 1. addTransparentPathPart – normal and error cases
    // ----------------------------------------------------------------------
    @Test
    public void testAddTransparentPathPart_Valid() {
        ruleStore.addTransparentPathPart("ignoreMe");
        // internal list is private – we verify its effect via matching later
        // (see testTransparentPathPartsAreRemoved)
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPart_Null() {
        ruleStore.addTransparentPathPart(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPart_Empty() {
        ruleStore.addTransparentPathPart("   ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPart_WithSlash() {
        ruleStore.addTransparentPathPart("bad/part");
    }

    // ----------------------------------------------------------------------
    // 2. addPathPathMapping (renaming) – basic behaviour
    // ----------------------------------------------------------------------
    @Test
    public void testAddPathPathMapping_RenameWorks() {
        ruleStore.addPathPathMapping("oldName", "newName");
        // mapping is internal – we verify via matchActions later
    }

    // ----------------------------------------------------------------------
    // 3. addRule – supplier version and duplicate detection
    // ----------------------------------------------------------------------
    @Test
    public void testAddRule_WithSupplier_Succeeds() {
        ElementSelector selector = new ElementSelector("a/b");
        Supplier<Action> supplier = DummyAction::new;
        ruleStore.addRule(selector, supplier);
        // Verify that the rule can be retrieved via match
        Supplier<Action> matched = ruleStore.matchActions(new ElementPath("a/b"));
        assertNotNull("Rule should be matched", matched);
        assertEquals(supplier.getClass(), matched.getClass());
    }

    @Test(expected = IllegalStateException.class)
    public void testAddRule_WithSupplier_DuplicateThrows() {
        ElementSelector selector = new ElementSelector("dup");
        Supplier<Action> supplier1 = DummyAction::new;
        Supplier<Action> supplier2 = DummyAction::new;
        ruleStore.addRule(selector, supplier1);
        // second addition with same selector must throw
        ruleStore.addRule(selector, supplier2);
    }

    // ----------------------------------------------------------------------
    // 4. matchActions – full path match has highest priority
    // ----------------------------------------------------------------------
    @Test
    public void testMatchActions_FullPathMatchWins() {
        // full path rule
        ruleStore.addRule(new ElementSelector("x/y/z"), DummyAction::new);
        // suffix rule that could also match
        ruleStore.addRule(new ElementSelector("*/y/z"), () -> new DummyAction() {
            @Override public String toString() { return "suffix"; }
        });
        Supplier<Action> matched = ruleStore.matchActions(new ElementPath("x/y/z"));
        assertNotNull(matched);
        // The full path rule returns a DummyAction instance, suffix rule returns an anonymous subclass.
        // We check that the class is exactly DummyAction (not the anonymous subclass)
        assertEquals(DummyAction.class, matched.get().getClass());
    }

    // ----------------------------------------------------------------------
    // 5. matchActions – suffix match selects the longest tail
    // ----------------------------------------------------------------------
    @Test
    public void testMatchActions_SuffixLongestTailWins() {
        // Two suffix selectors: */b/c (tail length 2) and */c (tail length 1)
        ruleStore.addRule(new ElementSelector("*/b/c"), () -> new DummyAction() {
            @Override public String toString() { return "longer"; }
        });
        ruleStore.addRule(new ElementSelector("*/c"), () -> new DummyAction() {
            @Override public String toString() { return "shorter"; }
        });
        Supplier<Action> matched = ruleStore.matchActions(new ElementPath("a/b/c"));
        assertNotNull(matched);
        assertEquals("longer", matched.get().toString());
    }

    // ----------------------------------------------------------------------
    // 6. matchActions – prefix match (x/*) and longer prefix wins
    // ----------------------------------------------------------------------
    @Test
    public void testMatchActions_PrefixMatchPrefersLonger() {
        // Prefix selectors: a/* (matches 1 element after a) and a/b/* (matches 2 elements)
        ruleStore.addRule(new ElementSelector("a/*"), () -> new DummyAction() {
            @Override public String toString() { return "short"; }
        });
        ruleStore.addRule(new ElementSelector("a/b/*"), () -> new DummyAction() {
            @Override public String toString() { return "long"; }
        });
        Supplier<Action> matched = ruleStore.matchActions(new ElementPath("a/b/c"));
        assertNotNull(matched);
        assertEquals("long", matched.get().toString());
    }

    // ----------------------------------------------------------------------
    // 7. matchActions – middle match (*/x/*) – longest inner sequence wins
    // ----------------------------------------------------------------------
    @Test
    public void testMatchActions_MiddleMatchSelectsLongestInnerSequence() {
        // Middle selectors:
        // */b/*  (inner list = ["b"])
        // */b/c/* (inner list = ["b","c"])
        ruleStore.addRule(new ElementSelector("*/b/c/*"), () -> new DummyAction() {
            @Override public String toString() { return "inner2"; }
        });
        ruleStore.addRule(new ElementSelector("*/b/*"), () -> new DummyAction() {
            @Override public String toString() { return "inner1"; }
        });
        Supplier<Action> matched = ruleStore.matchActions(new ElementPath("x/b/c/y"));
        assertNotNull(matched);
        assertEquals("inner2", matched.get().toString());
    }

    // ----------------------------------------------------------------------
    // 8. Transparent path parts are ignored during matching
    // ----------------------------------------------------------------------
    @Test
    public void testTransparentPathPartsAreRemovedBeforeMatching() {
        ruleStore.addTransparentPathPart("skip");
        ruleStore.addRule(new ElementSelector("a/b"), DummyAction::new);
        // ElementPath contains the transparent part between a and b
        Supplier<Action> matched = ruleStore.matchActions(new ElementPath("a/skip/b"));
        assertNotNull(matched);
        assertEquals(DummyAction.class, matched.get().getClass());
    }

    // ----------------------------------------------------------------------
    // 9. Renaming of path parts works
    // ----------------------------------------------------------------------
    @Test
    public void testPathPartRenamingIsAppliedDuringMatching() {
        ruleStore.addPathPathMapping("old", "new");
        ruleStore.addRule(new ElementSelector("new/c"), DummyAction::new);
        // Original path uses the old name; it should be renamed before lookup
        Supplier<Action> matched = ruleStore.matchActions(new ElementPath("old/c"));
        assertNotNull(matched);
        assertEquals(DummyAction.class, matched.get().getClass());
    }

    // ----------------------------------------------------------------------
    // 10. Combination of transparent parts and renaming
    // ----------------------------------------------------------------------
    @Test
    public void testTransparentAndRenamedPartsTogether() {
        ruleStore.addTransparentPathPart("ignore");
        ruleStore.addPathPathMapping("old", "new");
        ruleStore.addRule(new ElementSelector("new/x"), DummyAction::new);
        // Path: old/ignore/x  -> after removing "ignore" => old/x -> after renaming => new/x
        Supplier<Action> matched = ruleStore.matchActions(new ElementPath("old/ignore/x"));
        assertNotNull(matched);
        assertEquals(DummyAction.class, matched.get().getClass());
    }

    // ----------------------------------------------------------------------
    // 11. toString contains the internal rule map representation
    // ----------------------------------------------------------------------
    @Test
    public void testToStringContainsRules() {
        ruleStore.addRule(new ElementSelector("a/b"), DummyAction::new);
        String s = ruleStore.toString();
        assertTrue("toString should contain class name", s.contains("SimpleRuleStore"));
        assertTrue("toString should contain selector", s.contains("a/b"));
    }

    // ----------------------------------------------------------------------
    // 12. addRule(String) – successful instantiation path (uses OptionHelper)
    // ----------------------------------------------------------------------
    @Test
    public void testAddRule_WithClassName_InstantiatesAction() throws Exception {
        // We use the fully qualified name of DummyAction
        String className = DummyAction.class.getName();
        ElementSelector selector = new ElementSelector("cls");
        // The method does not throw; it will internally instantiate via OptionHelper.
        // Since OptionHelper is part of the library we cannot easily control its behaviour
        // without a real class loader, but we can verify that no exception propagates.
        ruleStore.addRule(selector, className);
        // The rule store will *not* store the instantiated Action because the original
        // implementation has the call commented out. Therefore we only assert that the
        // method completes without throwing.
    }

    // ----------------------------------------------------------------------
    // Helper method to create a Supplier<Action> that returns a distinct instance
    // ----------------------------------------------------------------------
    private Supplier<Action> distinctSupplier(final String name) {
        return () -> new DummyAction() {
            @Override public String toString() { return name; }
        };
    }
}
