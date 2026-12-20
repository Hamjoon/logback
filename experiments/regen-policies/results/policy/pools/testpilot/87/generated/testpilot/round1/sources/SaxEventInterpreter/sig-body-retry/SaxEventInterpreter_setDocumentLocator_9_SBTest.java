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
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Test for {@link SaxEventInterpreter#setDocumentLocator(org.xml.sax.Locator)}.
 */
public class SaxEventInterpreter_setDocumentLocator_9_SBTest {

    @Test
    public void testSetDocumentLocator() throws Exception {
        // Arrange: create interpreter with the required constructor arguments
        Context mockContext = Mockito.mock(Context.class);
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> emptyEventList = new ArrayList<>();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext,
                mockRuleStore,
                mockElementPath,
                emptyEventList
        );

        Locator mockLocator = Mockito.mock(Locator.class);

        // Act: set the document locator
        interpreter.setDocumentLocator(mockLocator);

        // Assert: the private field 'locator' now holds the same instance
        Field locatorField = SaxEventInterpreter.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        Object storedLocator = locatorField.get(interpreter);
        assertSame(
                "The locator stored inside SaxEventInterpreter should be the one passed to setDocumentLocator",
                mockLocator,
                storedLocator
        );
    }
}
