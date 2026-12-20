package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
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
 * Tests for {@link SaxEventInterpreter#setDocumentLocator(Locator)}.
 */
public class SaxEventInterpreter_setDocumentLocator_9_SBTest {

    @Test
    public void testSetDocumentLocator() throws Exception {
        // Arrange: create interpreter and a mock Locator
        Context context = Mockito.mock(Context.class);
        RuleStore ruleStore = Mockito.mock(RuleStore.class);
        ElementPath elementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> eventList = new ArrayList<>();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, eventList);
        Locator locator1 = Mockito.mock(Locator.class);
        Locator locator2 = Mockito.mock(Locator.class);

        // Act: set the locator the first time
        interpreter.setDocumentLocator(locator1);

        // Use reflection to read the private 'locator' field
        Field locatorField = SaxEventInterpreter.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        Object storedLocator = locatorField.get(interpreter);

        // Assert: the stored locator is the one we set
        assertSame("Locator should be stored after first call", locator1, storedLocator);

        // Act: set a different locator
        interpreter.setDocumentLocator(locator2);
        Object storedLocator2 = locatorField.get(interpreter);

        // Assert: the stored locator is now the second one
        assertSame("Locator should be replaced after second call", locator2, storedLocator2);
    }
}
