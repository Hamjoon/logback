package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SaxEvent;
import org.junit.Test;
import org.xml.sax.Locator;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpreter#getLocator()}.
 */
public class SaxEventInterpreter_getLocator_8_SBTest {

    @Test
    public void testGetLocator() {
        // Arrange: create mocks for the constructor arguments
        Context mockContext = Mockito.mock(Context.class);
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> emptyEventList = new ArrayList<>();

        // Create the interpreter with the required constructor
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext, mockRuleStore, mockElementPath, emptyEventList);

        // Arrange: create a mock Locator
        Locator mockLocator = Mockito.mock(Locator.class);

        // Act: set the locator on the interpreter (the method name in the real class is setDocumentLocator)
        interpreter.setDocumentLocator(mockLocator);

        // Assert: getLocator should return the same instance that was set
        assertSame(
                "The locator returned by getLocator() should be the one that was set",
                mockLocator,
                interpreter.getLocator()
        );
    }
}
