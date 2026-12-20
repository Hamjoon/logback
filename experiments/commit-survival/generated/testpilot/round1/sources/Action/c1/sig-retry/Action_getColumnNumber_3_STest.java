package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code getColumnNumber} method of {@link Action}.
 *
 * <p>The test verifies three situations in a single test method (as required):
 * <ul>
 *   <li>When a non‑null {@link SaxEventInterpretationContext} with a non‑null {@link Locator}
 *       returning a specific column number is supplied, the method returns that number.</li>
 *   <li>When the supplied {@code SaxEventInterpretationContext} is {@code null},
 *       the method returns {@code -1}.</li>
 *   <li>When the supplied context is non‑null but its {@code Locator} is {@code null},
 *       the method also returns {@code -1}.</li>
 * </ul>
 * </p>
 */
public class Action_getColumnNumber_3_STest {

    /**
     * Concrete {@link Action} subclass that exposes the protected {@code getColumnNumber}
     * method via a public wrapper.
     */
    private static class TestAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes) throws ActionException {
            // no‑op for this test
        }

        @Override
        public void end(SaxEventInterpretationContext ic, String name) throws ActionException {
            // no‑op for this test
        }

        /** Public wrapper to call the protected method. */
        public int callGetColumnNumber(SaxEventInterpretationContext ic) {
            return super.getColumnNumber(ic);
        }
    }

    @Test
    public void testGetColumnNumber() {
        // -----------------------------------------------------------------
        // 1. Normal case – context and locator are present, column = 123
        // -----------------------------------------------------------------
        Locator locator = Mockito.mock(Locator.class);
        Mockito.when(locator.getColumnNumber()).thenReturn(123);

        SaxEventInterpretationContext ctxWithLocator = new SaxEventInterpretationContext();
        ctxWithLocator.setLocator(locator);          // real instance, not a mock

        // -----------------------------------------------------------------
        // 2. Edge case – context is null
        // -----------------------------------------------------------------
        SaxEventInterpretationContext nullContext = null;

        // -----------------------------------------------------------------
        // 3. Edge case – context present but locator is null
        // -----------------------------------------------------------------
        SaxEventInterpretationContext ctxWithoutLocator = new SaxEventInterpretationContext();
        // do NOT set a locator – it stays null

        // -----------------------------------------------------------------
        // Create the concrete Action subclass
        // -----------------------------------------------------------------
        TestAction testAction = new TestAction();

        // -----------------------------------------------------------------
        // Assertions
        // -----------------------------------------------------------------
        // Normal case
        assertEquals("Column number should be delegated to the locator", 123,
                testAction.callGetColumnNumber(ctxWithLocator));

        // Null context
        assertEquals("Null context should yield -1", -1,
                testAction.callGetColumnNumber(nullContext));

        // Context with null locator
        assertEquals("Null locator should yield -1", -1,
                testAction.callGetColumnNumber(ctxWithoutLocator));
    }
}
