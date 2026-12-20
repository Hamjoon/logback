package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getLocator_8_STest {

    @Test
    public void testGetLocator() {
        // Arrange: create the required constructor arguments
        Context mockContext = Mockito.mock(Context.class);
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath elementPath = new ElementPath();               // default, empty path
        List<SaxEvent> saxEventList = new ArrayList<>();           // empty list

        // Create the interpreter with the mocked dependencies
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext,
                mockRuleStore,
                elementPath,
                saxEventList
        );

        // Mock a Locator instance
        Locator mockLocator = Mockito.mock(Locator.class);

        // Act: set the locator via the ContentHandler method
        interpreter.setDocumentLocator(mockLocator);

        // Assert: getLocator should return the same instance that was set
        assertSame(
                "The locator returned by getLocator() should be the one set via setDocumentLocator()",
                mockLocator,
                interpreter.getLocator()
        );
    }
}
