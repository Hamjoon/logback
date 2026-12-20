package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import java.util.ArrayList;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getLocator_8_SBTest {

    @Test
    public void testGetLocator() {
        // Arrange – create a minimal ActionList and a mock Context
        Context mockContext = Mockito.mock(Context.class);
        ActionList actionList = new ActionList();

        // Create a mock of the abstract SaxEventInterpreter that calls real methods
        SaxEventInterpreter interpreter = Mockito.mock(
                SaxEventInterpreter.class,
                Mockito.withSettings()
                        .useConstructor(mockContext, actionList)
                        .defaultAnswer(Mockito.CALLS_REAL_METHODS));

        // Initially the locator should be null
        assertNull("Locator should be null before being set", interpreter.getLocator());

        // Act – set a mock Locator via the ContentHandler callback
        Locator mockLocator = Mockito.mock(Locator.class);
        interpreter.setDocumentLocator(mockLocator); // ContentHandler method

        // Assert – getLocator should return the same instance that was set
        assertSame("getLocator should return the Locator that was set", mockLocator, interpreter.getLocator());
    }
}

/**
 * Minimal stub of Logback's {@code ActionList} to satisfy the test compilation.
 * In the real Logback library this class extends {@code ArrayList<Action>}.
 */
class ActionList extends ArrayList<Action> {
    // No additional behaviour required for the test.
}
