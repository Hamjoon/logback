package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.Locator;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpreter#getLocator()}.
 */
public class SaxEventInterpreter_getLocator_8_STest {

    @Test
    public void testGetLocator() {
        // Arrange: create mocks for all constructor dependencies
        Context mockContext = Mockito.mock(Context.class);
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> emptyEventList = Collections.emptyList();

        // Create the interpreter with the mocked dependencies
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext,
                mockRuleStore,
                mockElementPath,
                emptyEventList
        );

        // Initially the locator should be null
        assertThat("Locator should be null before being set", interpreter.getLocator(), nullValue());

        // Create a mock Locator and set it on the interpreter
        Locator mockLocator = Mockito.mock(Locator.class);
        interpreter.setDocumentLocator(mockLocator);

        // Act: retrieve the locator via the method under test
        Locator returnedLocator = interpreter.getLocator();

        // Assert: the returned locator must be the same instance that was set
        assertThat(
                "Locator returned by getLocator() must be the one set via setDocumentLocator()",
                returnedLocator,
                sameInstance(mockLocator)
        );
    }
}
