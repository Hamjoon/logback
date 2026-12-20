package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Locator;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests the protected {@code getLineColStr} method of {@link Action}.
 */
public class Action_getLineColStr_5_SBTest {

    /**
     * Subclass of {@link Action} that makes {@code getLineColStr} publicly accessible for testing.
     */
    private static class TestableAction extends Action {
        public String exposeGetLineColStr(SaxEventInterpretationContext ctx) {
            return super.getLineColStr(ctx);
        }
    }

    @Test
    public void testGetLineColStr() {
        // Arrange: mock Locator to return known line/column numbers
        Locator mockLocator = Mockito.mock(Locator.class);
        Mockito.when(mockLocator.getLineNumber()).thenReturn(42);
        Mockito.when(mockLocator.getColumnNumber()).thenReturn(7);

        // Mock the interpretation context to return the mocked locator
        SaxEventInterpretationContext mockCtx = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(mockCtx.getLocator()).thenReturn(mockLocator);

        // Create the testable action
        TestableAction action = new TestableAction();

        // Act: invoke the method under test
        String result = action.exposeGetLineColStr(mockCtx);

        // Assert: verify the formatted string matches expectations
        assertThat(result, is("line: 42, column: 7"));
    }
}
