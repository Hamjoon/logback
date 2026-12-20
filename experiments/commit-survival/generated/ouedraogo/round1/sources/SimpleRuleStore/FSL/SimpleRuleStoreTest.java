package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStoreTest {

    /** -----------------------------------------------------------------------
     *  A very small concrete implementation of {@link Context}.  All methods
     *  that are not needed for the tests return harmless defaults (null,
     *  empty maps, etc.).  This satisfies the “do not mock” requirement while
     *  keeping the test code readable.
     *  ----------------------------------------------------------------------- */
    private static class DummyContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** -----------------------------------------------------------------------
     *  A minimal concrete {@link Action} used as the payload for the rule store.
     *  All abstract methods are implemented as no‑ops.
     *  ----------------------------------------------------------------------- */
    private static class DummyAction extends Action {
        @Override public void begin(SaxEventInterpretationContext intercon, String name,
                                   org.xml.sax.Attributes attributes) {}
        @Override public void end(SaxEventInterpretationContext intercon, String name) {}
    }

    /** -----------------------------------------------------------------------
     *  Helper that creates a {@link Supplier<Action>} returning a new DummyAction.
     *  ----------------------------------------------------------------------- */
    private Supplier<Action> dummyActionSupplier() {
        return DummyAction::new;
    }

    /** -----------------------------------------------------------------------
     *  Test that addTransparentPathPart validates its arguments correctly.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testAddTransparentPathPartValidation() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());

        // null → IllegalArgumentException
        try {
            store.addTransparentPathPart(null);
            fail("Expected IllegalArgumentException for null argument");
        } catch (IllegalArgumentException e) {
            assertEquals("pathPart cannot be null", e.getMessage());
        }

        // empty string → IllegalArgumentException
        try {
            store.addTransparentPathPart("");
            fail("Expected IllegalArgumentException for empty string");
        } catch (IllegalArgumentException e) {
            assertEquals("pathPart cannot be empty or to consist of only spaces", e.getMessage());
        }

        // spaces only → IllegalArgumentException
        try {
            store.addTransparentPathPart("   ");
            fail("Expected IllegalArgumentException for whitespace only");
        } catch (IllegalArgumentException e) {
            assertEquals("pathPart cannot be empty or to consist of only spaces", e.getMessage());
        }

        // contains '/' → IllegalArgumentException
        try {
            store.addTransparentPathPart("foo/bar");
            fail("Expected IllegalArgumentException for path containing '/'");
        } catch (IllegalArgumentException e) {
            assertEquals("pathPart cannot contain '/', i.e. the forward slash character", e.getMessage());
        }

        // valid value – should be stored without exception
        store.addTransparentPathPart("skip");
        // internal state is not exposed; we simply verify that no exception is thrown.
    }

    /** -----------------------------------------------------------------------
     *  Verify that addRule prevents duplicate selectors.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testAddRuleDuplicateSelector() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());

        ElementSelector selector = new ElementSelector("a/b");
        Supplier<Action> supplier = dummyActionSupplier();

        // first addition succeeds
        store.addRule(selector, supplier);

        // second addition with same selector must fail
        try {
            store.addRule(selector, supplier);
            fail("Expected IllegalStateException for duplicate selector");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("already has an associated action supplier"));
        }
    }

    /** -----------------------------------------------------------------------
     *  Full‑path match has the highest priority.  The rule must be returned
     *  without consulting transparent parts.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testFullPathMatch() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());

        ElementSelector selector = new ElementSelector("root/child");
        store.addRule(selector, dummyActionSupplier());

        ElementPath path = new ElementPath("root/child");
        Supplier<Action> result = store.matchActions(path);
        assertNotNull("Full‑path match should be found", result);
        assertTrue(result.get() instanceof DummyAction);
    }

    /** -----------------------------------------------------------------------
     *  Suffix match (pattern starting with '*') is selected when there is no
     *  full‑path match.  The longest suffix wins.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testSuffixMatchPriority() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());

        // shorter suffix
        ElementSelector shortSuffix = new ElementSelector("*/b");
        store.addRule(shortSuffix, () -> new DummyAction() {
            @Override public String toString() { return "SHORT"; }
        });

        // longer suffix – should win
        ElementSelector longSuffix = new ElementSelector("*/a/b");
        store.addRule(longSuffix, () -> new DummyAction() {
            @Override public String toString() { return "LONG"; }
        });

        ElementPath path = new ElementPath("x/a/b");
        Supplier<Action> result = store.matchActions(path);
        assertNotNull(result);
        assertEquals("LONG", result.get().toString());
    }

    /** -----------------------------------------------------------------------
     *  Prefix match (pattern ending with '*') is selected when no full or suffix
     *  match exists.  The longest prefix wins.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testPrefixMatchPriority() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());

        // shorter prefix
        ElementSelector shortPrefix = new ElementSelector("a/*");
        store.addRule(shortPrefix, () -> new DummyAction() {
            @Override public String toString() { return "SHORT"; }
        });

        // longer prefix – should win
        ElementSelector longPrefix = new ElementSelector("a/b/*");
        store.addRule(longPrefix, () -> new DummyAction() {
            @Override public String toString() { return "LONG"; }
        });

        ElementPath path = new ElementPath("a/b/c");
        Supplier<Action> result = store.matchActions(path);
        assertNotNull(result);
        assertEquals("LONG", result.get().toString());
    }

    /** -----------------------------------------------------------------------
     *  Middle match (pattern '* … *') is used when no other match applies.
     *  The selector with the most interior elements wins.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testMiddleMatchPriority() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());

        // selector with one interior element
        ElementSelector selectorOne = new ElementSelector("*/mid/*");
        store.addRule(selectorOne, () -> new DummyAction() {
            @Override public String toString() { return "ONE"; }
        });

        // selector with two interior elements – should win
        ElementSelector selectorTwo = new ElementSelector("*/mid/inner/*");
        store.addRule(selectorTwo, () -> new DummyAction() {
            @Override public String toString() { return "TWO"; }
        });

        ElementPath path = new ElementPath("a/mid/inner/b");
        Supplier<Action> result = store.matchActions(path);
        assertNotNull(result);
        assertEquals("TWO", result.get().toString());
    }

    /** -----------------------------------------------------------------------
     *  Transparent path parts are stripped before the second matching attempt.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testTransparentPathRemoval() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());

        // declare "skip" as a transparent part
        store.addTransparentPathPart("skip");

        // rule that matches the cleaned path "x/y"
        ElementSelector selector = new ElementSelector("x/y");
        store.addRule(selector, dummyActionSupplier());

        // original path contains the transparent part in the middle
        ElementPath originalPath = new ElementPath("x/skip/y");
        Supplier<Action> result = store.matchActions(originalPath);
        assertNotNull("Match should succeed after transparent part removal", result);
        assertTrue(result.get() instanceof DummyAction);
    }

    /** -----------------------------------------------------------------------
     *  When nothing matches (even after transparent removal) the result is null.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testNoMatchReturnsNull() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());

        // No rules added at all
        ElementPath path = new ElementPath("does/not/exist");
        assertNull("Expected null when there is no matching rule", store.matchActions(path));

        // Add a transparent part but still no matching rule
        store.addTransparentPathPart("ignore");
        ElementPath pathWithTransparent = new ElementPath("ignore/does/not/exist");
        assertNull("Expected null after transparent removal when still no match", store.matchActions(pathWithTransparent));
    }

    /** -----------------------------------------------------------------------
     *  Verify that toString() returns a non‑null string containing the internal
     *  rules map representation.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testToStringContainsRules() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());

        ElementSelector selector = new ElementSelector("a/b");
        store.addRule(selector, dummyActionSupplier());

        String s = store.toString();
        assertNotNull(s);
        assertTrue("String representation should contain the selector", s.contains("a/b"));
    }
}
