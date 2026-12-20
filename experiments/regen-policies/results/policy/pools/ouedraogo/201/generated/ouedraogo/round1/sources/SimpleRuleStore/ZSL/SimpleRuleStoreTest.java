package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SimpleRuleStore}.
 */
public class SimpleRuleStoreTest {

    /** A very small {@link Context} implementation used only for the tests. */
    private static class MinimalContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "minimal"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple concrete {@link Action} used for rule matching. */
    private static class TestAction extends Action {
        @Override public void begin(SaxEventInterpretationContext intercon, String name,
                                    org.xml.sax.Attributes attributes) {}
        @Override public void end(SaxEventInterpretationContext intercon, String name) {}
    }

    private SimpleRuleStore ruleStore;
    private MinimalContext context;

    @Before
    public void setUp() {
        context = new MinimalContext();
        ruleStore = new SimpleRuleStore(context);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for addTransparentPathPart                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddTransparentPathPart_Valid() {
        ruleStore.addTransparentPathPart("ignoreMe");
        // Build a rule that would normally match "root/child"
        ElementSelector selector = new ElementSelector("root/child");
        Supplier<Action> supplier = () -> new TestAction();
        ruleStore.addRule(selector, supplier);

        // Path contains the transparent part; it should be ignored and still match
        ElementPath path = new ElementPath("root/ignoreMe/child");
        Supplier<Action> matched = ruleStore.matchActions(path);
        assertNotNull("Transparent part should be ignored and rule matched", matched);
        assertSame("Returned supplier must be the one we registered", supplier, matched);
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
    public void testAddTransparentPathPart_ContainsSlash() {
        ruleStore.addTransparentPathPart("bad/part");
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for addPathPathMapping (renaming)                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddPathPathMapping_RenamesCorrectly() {
        // rename "oldName" -> "newName"
        ruleStore.addPathPathMapping("oldName", "newName");

        // rule expecting "newName"
        ElementSelector selector = new ElementSelector("root/newName");
        Supplier<Action> supplier = () -> new TestAction();
        ruleStore.addRule(selector, supplier);

        // path uses the original name; after renaming it should match
        ElementPath path = new ElementPath("root/oldName");
        Supplier<Action> matched = ruleStore.matchActions(path);
        assertNotNull("Renamed path part should allow matching", matched);
        assertSame(supplier, matched);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for addRule with Supplier and duplicate handling               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddRule_Supplier_Successful() {
        ElementSelector selector = new ElementSelector("a/b");
        Supplier<Action> supplier = () -> new TestAction();
        ruleStore.addRule(selector, supplier);

        // retrieving should give the same supplier
        Supplier<Action> retrieved = ruleStore.matchActions(new ElementPath("a/b"));
        assertNotNull(retrieved);
        assertSame(supplier, retrieved);
    }

    @Test(expected = IllegalStateException.class)
    public void testAddRule_Supplier_DuplicateThrows() {
        ElementSelector selector = new ElementSelector("dup/path");
        Supplier<Action> first = () -> new TestAction();
        Supplier<Action> second = () -> new TestAction();

        ruleStore.addRule(selector, first);
        // second addition with same selector must throw
        ruleStore.addRule(selector, second);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for matchActions – different pattern types                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMatchActions_ExactMatchHasHighestPriority() {
        // exact rule
        ElementSelector exact = new ElementSelector("x/y/z");
        Supplier<Action> exactSup = () -> new TestAction();
        ruleStore.addRule(exact, exactSup);

        // suffix rule that would also match
        ElementSelector suffix = new ElementSelector("*/y/z");
        Supplier<Action> suffixSup = () -> new TestAction();
        ruleStore.addRule(suffix, suffixSup);

        // prefix rule that would also match
        ElementSelector prefix = new ElementSelector("x/*");
        Supplier<Action> prefixSup = () -> new TestAction();
        ruleStore.addRule(prefix, prefixSup);

        // middle rule that would also match
        ElementSelector middle = new ElementSelector("*/y/*");
        Supplier<Action> middleSup = () -> new TestAction();
        ruleStore.addRule(middle, middleSup);

        ElementPath path = new ElementPath("x/y/z");
        Supplier<Action> matched = ruleStore.matchActions(path);
        assertNotNull(matched);
        assertSame("Exact match must win over other patterns", exactSup, matched);
    }

    @Test
    public void testMatchActions_SuffixMatchSelected() {
        // Suffix pattern with longer tail should win
        ElementSelector suffixShort = new ElementSelector("*/b/c");
        Supplier<Action> shortSup = () -> new TestAction();
        ruleStore.addRule(suffixShort, shortSup);

        ElementSelector suffixLong = new ElementSelector("*/a/b/c");
        Supplier<Action> longSup = () -> new TestAction();
        ruleStore.addRule(suffixLong, longSup);

        ElementPath path = new ElementPath("x/a/b/c");
        Supplier<Action> matched = ruleStore.matchActions(path);
        assertNotNull(matched);
        assertSame("Longer suffix (tail) must win", longSup, matched);
    }

    @Test
    public void testMatchActions_PrefixMatchSelected() {
        // Prefix pattern where longer prefix wins
        ElementSelector prefixShort = new ElementSelector("x/*");
        Supplier<Action> shortSup = () -> new TestAction();
        ruleStore.addRule(prefixShort, shortSup);

        ElementSelector prefixLong = new ElementSelector("x/y/*");
        Supplier<Action> longSup = () -> new TestAction();
        ruleStore.addRule(prefixLong, longSup);

        ElementPath path = new ElementPath("x/y/z");
        Supplier<Action> matched = ruleStore.matchActions(path);
        assertNotNull(matched);
        assertSame("Longer prefix must win", longSup, matched);
    }

    @Test
    public void testMatchActions_MiddleMatchSelected() {
        // Middle pattern: */mid/* should match
        ElementSelector middle = new ElementSelector("*/mid/*");
        Supplier<Action> middleSup = () -> new TestAction();
        ruleStore.addRule(middle, middleSup);

        // A more specific middle pattern
        ElementSelector middleLong = new ElementSelector("*/mid/inner/*");
        Supplier<Action> middleLongSup = () -> new TestAction();
        ruleStore.addRule(middleLong, middleLongSup);

        ElementPath path = new ElementPath("start/mid/inner/end");
        Supplier<Action> matched = ruleStore.matchActions(path);
        assertNotNull(matched);
        assertSame("More specific middle pattern must win", middleLongSup, matched);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for toString                                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToString_IncludesClassNameAndRules() {
        // add a rule to make the string non‑empty
        ElementSelector selector = new ElementSelector("foo/bar");
        Supplier<Action> sup = () -> new TestAction();
        ruleStore.addRule(selector, sup);

        String s = ruleStore.toString();
        assertNotNull(s);
        assertTrue("toString should contain class name", s.contains("SimpleRuleStore"));
        assertTrue("toString should contain 'rules ='", s.contains("rules ="));
    }
}
