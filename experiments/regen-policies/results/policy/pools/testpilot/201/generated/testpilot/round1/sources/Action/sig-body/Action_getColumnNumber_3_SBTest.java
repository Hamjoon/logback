package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Locator;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Action#getColumnNumber(SaxEventInterpretationContext)}.
 */
public class Action_getColumnNumber_3_SBTest {

    /**
     * Subclass that makes the protected method visible for testing.
     */
    private static class TestableAction extends Action {
        int exposeGetColumnNumber(SaxEventInterpretationContext ctx) {
            return super.getColumnNumber(ctx);
        }
    }

    @Test
    public void testGetColumnNumber() {
        // ----- scenario 1: interpreter and locator are present -----
        // Mock the required collaborators
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        Locator locator = Mockito.mock(Locator.class);

        // Define mock behaviour
        Mockito.when(ctx.getSaxEventInterpreter()).thenReturn(interpreter);
        Mockito.when(interpreter.getLocator()).thenReturn(locator);
        Mockito.when(locator.getColumnNumber()).thenReturn(42);

        TestableAction action = new TestableAction();
        int column = action.exposeGetColumnNumber(ctx);
        assertThat("Column number should be taken from the locator", column, is(42));

        // ----- scenario 2: interpreter is null -----
        SaxEventInterpretationContext ctxNoInterpreter = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctxNoInterpreter.getSaxEventInterpreter()).thenReturn(null);
        int columnWhenNoInterpreter = action.exposeGetColumnNumber(ctxNoInterpreter);
        assertThat("When interpreter is null, column number should be -1", columnWhenNoInterpreter, is(-1));

        // ----- scenario 3: interpreter present but locator is null -----
        SaxEventInterpretationContext ctxNoLocator = Mockito.mock(SaxEventInterpretationContext.class);
        SaxEventInterpreter interpreterNoLocator = Mockito.mock(SaxEventInterpreter.class);
        Mockito.when(ctxNoLocator.getSaxEventInterpreter()).thenReturn(interpreterNoLocator);
        Mockito.when(interpreterNoLocator.getLocator()).thenReturn(null);
        int columnWhenNoLocator = action.exposeGetColumnNumber(ctxNoLocator);
        assertThat("When locator is null, column number should be -1", columnWhenNoLocator, is(-1));
    }
}
