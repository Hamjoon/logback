package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getLocator_8_SBTest {

    @Test
    public void testGetLocator() {
        // Arrange: mock the required Context, Locator and the additional constructor dependencies
        Context mockContext = Mockito.mock(Context.class);
        Locator mockLocator = Mockito.mock(Locator.class);
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> emptyEventList = Collections.emptyList();

        // Act: create the interpreter with all required arguments and set the locator via the ContentHandler method
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext,
                mockRuleStore,
                mockElementPath,
                emptyEventList
        );
        interpreter.setDocumentLocator(mockLocator);

        // Assert: getLocator should return the same instance that was set
        assertSame(
                "The locator returned by getLocator() should be the one set via setDocumentLocator()",
                mockLocator,
                interpreter.getLocator()
        );
    }
}
