package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.joran.event.SaxEvent;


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
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class CAI_WithLocatorSupportTest {

    /**
     * Minimal {@link Context} implementation required for constructing a
     * {@link SaxEventInterpreter}. Only the methods that are exercised by the
     * interpreter are implemented; everything else throws {@link
     * UnsupportedOperationException}.
     */
    private static class SimpleContext implements Context {
        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { throw new UnsupportedOperationException(); }
        @Override public Object getObject(String key) { throw new UnsupportedOperationException(); }
        @Override public void putObject(String key, Object value) { throw new UnsupportedOperationException(); }
        @Override public String getProperty(String key) { throw new UnsupportedOperationException(); }
        @Override public void putProperty(String key, String value) { throw new UnsupportedOperationException(); }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { throw new UnsupportedOperationException(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { throw new UnsupportedOperationException(); }
        @Override public long getBirthTime() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { throw new UnsupportedOperationException(); }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { throw new UnsupportedOperationException(); }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { throw new UnsupportedOperationException(); }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
    }

    /**
     * Minimal {@link RuleStore} that never matches a rule and therefore forces
     * the interpreter to fall back to the implicit‑action supplier.
     */
    private static class SimpleRuleStore implements RuleStore {
        @Override public Supplier<Action> matchActions(ElementPath elementPath) { return null; }
    }

    /**
     * Simple {@link Locator} implementation that returns pre‑configured line
     * and column numbers.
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
     * Very small {@link Attributes} implementation – the interpreter never
     * queries attribute values in the tests, so all methods return empty /
     * zero values.
     */
    private static class EmptyAttributes implements Attributes {
        @Override public int getLength() { return 0; }
        @Override public String getURI(int index) { return null; }
        @Override public String getLocalName(int index) { return null; }
        @Override public String getQName(int index) { return null; }
        @Override public String getType(int index) { return null; }
        @Override public String getValue(int index) { return null; }
        @Override public int getIndex(String uri, String localName) { return -1; }
        @Override public int getIndex(String qName) { return -1; }
        @Override public String getType(String uri, String localName) { return null; }
        @Override public String getType(String qName) { return null; }
        @Override public String getValue(String uri, String localName) { return null; }
        @Override public String getValue(String qName) { return null; }
    }

    /**
     * Helper that creates a fresh {@link SaxEventInterpreter} together with the
     * private {@link CAI_WithLocatorSupport} instance. The latter is obtained
     * via reflection because the field is package‑private.
     */
    private static CAI_WithLocatorSupport obtainCai(SaxEventInterpreter interpreter) throws Exception {
        java.lang.reflect.Field f = SaxEventInterpreter.class.getDeclaredField("cai");
        f.setAccessible(true);
        return (CAI_WithLocatorSupport) f.get(interpreter);
    }

    /**
     * Invokes the protected {@code getOrigin()} method of {@link
     * CAI_WithLocatorSupport} via reflection.
     */
    private static Object invokeGetOrigin(CAI_WithLocatorSupport cai) throws Exception {
        java.lang.reflect.Method m = CAI_WithLocatorSupport.class.getDeclaredMethod("getOrigin");
        m.setAccessible(true);
        return m.invoke(cai);
    }

    @Test
    public void originStringContainsLineAndColumnWhenLocatorIsSet() throws Exception {
        // arrange
        Context ctx = new SimpleContext();
        RuleStore rs = new SimpleRuleStore();
        ElementPath ep = new ElementPath();               // empty initial path
        List<SaxEvent> events = new ArrayList<>();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, rs, ep, events);
        CAI_WithLocatorSupport cai = obtainCai(interpreter);

        // set a locator with known line/column numbers
        Locator loc = new SimpleLocator(42, 7);
        interpreter.setDocumentLocator(loc);

        // act
        Object origin = invokeGetOrigin(cai);

        // assert
        String expected = "ch.qos.logback.core.joran.spi.SaxEventInterpreter@42:7";
        assertEquals("Origin string should contain class name and locator coordinates", expected, origin);
    }

    @Test
    public void originStringUsesNAWhenLocatorIsNull() throws Exception {
        // arrange – interpreter is created but we never set a locator
        Context ctx = new SimpleContext();
        RuleStore rs = new SimpleRuleStore();
        ElementPath ep = new ElementPath();
        List<SaxEvent> events = new ArrayList<>();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, rs, ep, events);
        CAI_WithLocatorSupport cai = obtainCai(interpreter);

        // act
        Object origin = invokeGetOrigin(cai);

        // assert
        String expected = "ch.qos.logback.core.joran.spi.SaxEventInterpreter@NA:NA";
        assertEquals("Origin string should indicate NA when no locator is present", expected, origin);
    }

    @Test
    public void startElementUsesQNameWhenLocalNameIsEmpty() throws Exception {
        // arrange
        Context ctx = new SimpleContext();
        RuleStore rs = new SimpleRuleStore();
        ElementPath ep = new ElementPath();
        List<SaxEvent> events = new ArrayList<>();

        // implicit action supplier – return a NOPAction (the only concrete Action we can use)
        Supplier<Action> implicitSupplier = () -> new NOPAction();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, rs, ep, events);
        interpreter.setImplicitActionSupplier(implicitSupplier);

        // Build a StartEvent with an empty local name and a non‑empty qName
        // The constructor of StartEvent is not public, but we can create a subclass
        // that simply forwards the arguments to the protected fields.
        class TestStartEvent extends StartEvent {
            TestStartEvent(String ns, String local, String q, Locator loc, Attributes attrs) {
                super();
                // The fields in SaxEvent are final, but they are package‑private in the
                // real Logback source. For the purpose of the test we set them via
                // reflection.
                try {
                    java.lang.reflect.Field fNs = SaxEvent.class.getDeclaredField("namespaceURI");
                    java.lang.reflect.Field fLocal = SaxEvent.class.getDeclaredField("localName");
                    java.lang.reflect.Field fQName = SaxEvent.class.getDeclaredField("qName");
                    java.lang.reflect.Field fLocator = SaxEvent.class.getDeclaredField("locator");
                    fNs.setAccessible(true);
                    fLocal.setAccessible(true);
                    fQName.setAccessible(true);
                    fLocator.setAccessible(true);
                    fNs.set(this, ns);
                    fLocal.set(this, local);
                    fQName.set(this, q);
                    fLocator.set(this, loc);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                // Attributes field is defined directly in StartEvent
                try {
                    java.lang.reflect.Field fAttrs = StartEvent.class.getDeclaredField("attributes");
                    fAttrs.setAccessible(true);
                    fAttrs.set(this, attrs);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }

        Locator dummyLocator = new SimpleLocator(1, 1);
        Attributes emptyAttrs = new EmptyAttributes();
        StartEvent se = new TestStartEvent("", "", "myTag", dummyLocator, emptyAttrs);

        // act
        interpreter.startElement(se);

        // assert – the element path should now contain the tag derived from qName
        ElementPath copy = interpreter.getCopyOfElementPath();
        String pathString = copy.toString(); // typical toString is a '/'‑separated list
        assertTrue("ElementPath should contain the tag name derived from qName", pathString.contains("myTag"));
    }
}
