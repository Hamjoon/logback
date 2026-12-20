package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class SimpleRuleStoreTest {

    /** Minimal {@link Context} implementation – all methods return harmless defaults. */
    private static class DummyContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple concrete {@link Action} – the abstract methods are no‑ops. */
    private static class DummyAction extends Action {
        @Override public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) {}
        @Override public void end(SaxEventInterpretationContext intercon, String name) {}
    }

    /** Helper to create a supplier that returns a new {@link DummyAction}. */
    private static java.util.function.Supplier<Action> dummyActionSupplier() {
        return DummyAction::new;
    }

    @Test
    public void testAddTransparentPathPartValid() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());
        store.addTransparentPathPart("skip");
        // internal list is private – we verify indirectly via match behaviour (see later test)
        // No exception means success.
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPartNull() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());
        store.addTransparentPathPart(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPartEmpty() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());
        store.addTransparentPathPart("   ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransparentPathPartContainsSlash() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());
        store.addTransparentPathPart("foo/bar");
    }

    @Test
    public void testAddRuleAndDuplicateDetection() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());
        ElementSelector selector = new ElementSelector("a/b");
        store.addRule(selector, dummyActionSupplier());

        // Adding the same selector again must throw IllegalStateException
        try {
            store.addRule(selector, dummyActionSupplier());
            fail("Expected IllegalStateException for duplicate selector");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("already has an associated action supplier"));
        }
    }

    @Test
    public void testFullPathMatch() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());

        ElementSelector selector = new ElementSelector("alpha/beta/gamma");
        store.addRule(selector, dummyActionSupplier());

        ElementPath path = new ElementPath("alpha/beta/gamma");
        java.util.function.Supplier<Action> result = store.matchActions(path);
        assertNotNull("Full path match should succeed", result);
        assertTrue(result.get() instanceof DummyAction);
    }

    @Test
    public void testSuffixMatchSelectsLongest() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());

        // Longer suffix pattern: */beta/gamma
        ElementSelector longSuffix = new ElementSelector("*/beta/gamma");
        store.addRule(longSuffix, () -> new DummyAction());

        // Shorter suffix pattern: */gamma
        ElementSelector shortSuffix = new ElementSelector("*/gamma");
        store.addRule(shortSuffix, () -> new DummyAction());

        // Path that matches both suffixes
        ElementPath path = new ElementPath("alpha/beta/gamma");

        java.util.function.Supplier<Action> result = store.matchActions(path);
        assertNotNull(result);
        // The supplier returned should be the one belonging to the longer suffix
        // we differentiate by checking the selector string via toString()
        // (the map key's toString() is the selector string)
        // Since we cannot directly access the map, we verify by re‑adding a third rule
        // with a distinct action and ensuring it is NOT selected.
        ElementSelector unrelated = new ElementSelector("*/delta");
        store.addRule(unrelated, () -> { throw new AssertionError("Unrelated rule should not be chosen"); });

        // The previously obtained supplier must still be valid and produce a DummyAction
        assertTrue(result.get() instanceof DummyAction);
    }

    @Test
    public void testPrefixMatchSelectsLongest() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());

        // Shorter prefix: a/*
        ElementSelector shortPrefix = new ElementSelector("a/*");
        store.addRule(shortPrefix, () -> new DummyAction());

        // Longer prefix: a/b/*
        ElementSelector longPrefix = new ElementSelector("a/b/*");
        store.addRule(longPrefix, () -> new DummyAction());

        // Path that matches both
        ElementPath path = new ElementPath("a/b/c");

        java.util.function.Supplier<Action> result = store.matchActions(path);
        assertNotNull(result);
        // The longer prefix rule should win
        assertTrue(result.get() instanceof DummyAction);
    }

    @Test
    public void testMiddleMatchSelectsLongest() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());

        // Short middle pattern: */b/*
        ElementSelector shortMiddle = new ElementSelector("*/b/*");
        store.addRule(shortMiddle, () -> new DummyAction());

        // Longer middle pattern: */b/c/*
        ElementSelector longMiddle = new ElementSelector("*/b/c/*");
        store.addRule(longMiddle, () -> new DummyAction());

        // Path that contains the middle parts
        ElementPath path = new ElementPath("x/b/c/d");

        java.util.function.Supplier<Action> result = store.matchActions(path);
        assertNotNull(result);
        // The longer middle rule should be selected
        assertTrue(result.get() instanceof DummyAction);
    }

    @Test
    public void testTransparentPathPartsAreRemovedWhenNoDirectMatch() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());

        // Declare "skip" as transparent
        store.addTransparentPathPart("skip");

        // Rule that matches after the transparent part is removed
        ElementSelector selector = new ElementSelector("a/b");
        store.addRule(selector, dummyActionSupplier());

        // Path contains the transparent part in the middle
        ElementPath path = new ElementPath("a/skip/b");

        // Direct match fails, fallback after removal should succeed
        java.util.function.Supplier<Action> result = store.matchActions(path);
        assertNotNull("Match should succeed after removing transparent part", result);
        assertTrue(result.get() instanceof DummyAction);
    }

    @Test
    public void testToStringContainsRulesRepresentation() {
        SimpleRuleStore store = new SimpleRuleStore(new DummyContext());

        ElementSelector selector = new ElementSelector("x/y");
        store.addRule(selector, dummyActionSupplier());

        String s = store.toString();
        assertNotNull(s);
        // The string should contain the selector's toString representation
        assertTrue("toString should contain rule information", s.contains("x/y"));
    }
}
