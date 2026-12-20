package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.spi.CAI_WithLocatorSupport;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.EventPlayer;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Locator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class CAI_WithLocatorSupportTest {

    /**
     * Minimal {@link Context} implementation required for the tests.
     */
    private static class SimpleContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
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

    /**
     * Simple {@link Locator} implementation that returns predefined line/column numbers.
     */
    private static class SimpleLocator implements Locator {
        private final int line;
        private final int column;

        SimpleLocator(int line, int column) {
            this.line = line;
            this.column = column;
        }

        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return line; }
        @Override public int getColumnNumber() { return column; }
    }

    /**
     * Helper method that creates a fresh {@link SaxEventInterpreter} together with
     * its associated {@link CAI_WithLocatorSupport} instance.
     */
    private static CAI_WithLocatorSupport createCai(Context ctx, Locator locator) {
        RuleStore ruleStore = new RuleStore();               // default ctor is available in Logback
        ElementPath elementPath = new ElementPath();         // default ctor is available in Logback
        List<SaxEvent> emptyEvents = new ArrayList<>();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, ruleStore, elementPath, emptyEvents);
        if (locator != null) {
            interpreter.setDocumentLocator(locator);
        }
        // CAI_WithLocatorSupport constructor is package‑private, we can invoke it directly.
        return new CAI_WithLocatorSupport(ctx, interpreter);
    }

    @Test
    public void getOrigin_returnsNAWhenLocatorIsNull() {
        Context ctx = new SimpleContext();
        CAI_WithLocatorSupport cai = createCai(ctx, null);

        Object origin = cai.getOrigin();   // protected, but visible because test is in same package
        assertNotNull("origin must not be null", origin);
        String expected = SaxEventInterpreter.class.getName() + "@NA:NA";
        assertEquals("When locator is null the origin string should contain NA:NA", expected, origin);
    }

    @Test
    public void getOrigin_returnsLineAndColumnWhenLocatorIsSet() {
        Context ctx = new SimpleContext();
        Locator locator = new SimpleLocator(10, 20);
        CAI_WithLocatorSupport cai = createCai(ctx, locator);

        Object origin = cai.getOrigin();
        assertNotNull("origin must not be null", origin);
        String expected = SaxEventInterpreter.class.getName() + "@10:20";
        assertEquals("Origin string should contain the line and column numbers from the locator", expected, origin);
    }

    @Test
    public void getOrigin_reflectsLocatorChangesAfterConstruction() {
        Context ctx = new SimpleContext();
        Locator firstLocator = new SimpleLocator(5, 7);
        CAI_WithLocatorSupport cai = createCai(ctx, firstLocator);

        // Verify initial state
        assertEquals(SaxEventInterpreter.class.getName() + "@5:7", cai.getOrigin());

        // Change the interpreter's locator to a different one
        Locator secondLocator = new SimpleLocator(42, 99);
        // We need to reach the interpreter that belongs to this CAI instance.
        // Because the CAI holds a reference to the interpreter we created,
        // we can obtain it via reflection.
        try {
            java.lang.reflect.Field interpreterField = CAI_WithLocatorSupport.class.getDeclaredField("interpreter");
            interpreterField.setAccessible(true);
            SaxEventInterpreter interpreter = (SaxEventInterpreter) interpreterField.get(cai);
            interpreter.setDocumentLocator(secondLocator);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }

        // The CAI should now report the new locator values.
        assertEquals(SaxEventInterpreter.class.getName() + "@42:99", cai.getOrigin());
    }
}
