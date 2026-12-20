package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

/**
 * Tests for {@link Action#getColumnNumber(SaxEventInterpretationContext)}.
 */
public class Action_getColumnNumber_3_SBTest {

    /**
     * Concrete subclass that makes the protected method visible for testing
     * and provides no‑op implementations of the abstract {@code Action}
     * methods.
     */
    private static class TestableAction extends Action {

        @Override
        public void begin(SaxEventInterpretationContext context, String name, Attributes attributes)
                throws ActionException {
            // no‑op for the purpose of this test
        }

        @Override
        public void end(SaxEventInterpretationContext context, String name) throws ActionException {
            // no‑op for the purpose of this test
        }

        int exposeGetColumnNumber(SaxEventInterpretationContext ctx) {
            return super.getColumnNumber(ctx);
        }
    }

    @Test
    public void testGetColumnNumber() {
        // ----- scenario 1: interpreter and locator are present -----
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        Locator locator = Mockito.mock(Locator.class);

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
