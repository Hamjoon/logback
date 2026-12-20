package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.Method;
import org.xml.sax.Locator;
import java.util.function.Supplier;

/**
 * Unit tests for the {@link CAI_WithLocatorSupport} class.
 *
 * The tests verify the behaviour of the protected {@code getOrigin()} method,
 * which is used by {@link ContextAwareImpl} to build the origin string that is
 * attached to status messages.  The method should return a string containing
 * the line/column numbers when a {@link Locator} is present and a placeholder
 * when it is absent.
 *
 * The tests construct a real {@link SaxEventInterpreter} (the only way to
 * obtain a {@code CAI_WithLocatorSupport} instance) using minimal stub
 * implementations of the required interfaces.  No mocking frameworks are used,
 * as required by the task description.
 */
public class CAI_WithLocatorSupportTest {

    /** Simple {@link Context} implementation sufficient for the tests. */
    private static class SimpleContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple {@link RuleStore} that never matches any action. */
    private static class SimpleRuleStore implements RuleStore {
        @Override public Supplier<Action> matchActions(ElementPath elementPath) { return null; }
        @Override public void addRule(String pattern, Supplier<Action> actionSupplier) {}
        @Override public void clear() {}
        @Override public List<String> getAllPatterns() { return Collections.emptyList(); }
    }

    /** Minimal {@link ElementPath} implementation used only for construction. */
    private static class SimpleElementPath implements ElementPath {
        private final Deque<String> stack = new ArrayDeque<>();

        SimpleElementPath() {}

        @Override public void push(String element) { stack.addLast(element); }
        @Override public void pop() { if (!stack.isEmpty()) stack.removeLast(); }
        @Override public ElementPath duplicate() { 
            SimpleElementPath copy = new SimpleElementPath();
            copy.stack.addAll(this.stack);
            return copy; 
        }
        @Override public String toString() {
            return String.join("/", stack);
        }
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof SimpleElementPath)) return false;
            SimpleElementPath that = (SimpleElementPath) o;
            return Objects.equals(this.stack, that.stack);
        }
        @Override public int hashCode() { return Objects.hash(stack); }
    }

    /** Simple {@link Locator} implementation that returns configurable line/column numbers. */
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
        @Override public int getCharacterOffset() { return -1; }
    }

    /**
     * Helper method to obtain the protected {@code getOrigin()} result via reflection.
     */
    private String invokeGetOrigin(CAI_WithLocatorSupport cai) throws Exception {
        Method m = CAI_WithLocatorSupport.class.getDeclaredMethod("getOrigin");
        m.setAccessible(true);
        Object result = m.invoke(cai);
        return (String) result;
    }

    @Test
    public void testGetOriginWhenLocatorIsNull() throws Exception {
        // Arrange
        Context context = new SimpleContext();
        RuleStore ruleStore = new SimpleRuleStore();
        ElementPath elementPath = new SimpleElementPath();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, Collections.emptyList());

        // Ensure locator is null
        interpreter.setDocumentLocator(null);

        // The CAI instance is created inside the interpreter constructor
        // and stored in a private field; we can obtain it via reflection.
        java.lang.reflect.Field caiField = SaxEventInterpreter.class.getDeclaredField("cai");
        caiField.setAccessible(true);
        CAI_WithLocatorSupport cai = (CAI_WithLocatorSupport) caiField.get(interpreter);

        // Act
        String origin = invokeGetOrigin(cai);

        // Assert
        String expected = SaxEventInterpreter.class.getName() + "@NA:NA";
        assertEquals("Origin string should indicate missing locator", expected, origin);
    }

    @Test
    public void testGetOriginWhenLocatorIsSet() throws Exception {
        // Arrange
        Context context = new SimpleContext();
        RuleStore ruleStore = new SimpleRuleStore();
        ElementPath elementPath = new SimpleElementPath();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, Collections.emptyList());

        // Set a locator with known line/column numbers
        SimpleLocator locator = new SimpleLocator(10, 20);
        interpreter.setDocumentLocator(locator);

        // Obtain the private CAI instance
        java.lang.reflect.Field caiField = SaxEventInterpreter.class.getDeclaredField("cai");
        caiField.setAccessible(true);
        CAI_WithLocatorSupport cai = (CAI_WithLocatorSupport) caiField.get(interpreter);

        // Act
        String origin = invokeGetOrigin(cai);

        // Assert
        String expected = SaxEventInterpreter.class.getName() + "@10:20";
        assertEquals("Origin string should contain line and column numbers from the locator", expected, origin);
    }

    @Test
    public void testGetOriginReflectsUpdatedLocator() throws Exception {
        // Arrange
        Context context = new SimpleContext();
        RuleStore ruleStore = new SimpleRuleStore();
        ElementPath elementPath = new SimpleElementPath();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, Collections.emptyList());

        // First locator
        SimpleLocator firstLocator = new SimpleLocator(5, 7);
        interpreter.setDocumentLocator(firstLocator);

        java.lang.reflect.Field caiField = SaxEventInterpreter.class.getDeclaredField("cai");
        caiField.setAccessible(true);
        CAI_WithLocatorSupport cai = (CAI_WithLocatorSupport) caiField.get(interpreter);

        // Verify first origin
        String firstOrigin = invokeGetOrigin(cai);
        String expectedFirst = SaxEventInterpreter.class.getName() + "@5:7";
        assertEquals(expectedFirst, firstOrigin);

        // Change locator
        SimpleLocator secondLocator = new SimpleLocator(42, 99);
        interpreter.setDocumentLocator(secondLocator);

        // Verify that getOrigin now reflects the new locator
        String secondOrigin = invokeGetOrigin(cai);
        String expectedSecond = SaxEventInterpreter.class.getName() + "@42:99";
        assertEquals(expectedSecond, secondOrigin);
    }
}
