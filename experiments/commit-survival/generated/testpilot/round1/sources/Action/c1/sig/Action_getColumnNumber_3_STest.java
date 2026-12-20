package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import static org.junit.Assert.assertEquals;

public class Action_getColumnNumber_3_STest {

    /**
     * Tests the protected {@code getColumnNumber} method of {@link Action}.
     * <p>
     * The test verifies three situations in a single test method (as required):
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
    @Test
    public void testGetColumnNumber() {
        // -----------------------------------------------------------------
        // 1. Normal case – context and locator are present, column = 123
        // -----------------------------------------------------------------
        SaxEventInterpretationContext ctxWithLocator = Mockito.mock(SaxEventInterpretationContext.class);
        Locator locator = Mockito.mock(Locator.class);
        Mockito.when(ctxWithLocator.getLocator()).thenReturn(locator);
        Mockito.when(locator.getColumnNumber()).thenReturn(123);

        // -----------------------------------------------------------------
        // 2. Edge case – context is null
        // -----------------------------------------------------------------
        SaxEventInterpretationContext nullContext = null;

        // -----------------------------------------------------------------
        // 3. Edge case – context present but locator is null
        // -----------------------------------------------------------------
        SaxEventInterpretationContext ctxWithoutLocator = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctxWithoutLocator.getLocator()).thenReturn(null);

        // -----------------------------------------------------------------
        // Create a concrete Action subclass that exposes the protected method
        // -----------------------------------------------------------------
        Action testAction = new Action() {
            @Override
            public void begin(SaxEventInterpretationContext ic, String name, org.w3c.dom.Element e) throws ActionException {
                // no‑op for this test
            }

            @Override
            public void end(SaxEventInterpretationContext ic, String name) throws ActionException {
                // no‑op for this test
            }

            // Public wrapper to call the protected method
            public int callGetColumnNumber(SaxEventInterpretationContext ic) {
                return super.getColumnNumber(ic);
            }
        };

        // -----------------------------------------------------------------
        // Assertions
        // -----------------------------------------------------------------
        // Normal case
        assertEquals("Column number should be delegated to the locator", 123,
                ((Action) testAction).callGetColumnNumber(ctxWithLocator));

        // Null context
        assertEquals("Null context should yield -1", -1,
                ((Action) testAction).callGetColumnNumber(nullContext));

        // Context with null locator
        assertEquals("Null locator should yield -1", -1,
                ((Action) testAction).callGetColumnNumber(ctxWithoutLocator));
    }
}
