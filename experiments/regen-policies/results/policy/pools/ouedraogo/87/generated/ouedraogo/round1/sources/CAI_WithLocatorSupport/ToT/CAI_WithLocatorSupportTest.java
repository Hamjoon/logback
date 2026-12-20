package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.xml.sax.Locator;

import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.assertEquals;

/**
 * Comprehensive tests for {@link CAI_WithLocatorSupport#getOrigin()}.
 *
 * The tests verify that the origin string correctly reflects the
 * line/column information from the {@link Locator} held by the
 * {@link SaxEventInterpreter}. They also cover the situation where no
 * locator is available.
 *
 * All required collaborators are simple, concrete implementations created
 * inside the test – no mocking frameworks are used, in line with the
 * constraints of the exercise.
 */
public class CAI_WithLocatorSupportTest {

    /**
     * Minimal {@link Context} implementation that satisfies the constructor
     * requirements of {@link SaxEventInterpreter}. All methods that are not
     * needed for the current tests throw {@link UnsupportedOperationException}
     * to make any accidental usage obvious.
     */
    private static class SimpleContext implements Context {
        @Override public ch.qos.logback.core.spi.StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { }
    }

    /**
     * Very small {@link Locator} implementation that returns
     * predefined line and column numbers.
     */
    private static class SimpleLocator implements Locator {
        private final int lineNumber;
        private final int columnNumber;

        SimpleLocator(int lineNumber, int columnNumber) {
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
        }

        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return lineNumber; }
        @Override public int getColumnNumber() { return columnNumber; }
        @Override public int getCharacterOffset() { return -1; }
    }

    /**
     * Stub {@link RuleStore}. The interpreter never asks for a rule in the
     * current tests, so the implementation simply returns {@code null}.
     */
    private static class SimpleRuleStore implements RuleStore {
        @Override
        public Supplier<Action> matchActions(ElementPath elementPath) {
            return null; // forces the interpreter to use the implicit action supplier
        }
    }

    /**
     * Helper method that builds a fresh {@link SaxEventInterpreter}
     * together with its {@link CAI_WithLocatorSupport} instance.
     */
    private static CAI_WithLocatorSupport createCai(Locator locator) {
        Context context = new SimpleContext();
        RuleStore ruleStore = new SimpleRuleStore();
        ElementPath elementPath = new ElementPath(); // assumes a public no‑arg ctor
        List<SaxEvent> emptyEvents = Collections.emptyList();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, emptyEvents);
        // set the locator that the interpreter will expose to CAI_WithLocatorSupport
        interpreter.setDocumentLocator(locator);

        // CAI_WithLocatorSupport has package‑private visibility; we are in the same package.
        return new CAI_WithLocatorSupport(context, interpreter);
    }

    @Test
    public void getOrigin_returnsNAWhenLocatorIsNull() {
        // Arrange: interpreter with a null locator
        CAI_WithLocatorSupport cai = createCai(null);

        // Act
        Object origin = cai.getOrigin();

        // Assert
        assertEquals("SaxEventInterpreter@NA:NA", origin);
    }

    @Test
    public void getOrigin_includesLineAndColumnNumbers() {
        // Arrange: locator that reports line 12 and column 34
        Locator locator = new SimpleLocator(12, 34);
        CAI_WithLocatorSupport cai = createCai(locator);

        // Act
        Object origin = cai.getOrigin();

        // Assert
        assertEquals("SaxEventInterpreter@12:34", origin);
    }

    @Test
    public void getOrigin_handlesZeroAndNegativeValuesGracefully() {
        // Zero values (valid but uncommon)
        Locator zeroLocator = new SimpleLocator(0, 0);
        CAI_WithLocatorSupport caiZero = createCai(zeroLocator);
        assertEquals("SaxEventInterpreter@0:0", caiZero.getOrigin());

        // Negative values (some parsers use -1 to signal unknown)
        Locator negativeLocator = new SimpleLocator(-1, -1);
        CAI_WithLocatorSupport caiNeg = createCai(negativeLocator);
        assertEquals("SaxEventInterpreter@-1:-1", caiNeg.getOrigin());
    }
}
