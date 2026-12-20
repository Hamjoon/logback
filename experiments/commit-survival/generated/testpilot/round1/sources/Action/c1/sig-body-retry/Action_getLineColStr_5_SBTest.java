package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;

/**
 * Tests the protected {@code getLineColStr} method of {@link Action}.
 */
public class Action_getLineColStr_5_SBTest {

    /**
     * Subclass of {@link Action} that makes {@code getLineColStr} publicly accessible for testing.
     * All abstract methods are implemented as no‑ops.
     */
    private static class TestableAction extends Action {

        @Override
        public void begin(InterpretationContext ic, String name, Attributes attributes) throws ActionException {
            // no‑op for test
        }

        @Override
        public void end(InterpretationContext ic) throws ActionException {
            // no‑op for test
        }

        public String exposeGetLineColStr(SaxEventInterpretationContext ctx) {
            return super.getLineColStr(ctx);
        }
    }

    @Test
    public void testGetLineColStr() {
        // Arrange: mock Locator to return known line/column numbers
        Locator mockLocator = mock(Locator.class);
        when(mockLocator.getLineNumber()).thenReturn(42);
        when(mockLocator.getColumnNumber()).thenReturn(7);

        // Create a real SaxEventInterpretationContext and inject the mocked locator
        ContextBase context = new ContextBase();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(context);
        ctx.setLocator(mockLocator);

        // Create the testable action
        TestableAction action = new TestableAction();

        // Act: invoke the method under test
        String result = action.exposeGetLineColStr(ctx);

        // Assert: verify the formatted string matches expectations
        assertThat(result, is("line: 42, column: 7"));
    }
}
