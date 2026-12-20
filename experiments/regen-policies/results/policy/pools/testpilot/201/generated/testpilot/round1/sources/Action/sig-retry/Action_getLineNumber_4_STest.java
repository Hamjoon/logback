package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Locator;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;

public class Action_getLineNumber_4_STest {

    @Test
    public void testGetLineNumber_normalFlow() {
        // Arrange – a fully‑wired context that returns a locator with line number 42
        InterpretationContext dummyIc = mock(InterpretationContext.class);
        SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);
        Locator locator = mock(Locator.class);
        when(interpreter.getLocator()).thenReturn(locator);
        when(locator.getLineNumber()).thenReturn(42);

        SaxEventInterpretationContext ctx =
                new SaxEventInterpretationContext(dummyIc, interpreter);

        // Act
        int line = Action.getLineNumber(ctx);

        // Assert
        assertThat(line, is(42));
    }

    @Test
    public void testGetLineNumber_nullContext() {
        // A null context must yield the sentinel value –1
        assertThat(Action.getLineNumber(null), is(-1));
    }

    @Test
    public void testGetLineNumber_nullLocator() {
        // Arrange – interpreter returns a null locator
        InterpretationContext dummyIc = mock(InterpretationContext.class);
        SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);
        when(interpreter.getLocator()).thenReturn(null);

        SaxEventInterpretationContext ctx =
                new SaxEventInterpretationContext(dummyIc, interpreter);

        // Act & Assert
        assertThat(Action.getLineNumber(ctx), is(-1));
    }

    @Test
    public void testGetLineNumber_nullInterpreter() {
        // Arrange – a context whose interpreter reference is null.
        // The constructor of SaxEventInterpretationContext requires an interpreter,
        // so we create a subclass that overrides the accessor used by Action.
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null) {
            @Override
            public SaxEventInterpreter getInterpreter() {
                return null; // force the interpreter to be null
            }
        };

        // Act & Assert
        assertThat(Action.getLineNumber(ctx), is(-1));
    }
}
