package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.ActionException;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.spi.Status;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link CAI_WithLocatorSupport}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal behaviour of {@code getOrigin()} when a locator is present.</li>
 *   <li>Behaviour when no locator is set (should return “NA:NA”).</li>
 *   <li>Error handling – an Action that throws an exception causes the
 *       {@code CAI_WithLocatorSupport} to add an error whose message contains
 *       the origin string (line/column).</li>
 *   <li>Basic getter / setter of the locator on {@link SaxEventInterpreter}.</li>
 * </ul>
 *
 * All auxiliary objects (Context, RuleStore, ElementPath, StatusManager, etc.)
 * are simple concrete stubs – no mocking frameworks are used, as required.
 */
public class CAI_WithLocatorSupportTest {

    /** Simple {@link StatusManager} implementation that records added messages. */
    private static class RecordingStatusManager implements StatusManager {
        private final List<String> errorMessages = new ArrayList<>();

        @Override
        public void add(Status status) {
            // Not used in this test suite.
        }

        @Override
        public void addInfo(String msg) {
            // No‑op.
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // No‑op.
        }

        @Override
        public void addWarn(String msg) {
            // No‑op.
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // No‑op.
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorMessages.add(msg + " - " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }

        public List<String> getErrorMessages() {
            return errorMessages;
        }
    }

    /** Minimal {@link Context} implementation required for the interpreter. */
    private static class SimpleContext implements Context {
        private final RecordingStatusManager statusManager = new RecordingStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { /* no‑op */ }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Stub {@link RuleStore} that never matches a pattern (forces the interpreter to use the implicit action). */
    private static class EmptyRuleStore implements RuleStore {
        @Override public Supplier<Action> matchActions(ElementPath elementPath) { return null; }
        // The remaining methods of RuleStore are not needed for this test suite.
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
        @Override public void setPublicId(String publicId) {}
        @Override public void setSystemId(String systemId) {}
        @Override public void setLineNumber(int lineNumber) {}
        @Override public void setColumnNumber(int columnNumber) {}
    }

    /** Action that deliberately throws an {@link ActionException} in its {@code begin} method. */
    private static class ThrowingAction extends Action {
        @Override public void begin(SaxEventInterpretationContext intercon, String name, Attributes attributes) throws ActionException {
            throw new ActionException("forced exception for testing");
        }
        @Override public void end(SaxEventInterpretationContext intercon, String name) throws ActionException { /* no‑op */ }
    }

    private SimpleContext context;
    private SaxEventInterpreter interpreter;
    private CAI_WithLocatorSupport cai; // accessed via reflection

    @Before
    public void setUp() throws Exception {
        context = new SimpleContext();
        interpreter = new SaxEventInterpreter(
                context,
                new EmptyRuleStore(),
                new ElementPath(),          // default, empty path
                Collections.emptyList()    // no pre‑recorded events
        );

        // Retrieve the private CAI_WithLocatorSupport instance via reflection.
        java.lang.reflect.Field caiField = SaxEventInterpreter.class.getDeclaredField("cai");
        caiField.setAccessible(true);
        cai = (CAI_WithLocatorSupport) caiField.get(interpreter);
    }

    /**
     * Helper to invoke the protected {@code getOrigin()} method on the
     * {@link CAI_WithLocatorSupport} instance.
     */
    private String invokeGetOrigin() throws Exception {
        java.lang.reflect.Method m = CAI_WithLocatorSupport.class.getDeclaredMethod("getOrigin");
        m.setAccessible(true);
        Object origin = m.invoke(cai);
        return origin.toString();
    }

    @Test
    public void testGetOriginWithLocator() throws Exception {
        // Arrange – set a known locator on the interpreter.
        SimpleLocator locator = new SimpleLocator(12, 34);
        interpreter.setDocumentLocator(locator);

        // Act – obtain the origin string.
        String origin = invokeGetOrigin();

        // Assert – the origin must contain the fully‑qualified class name and the line/column.
        assertTrue("Origin should contain line number", origin.contains("@12:34"));
        assertTrue("Origin should contain class name", origin.startsWith(SaxEventInterpreter.class.getName()));
    }

    @Test
    public void testGetOriginWithoutLocator() throws Exception {
        // Ensure the interpreter has no locator.
        interpreter.setDocumentLocator(null);

        // Act.
        String origin = invokeGetOrigin();

        // Assert – the placeholder “NA:NA” must be used.
        assertEquals(SaxEventInterpreter.class.getName() + "@NA:NA", origin);
    }

    @Test
    public void testErrorReportingUsesOrigin() throws Exception {
        // Prepare an implicit action that throws an ActionException in begin().
        interpreter.setImplicitActionSupplier(() -> new ThrowingAction());

        // Set a locator so that the origin string is known.
        SimpleLocator locator = new SimpleLocator(99, 7);
        interpreter.setDocumentLocator(locator);

        // Build a minimal StartEvent – we only need the locator and empty attributes.
        // Because StartEvent does not expose a public constructor, we create a concrete
        // subclass that forwards the required fields.
        class TestStartEvent extends StartEvent {
            TestStartEvent(Locator loc) {
                super();
                // use reflection to set the final fields defined in SaxEvent.
                try {
                    java.lang.reflect.Field fLocator = SaxEvent.class.getDeclaredField("locator");
                    fLocator.setAccessible(true);
                    fLocator.set(this, loc);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                // The other fields (namespaceURI, localName, qName) can stay null.
                // Attributes are also null – the interpreter tolerates it.
            }
        }

        StartEvent startEvent = new TestStartEvent(locator);

        // Act – invoke startElement which will trigger the implicit action and consequently
        // an error added via CAI_WithLocatorSupport.
        interpreter.startElement(startEvent);

        // Retrieve the error messages recorded by our RecordingStatusManager.
        List<String> errors = ((RecordingStatusManager) context.getStatusManager()).getErrorMessages();

        // There should be exactly one error.
        assertEquals(1, errors.size());

        String errorMsg = errors.get(0);
        // The message must contain the origin (class name + line/column).
        assertThat(errorMsg, Matchers.containsString("SaxEventInterpreter@" + locator.getLineNumber() + ":" + locator.getColumnNumber()));
        // It must also mention that an ActionException occurred.
        assertThat(errorMsg, Matchers.containsString("ActionException"));
    }

    @Test
    public void testLocatorGetterAndSetter() {
        // Initially the locator should be null.
        assertNull(interpreter.getLocator());

        // Set a locator and verify the getter returns the same instance.
        SimpleLocator loc = new SimpleLocator(1, 1);
        interpreter.setDocumentLocator(loc);
        assertSame(loc, interpreter.getLocator());
    }
}
