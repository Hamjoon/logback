package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.joran.event.SaxEvent;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.spi.CAI_WithLocatorSupport;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.xml.sax.Locator;

import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SaxEventInterpreterTest {

    /**
     * Minimal {@link Context} implementation needed only for the constructor
     * of {@link SaxEventInterpreter}. All methods return harmless defaults.
     */
    static class DummyContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return java.util.Collections.emptyMap(); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /**
     * Simple {@link Locator} stub that returns configurable line/column numbers.
     */
    static class StubLocator implements Locator {
        private final int line;
        private final int column;

        StubLocator(int line, int column) {
            this.line = line;
            this.column = column;
        }

        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return line; }
        @Override public int getColumnNumber() { return column; }
        @Override public String getXMLVersion() { return null; }
    }

    /**
     * Helper to retrieve the private {@code CAI_WithLocatorSupport} instance
     * from a {@link SaxEventInterpreter} via reflection.
     */
    private CAI_WithLocatorSupport getCai(SaxEventInterpreter interpreter) throws Exception {
        java.lang.reflect.Field f = SaxEventInterpreter.class.getDeclaredField("cai");
        f.setAccessible(true);
        return (CAI_WithLocatorSupport) f.get(interpreter);
    }

    /**
     * Invokes the protected {@code getOrigin()} method of {@code CAI_WithLocatorSupport}
     * via reflection and returns the result.
     */
    private Object invokeGetOrigin(CAI_WithLocatorSupport cai) throws Exception {
        java.lang.reflect.Method m = CAI_WithLocatorSupport.class.getDeclaredMethod("getOrigin");
        m.setAccessible(true);
        return m.invoke(cai);
    }

    @Test
    public void testGetOriginWhenLocatorIsNull() throws Exception {
        // Arrange
        Context ctx = new DummyContext();
        RuleStore ruleStore = new RuleStore();                     // real implementation
        ElementPath elementPath = new ElementPath();               // real implementation
        List<SaxEvent> emptyEvents = Collections.emptyList();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, ruleStore, elementPath, emptyEvents);
        // No locator is set – interpreter.locator stays null

        CAI_WithLocatorSupport cai = getCai(interpreter);

        // Act
        Object origin = invokeGetOrigin(cai);

        // Assert
        String expected = SaxEventInterpreter.class.getName() + "@NA:NA";
        assertEquals("Origin string should indicate NA when locator is null", expected, origin);
    }

    @Test
    public void testGetOriginWhenLocatorIsSet() throws Exception {
        // Arrange
        Context ctx = new DummyContext();
        RuleStore ruleStore = new RuleStore();
        ElementPath elementPath = new ElementPath();
        List<SaxEvent> emptyEvents = Collections.emptyList();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, ruleStore, elementPath, emptyEvents);

        // Set a stub locator with known line/column numbers
        Locator loc = new StubLocator(10, 20);
        interpreter.setDocumentLocator(loc);

        CAI_WithLocatorSupport cai = getCai(interpreter);

        // Act
        Object origin = invokeGetOrigin(cai);

        // Assert
        String expected = SaxEventInterpreter.class.getName() + "@10:20";
        assertEquals("Origin string should contain the line and column from the locator", expected, origin);
    }

    @Test
    public void testLocatorIsUpdatedDuringStartElement() throws Exception {
        // This test verifies that the interpreter updates its internal locator when a
        // StartEvent carrying a locator is processed.

        // Arrange
        Context ctx = new DummyContext();
        RuleStore ruleStore = new RuleStore();
        ElementPath elementPath = new ElementPath();
        List<SaxEvent> emptyEvents = Collections.emptyList();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, ruleStore, elementPath, emptyEvents);

        // Build a minimal StartEvent. The real constructor is package‑private, but we can
        // create an anonymous subclass that supplies the required fields.
        final Locator startLoc = new StubLocator(5, 7);
        StartEvent startEvent = new StartEvent() {
            {
                this.locator = startLoc;
                this.namespaceURI = "";
                this.localName = "test";
                this.qName = "test";
                this.attributes = new org.xml.sax.helpers.AttributesImpl();
                this.elementPath = new ElementPath();
            }
        };

        // Act
        interpreter.startElement(startEvent);

        // Retrieve the CAI instance and invoke getOrigin
        CAI_WithLocatorSupport cai = getCai(interpreter);
        Object origin = invokeGetOrigin(cai);

        // Assert that the locator used is the one supplied in the StartEvent
        String expected = SaxEventInterpreter.class.getName() + "@5:7";
        assertEquals("Locator should be updated from StartEvent", expected, origin);
    }

    @Test
    public void testLocatorIsUpdatedDuringCharactersEvent() throws Exception {
        // This test verifies that the interpreter updates its internal locator when a
        // BodyEvent (characters) carrying a locator is processed.

        // Arrange
        Context ctx = new DummyContext();
        RuleStore ruleStore = new RuleStore();
        ElementPath elementPath = new ElementPath();
        List<SaxEvent> emptyEvents = Collections.emptyList();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, ruleStore, elementPath, emptyEvents);

        // Create a BodyEvent with a locator
        final Locator bodyLoc = new StubLocator(12, 34);
        BodyEvent bodyEvent = new BodyEvent() {
            {
                this.locator = bodyLoc;
            }

            @Override
            public String getText() {
                return "some text";
            }
        };

        // Act
        interpreter.characters(bodyEvent);

        // Retrieve CAI and verify origin reflects the BodyEvent locator
        CAI_WithLocatorSupport cai = getCai(interpreter);
        Object origin = invokeGetOrigin(cai);
        String expected = SaxEventInterpreter.class.getName() + "@12:34";
        assertEquals("Locator should be updated from BodyEvent", expected, origin);
    }
}
