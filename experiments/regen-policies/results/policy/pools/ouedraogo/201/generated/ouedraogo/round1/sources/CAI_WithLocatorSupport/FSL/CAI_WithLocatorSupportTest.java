package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import org.junit.Test;
import org.xml.sax.Locator;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class CAI_WithLocatorSupportTest {

    /**
     * Minimal {@link RuleStore} implementation that never matches any action.
     */
    private static class EmptyRuleStore implements RuleStore {
        @Override
        public Supplier<Action> matchActions(ElementPath elementPath) {
            return null; // no explicit action found
        }
    }

    /**
     * Simple {@link Locator} implementation for testing.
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
        @Override public int getCharacterOffset() { return -1; }
        @Override public void setSystemId(String systemId) {}
        @Override public void setPublicId(String publicId) {}
    }

    /**
     * Helper to obtain the private {@code cai} field from a {@link SaxEventInterpreter}
     * instance.
     */
    private static CAI_WithLocatorSupport getCai(SaxEventInterpreter interpreter) throws Exception {
        Field f = SaxEventInterpreter.class.getDeclaredField("cai");
        f.setAccessible(true);
        return (CAI_WithLocatorSupport) f.get(interpreter);
    }

    /**
     * Helper to invoke the protected {@code getOrigin()} method on the
     * {@link CAI_WithLocatorSupport} instance.
     */
    private static Object invokeGetOrigin(CAI_WithLocatorSupport cai) throws Exception {
        Method m = CAI_WithLocatorSupport.class.getDeclaredMethod("getOrigin");
        m.setAccessible(true);
        return m.invoke(cai);
    }

    @Test
    public void getOrigin_returnsLocatorInfoWhenLocatorIsSet() throws Exception {
        // Arrange
        ContextBase context = new ContextBase();
        RuleStore ruleStore = new EmptyRuleStore();
        ElementPath elementPath = new ElementPath(); // empty initial path
        List<SaxEvent> emptyEvents = Collections.emptyList();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, emptyEvents);
        SimpleLocator locator = new SimpleLocator(10, 20);
        interpreter.setDocumentLocator(locator);

        CAI_WithLocatorSupport cai = getCai(interpreter);

        // Act
        Object origin = invokeGetOrigin(cai);

        // Assert
        assertEquals("ch.qos.logback.core.joran.spi.SaxEventInterpreter@10:20", origin);
    }

    @Test
    public void getOrigin_returnsNAWhenLocatorIsNull() throws Exception {
        // Arrange
        ContextBase context = new ContextBase();
        RuleStore ruleStore = new EmptyRuleStore();
        ElementPath elementPath = new ElementPath();
        List<SaxEvent> emptyEvents = Collections.emptyList();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, emptyEvents);
        // Do NOT set a locator – it stays null

        CAI_WithLocatorSupport cai = getCai(interpreter);

        // Act
        Object origin = invokeGetOrigin(cai);

        // Assert
        assertEquals("ch.qos.logback.core.joran.spi.SaxEventInterpreter@NA:NA", origin);
    }

    @Test
    public void getOrigin_reflectsLatestLocatorAfterMultipleUpdates() throws Exception {
        // Arrange
        ContextBase context = new ContextBase();
        RuleStore ruleStore = new EmptyRuleStore();
        ElementPath elementPath = new ElementPath();
        List<SaxEvent> emptyEvents = Collections.emptyList();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, emptyEvents);
        CAI_WithLocatorSupport cai = getCai(interpreter);

        // First locator
        interpreter.setDocumentLocator(new SimpleLocator(5, 7));
        Object first = invokeGetOrigin(cai);
        assertEquals("ch.qos.logback.core.joran.spi.SaxEventInterpreter@5:7", first);

        // Update locator
        interpreter.setDocumentLocator(new SimpleLocator(42, 3));
        Object second = invokeGetOrigin(cai);
        assertEquals("ch.qos.logback.core.joran.spi.SaxEventInterpreter@42:3", second);
    }

    /**
     * Verify that the {@code getOrigin()} implementation never returns {@code null}
     * and always follows the pattern {@code SaxEventInterpreter@<line>:<col>}
     * (or {@code NA:NA} when no locator is present).
     */
    @Test
    public void getOrigin_neverReturnsNullAndMatchesPattern() throws Exception {
        // Arrange
        ContextBase context = new ContextBase();
        RuleStore ruleStore = new EmptyRuleStore();
        ElementPath elementPath = new ElementPath();
        List<SaxEvent> emptyEvents = Collections.emptyList();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, emptyEvents);
        CAI_WithLocatorSupport cai = getCai(interpreter);

        // No locator set
        Object originNoLocator = invokeGetOrigin(cai);
        assertNotNull(originNoLocator);
        assertTrue(originNoLocator.toString().matches("ch\\.qos\\.logback\\.core\\.joran\\.spi\\.SaxEventInterpreter@NA:NA"));

        // Set a locator
        interpreter.setDocumentLocator(new SimpleLocator(123, 456));
        Object originWithLocator = invokeGetOrigin(cai);
        assertNotNull(originWithLocator);
        assertTrue(originWithLocator.toString().matches("ch\\.qos\\.logback\\.core\\.joran\\.spi\\.SaxEventInterpreter@123:456"));
    }
}
