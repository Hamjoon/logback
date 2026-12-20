package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.junit.Before;

import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;
import java.util.Map;
import java.util.HashMap;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SimpleRuleStore}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public API methods (constructor, addTransparentPathPart, addPathPathMapping,
 *       addRule (both overloads), matchActions, toString).</li>
 *   <li>Typical use cases as well as edge‑cases and expected exception handling.</li>
 *   <li>Matching logic (exact, suffix, prefix, middle) together with transparent
 *       path part removal and path‑part renaming.</li>
 * </ul>
 *
 * No external mocking frameworks are used – only tiny concrete stub
 * implementations of {@link Context} and {@link Action} are provided.
 */
public class SimpleRuleStoreTest {

    /** Minimal {@link Context} implementation required for the tests. */
    private static class DummyContext implements Context {
        private final Map<String, Object> objects = new HashMap<>();
        private final Map<String, String> properties = new HashMap<>();
        private final DummyStatusManager statusManager = new DummyStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Minimal {@link StatusManager} – does nothing, only satisfies the interface. */
    private static class DummyStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public void add(Status status, int i) {}
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(); }
        @Override public List<Status> getCopyOfStatusList(int i) { return new ArrayList<>(); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, String s) {}
        @Override public void add(Status status, int i, String s) {}
    }

    /** Simple concrete {@link Action} used as a rule payload. */
    private static class DummyAction extends Action {
        DummyAction(Context ctx) { setContext(ctx); }
        @Override public void begin(Object intercon, String name, org.xml.sax.Attributes attributes) {}
        @Override public void end(Object intercon, String name) {}
    }

    private SimpleRuleStore ruleStore;
    private DummyContext context;

    @Before
    public void setUp() {
        context = new DummyContext();
        ruleStore = new SimpleRuleStore(context);
    }

    /* ---------------------------------------------------------------------- */
    /*  1.  Public method signatures (extracted for reference)               */
    /* ---------------------------------------------------------------------- */
    //   SimpleRuleStore(Context context)
    //   void addTransparentPathPart(String pathPart)
    //   void addPathPathMapping(String originalName, String modifiedName)
    //   void addRule(ElementSelector elementSelector, Supplier<Action> actionSupplier)
    //   void addRule(ElementSelector elementSelector, String actionClassName)
    //   Supplier<Action> matchActions(ElementPath elementPath)
    //   String toString()

    /* ---------------------------------------------------------------------- */
    /*  2.  Basic functionality tests                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAddTransparentPathPart_Valid() {
        ruleStore.addTransparentPathPart("foo");
        // The transparent part should be ignored during matching.
        // Add a rule for selector "bar" and verify that element path "foo/bar"
        // matches after the transparent part is stripped.
        ElementSelector selector = new ElementSelector("bar");
        Supplier<Action> supplier = () -> new DummyAction(context);
        ruleStore.addRule(selector, supplier);

        ElementPath path = new ElementPath("foo/bar");
        Supplier<Action> result = ruleStore.matchActions(path);
        assertNotNull("Transparent part should be removed and rule matched", result);
        assertSame(supplier, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPart_Null() {
        ruleStore.addTransparentPathPart(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPart_Empty() {
        ruleStore.addTransparentPathPart("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPart_OnlySpaces() {
        ruleStore.addTransparentPathPart("   ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPart_ContainsSlash() {
        ruleStore.addTransparentPathPart("a/b");
    }

    @Test
    public void testAddPathPathMapping_RenamesDuringMatch() {
        // rename "old" -> "new"
        ruleStore.addPathPathMapping("old", "new");

        // rule is registered for the renamed name
        ElementSelector selector = new ElementSelector("new");
        Supplier<Action> supplier = () -> new DummyAction(context);
        ruleStore.addRule(selector, supplier);

        // match using the original name; rename should happen internally
        ElementPath path = new ElementPath("old");
        Supplier<Action> result = ruleStore.matchActions(path);
        assertNotNull("Renamed path part should allow matching", result);
        assertSame(supplier, result);
    }

    @Test
    public void testAddRule_WithSupplier_Succeeds() {
        ElementSelector selector = new ElementSelector("a/b");
        Supplier<Action> supplier = () -> new DummyAction(context);
        ruleStore.addRule(selector, supplier);

        // Confirm that the rule can be retrieved via exact match
        Supplier<Action> fetched = ruleStore.matchActions(new ElementPath("a/b"));
        assertNotNull(fetched);
        assertSame(supplier, fetched);
    }

    @Test(expected = IllegalStateException.class)
    public void testAddRule_DuplicateSelector_Throws() {
        ElementSelector selector = new ElementSelector("dup");
        Supplier<Action> s1 = () -> new DummyAction(context);
        Supplier<Action> s2 = () -> new DummyAction(context);
        ruleStore.addRule(selector, s1);
        // second addition with same selector must fail
        ruleStore.addRule(selector, s2);
    }

    @Test
    public void testAddRule_WithClassName_NonExistentClass_IsHandledGracefully() {
        // The class name does not exist; the method should swallow the exception
        // and simply not add a rule (no IllegalStateException should be thrown).
        ElementSelector selector = new ElementSelector("x/y");
        ruleStore.addRule(selector, "non.existent.ClassName");
        // Since the rule was not added, matching should return null.
        assertNull(ruleStore.matchActions(new ElementPath("x/y")));
    }

    @Test
    public void testMatchExact_HighestPriority() {
        Supplier<Action> exactSupplier = () -> new DummyAction(context);
        ruleStore.addRule(new ElementSelector("a/b/c"), exactSupplier);
        // also add a suffix rule that could match the same path
        Supplier<Action> suffixSupplier = () -> new DummyAction(context);
        ruleStore.addRule(new ElementSelector("*/b/c"), suffixSupplier);

        Supplier<Action> result = ruleStore.matchActions(new ElementPath("a/b/c"));
        assertSame("Exact match must win over suffix match", exactSupplier, result);
    }

    @Test
    public void testMatchSuffix_LongestTailWins() {
        // selector */b/c   (tail length 2)
        Supplier<Action> longer = () -> new DummyAction(context);
        ruleStore.addRule(new ElementSelector("*/b/c"), longer);
        // selector */c   (tail length 1)
        Supplier<Action> shorter = () -> new DummyAction(context);
        ruleStore.addRule(new ElementSelector("*/c"), shorter);

        Supplier<Action> result = ruleStore.matchActions(new ElementPath("x/b/c"));
        assertSame("Longest suffix (tail) must be selected", longer, result);
    }

    @Test
    public void testMatchPrefix_LongestPrefixWins() {
        // selector a/*   (prefix length 1)
        Supplier<Action> shortPrefix = () -> new DummyAction(context);
        ruleStore.addRule(new ElementSelector("a/*"), shortPrefix);
        // selector a/b/*   (prefix length 2)
        Supplier<Action> longPrefix = () -> new DummyAction(context);
        ruleStore.addRule(new ElementSelector("a/b/*"), longPrefix);

        Supplier<Action> result = ruleStore.matchActions(new ElementPath("a/b/c"));
        assertSame("Longest prefix must be selected", longPrefix, result);
    }

    @Test
    public void testMatchMiddle_KleeneStarBothEnds() {
        // selector */mid/*   (middle part "mid")
        Supplier<Action> middleSupplier = () -> new DummyAction(context);
        ruleStore.addRule(new ElementSelector("*/mid/*"), middleSupplier);

        Supplier<Action> result = ruleStore.matchActions(new ElementPath("x/mid/y"));
        assertSame("Middle match should be found", middleSupplier, result);
    }

    @Test
    public void testMatchActions_NoRule_ReturnsNull() {
        Supplier<Action> result = ruleStore.matchActions(new ElementPath("nothing/here"));
        assertNull("When no rule matches, null must be returned", result);
    }

    @Test
    public void testToString_ContainsRulesInfo() {
        Supplier<Action> sup = () -> new DummyAction(context);
        ruleStore.addRule(new ElementSelector("p/q"), sup);
        String s = ruleStore.toString();
        assertNotNull(s);
        assertThat(s, Matchers.containsString("SimpleRuleStore"));
        assertThat(s, Matchers.containsString("p/q"));
    }

    /* ---------------------------------------------------------------------- */
    /*  3.  Combined scenarios – transparent parts + renaming               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testMatchWithTransparentAndRenaming() {
        // Transparent part "t"
        ruleStore.addTransparentPathPart("t");
        // Renaming: "old" -> "new"
        ruleStore.addPathPathMapping("old", "new");

        // Rule is defined for selector "new"
        Supplier<Action> supplier = () -> new DummyAction(context);
        ruleStore.addRule(new ElementSelector("new"), supplier);

        // Path that contains both a transparent part and a name that must be renamed
        ElementPath path = new ElementPath("t/old");
        Supplier<Action> result = ruleStore.matchActions(path);
        assertNotNull(result);
        assertSame(supplier, result);
    }

    /* ---------------------------------------------------------------------- */
    /*  4.  Helper methods (none needed – all logic exercised directly)      */
    /* ---------------------------------------------------------------------- */
}
