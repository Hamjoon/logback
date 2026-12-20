package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import java.util.ArrayList;
import java.util.List;

/**
 * Test class for {@link SaxEventInterpreter#getLocator()}.
 */
public class SaxEventInterpreter_getLocator_8_STest {

    @Test
    public void testGetLocator() {
        // Mock the required constructor arguments.
        Context mockContext = Mockito.mock(Context.class);
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath elementPath = new ElementPath();
        List<SaxEvent> emptyEventList = new ArrayList<>();

        // Create the interpreter under test with the mocked dependencies.
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext, mockRuleStore, elementPath, emptyEventList);

        // Initially the locator should be null.
        assertNull("Locator should be null before it is set", interpreter.getLocator());

        // Create a mock Locator and set it on the interpreter.
        Locator mockLocator = Mockito.mock(Locator.class);
        interpreter.setDocumentLocator(mockLocator);

        // The getter must return the exact same instance that was set.
        assertSame(
                "Locator returned by getLocator() must be the one set via setDocumentLocator()",
                mockLocator,
                interpreter.getLocator()
        );
    }
}
