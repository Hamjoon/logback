package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.joran.event.SaxEvent;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.joran.spi.ActionException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import java.lang.reflect.Method;
import org.xml.sax.Locator;

/**
 * Tests for {@link CAI_WithLocatorSupport}.
 *
 * The tests verify that the overridden {@code getOrigin()} method returns the
 * correct string representation depending on whether the {@link Locator}
 * associated with the {@link SaxEventInterpreter} is {@code null} or contains
 * valid line/column information.
 *
 * No external mocking frameworks are used – all required collaborators are
 * implemented as tiny concrete test doubles that satisfy the public API of the
 * Logback classes.
 */
public class CAI_WithLocatorSupportTest {

    /** Minimal {@link Context} implementation used for the tests. */
    private static class DummyContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Minimal {@link RuleStore} implementation – only the method used by the interpreter is needed. */
    private static class DummyRuleStore implements RuleStore {
        @Override
        public Supplier<Action> matchActions(ElementPath elementPath) {
            // Return null to force the interpreter to use the implicit action supplier (which we never invoke in these tests).
            return null;
        }
    }

    /** Simple {@link Locator} implementation that returns predefined line/column numbers. */
    private static class DummyLocator implements Locator {
        private final int line;
        private final int column;

        DummyLocator(int line, int column) {
            this.line = line;
            this.column = column;
        }

        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return line; }
        @Override public int getColumnNumber() { return column; }
    }

    /**
     * Helper that creates a fresh {@link SaxEventInterpreter} together with a
     * {@link CAI_WithLocatorSupport} instance.
     */
    private static class InterpreterAndCai {
        final SaxEventInterpreter interpreter;
        final CAI_WithLocatorSupport cai;

        InterpreterAndCai() {
            Context dummyContext = new DummyContext();
            RuleStore dummyRuleStore = new DummyRuleStore();
            ElementPath initialPath = new ElementPath(); // assumes a public no‑arg constructor
            List<SaxEvent> emptyEvents = Collections.emptyList();

            this.interpreter = new SaxEventInterpreter(dummyContext, dummyRuleStore, initialPath, emptyEvents);
            this.cai = new CAI_WithLocatorSupport(dummyContext, interpreter);
        }
    }

    /**
     * Invokes the protected {@code getOrigin()} method via reflection.
     */
    private Object invokeGetOrigin(CAI_WithLocatorSupport cai) throws Exception {
        Method m = CAI_WithLocatorSupport.class.getDeclaredMethod("getOrigin");
        m.setAccessible(true);
        return m.invoke(cai);
    }

    @Test
    public void getOrigin_returnsNaNWhenLocatorIsNull() throws Exception {
        InterpreterAndCai pair = new InterpreterAndCai();
        // Ensure the interpreter's locator is null (it is by default)
        assertNull("Locator should be null before the test", pair.interpreter.getLocator());

        Object origin = invokeGetOrigin(pair.cai);
        String expected = SaxEventInterpreter.class.getName() + "@NA:NA";
        assertEquals("Origin string should indicate missing locator", expected, origin);
    }

    @Test
    public void getOrigin_returnsLineAndColumnWhenLocatorIsPresent() throws Exception {
        InterpreterAndCai pair = new InterpreterAndCai();

        // Install a dummy locator with known line/column numbers.
        DummyLocator locator = new DummyLocator(10, 20);
        // Use reflection to set the private field 'locator' on the interpreter.
        java.lang.reflect.Field locatorField = SaxEventInterpreter.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        locatorField.set(pair.interpreter, locator);

        // Verify that the interpreter now reports the locator we set.
        assertSame("Locator field should have been set", locator, pair.interpreter.getLocator());

        Object origin = invokeGetOrigin(pair.cai);
        String expected = SaxEventInterpreter.class.getName() + "@10:20";
        assertEquals("Origin string should contain the line and column numbers", expected, origin);
    }

    @Test
    public void getOrigin_handlesNegativeLineAndColumnGracefully() throws Exception {
        InterpreterAndCai pair = new InterpreterAndCai();

        // Locator that returns negative numbers (some parsers use -1 for unknown positions)
        DummyLocator locator = new DummyLocator(-1, -1);
        java.lang.reflect.Field locatorField = SaxEventInterpreter.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        locatorField.set(pair.interpreter, locator);

        Object origin = invokeGetOrigin(pair.cai);
        // The implementation simply concatenates the numbers, so we expect "-1:-1"
        String expected = SaxEventInterpreter.class.getName() + "@-1:-1";
        assertEquals("Origin string should reflect negative line/column values as provided", expected, origin);
    }
}
