package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStoreTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes                                                       */
    /* --------------------------------------------------------------------- */

    /** Minimal stub implementation of {@link Context}. Only the methods used by
     *  SimpleRuleStore (directly or indirectly) are implemented. All other
     *  methods return harmless defaults. */
    private static class DummyContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Very small concrete {@link Action} implementation – the abstract methods are
     *  no‑ops because the tests never invoke them. */
    private static class DummyAction extends Action {
        @Override public void begin(ch.qos.logback.core.joran.spi.SaxEventInterpretationContext intercon, String name,
                                    org.xml.sax.Attributes attributes) {}
        @Override public void end(ch.qos.logback.core.joran.spi.SaxEventInterpretationContext intercon, String name) {}
    }

    /* --------------------------------------------------------------------- */
    /* 1. Public API extraction                                               */
    /* --------------------------------------------------------------------- */
    // Constructor:
    //   public SimpleRuleStore(Context context)

    // Public methods:
    //   public void addTransparentPathPart(String pathPart)
    //   public void addPathPathMapping(String originalName, String modifiedName)
    //   public void addRule(ElementSelector elementSelector, Supplier<Action> actionSupplier)
    //   public void addRule(ElementSelector elementSelector, String actionClassName)
    //   public Supplier<Action> matchActions(ElementPath elementPath)
    //   public String toString()

    /* --------------------------------------------------------------------- */
    /* 2. Basic functionality tests                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddTransparentPathPart_Valid() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());
        store.addTransparentPathPart("ignore");
        // Verify that a path containing the transparent part is matched correctly.
        ElementSelector selector = new ElementSelector("a/b");
        Supplier<Action> supplier = DummyAction::new;
        store.addRule(selector, supplier);

        ElementPath pathWithTransparent = new ElementPath("a/ignore/b");
        Supplier<Action> result = store.matchActions(pathWithTransparent);
        assertNotNull("Transparent part should be ignored and rule matched", result);
        assertEquals(supplier, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPart_Null() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());
        store.addTransparentPathPart(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPart_Empty() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());
        store.addTransparentPathPart("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPart_OnlySpaces() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());
        store.addTransparentPathPart("   ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPart_ContainsSlash() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());
        store.addTransparentPathPart("foo/bar");
    }

    @Test
    public void testAddPathPathMapping_RenamesCorrectly() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());
        store.addPathPathMapping("oldName", "newName");

        ElementSelector selector = new ElementSelector("a/newName");
        Supplier<Action> supplier = DummyAction::new;
        store.addRule(selector, supplier);

        ElementPath path = new ElementPath("a/oldName");
        Supplier<Action> result = store.matchActions(path);
        assertNotNull("Path part should be renamed and rule matched", result);
        assertEquals(supplier, result);
    }

    @Test
    public void testAddRule_WithSupplier_Succeeds() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());
        ElementSelector selector = new ElementSelector("root/child");
        Supplier<Action> supplier = DummyAction::new;
        store.addRule(selector, supplier);

        Supplier<Action> fetched = store.matchActions(new ElementPath("root/child"));
        assertNotNull(fetched);
        assertEquals(supplier, fetched);
    }

    @Test(expected = IllegalStateException.class)
    public void testAddRule_Duplicate_Throws() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());
        ElementSelector selector = new ElementSelector("dup");
        Supplier<Action> s1 = DummyAction::new;
        Supplier<Action> s2 = DummyAction::new;
        store.addRule(selector, s1);
        // second addition with same selector must fail
        store.addRule(selector, s2);
    }

    @Test
    public void testMatchActions_NoMatch_ReturnsNull() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());
        // No rule installed
        Supplier<Action> result = store.matchActions(new ElementPath("non/existent"));
        assertNull("When no rule matches, null must be returned", result);
    }

    @Test
    public void testToString_IncludesRulesInformation() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());
        ElementSelector selector = new ElementSelector("x/y");
        store.addRule(selector, DummyAction::new);
        String s = store.toString();
        assertNotNull(s);
        assertTrue("toString should contain class name", s.contains("SimpleRuleStore"));
        assertTrue("toString should contain the selector", s.contains("x/y"));
    }

    /* --------------------------------------------------------------------- */
    /* 3. Edge‑case and detailed matching tests                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testFullPathMatch_TakesPrecedenceOverOthers() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());

        // Full path rule
        ElementSelector full = new ElementSelector("a/b/c");
        Supplier<Action> fullSup = () -> new DummyAction();
        store.addRule(full, fullSup);

        // Suffix rule that could also match
        ElementSelector suffix = new ElementSelector("*/b/c");
        Supplier<Action> suffixSup = () -> new DummyAction();
        store.addRule(suffix, suffixSup);

        // Prefix rule that could also match
        ElementSelector prefix = new ElementSelector("a/*");
        Supplier<Action> prefixSup = () -> new DummyAction();
        store.addRule(prefix, prefixSup);

        // Path that matches all three
        ElementPath path = new ElementPath("a/b/c");
        Supplier<Action> result = store.matchActions(path);
        assertEquals("Full path match must win", fullSup, result);
    }

    @Test
    public void testSuffixMatch_SelectsLongestTail() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());

        // Two suffix patterns, one longer tail
        ElementSelector shortSuffix = new ElementSelector("*/c");
        Supplier<Action> shortSup = () -> new DummyAction();
        store.addRule(shortSuffix, shortSup);

        ElementSelector longSuffix = new ElementSelector("*/b/c");
        Supplier<Action> longSup = () -> new DummyAction();
        store.addRule(longSuffix, longSup);

        ElementPath path = new ElementPath("a/b/c");
        Supplier<Action> result = store.matchActions(path);
        assertEquals("Longest suffix (tail) must be selected", longSup, result);
    }

    @Test
    public void testPrefixMatch_SelectsLongestPrefix() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());

        // Two prefix patterns, one longer prefix
        ElementSelector shortPrefix = new ElementSelector("a/*");
        Supplier<Action> shortSup = () -> new DummyAction();
        store.addRule(shortPrefix, shortSup);

        ElementSelector longPrefix = new ElementSelector("a/b/*");
        Supplier<Action> longSup = () -> new DummyAction();
        store.addRule(longPrefix, longSup);

        ElementPath path = new ElementPath("a/b/c/d");
        Supplier<Action> result = store.matchActions(path);
        assertEquals("Longest prefix must be selected", longSup, result);
    }

    @Test
    public void testMiddleMatch_WithBothStars() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());

        // Middle pattern: * /b/ *
        ElementSelector middle = new ElementSelector("*");
        // Build selector "*", "b", "*"
        List<String> parts = java.util.Arrays.asList("*", "b", "*");
        middle = new ElementSelector(parts);
        Supplier<Action> middleSup = () -> new DummyAction();
        store.addRule(middle, middleSup);

        ElementPath path = new ElementPath("x/b/y");
        Supplier<Action> result = store.matchActions(path);
        assertEquals("Middle match (both stars) must be selected", middleSup, result);
    }

    @Test
    public void testTransparentAndRenamingCombined() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());

        // Transparent part
        store.addTransparentPathPart("tmp");

        // Renaming mapping
        store.addPathPathMapping("old", "new");

        // Rule that expects the cleaned & renamed path: a/new/b
        ElementSelector selector = new ElementSelector("a/new/b");
        Supplier<Action> supplier = DummyAction::new;
        store.addRule(selector, supplier);

        // Path contains transparent part and the old name
        ElementPath path = new ElementPath("a/tmp/old/b");
        Supplier<Action> result = store.matchActions(path);
        assertNotNull("Combined transparent removal and renaming should allow match", result);
        assertEquals(supplier, result);
    }

    @Test
    public void testMatchActions_ReturnsNullWhenNoRuleAfterCleaning() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());

        // Add a transparent part that will be removed from the incoming path
        store.addTransparentPathPart("ignore");

        // No rule added at all
        ElementPath path = new ElementPath("ignore/only");
        Supplier<Action> result = store.matchActions(path);
        assertNull("After removing transparent parts, still no rule => null", result);
    }
}
