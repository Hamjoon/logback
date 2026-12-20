package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getLocator_8_STest {

    @Test
    public void testGetLocator() {
        // Arrange: create the required mocks and an empty event list
        Context mockContext = Mockito.mock(Context.class);
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> emptyEventList = Collections.emptyList();

        // Act: instantiate the interpreter with all required constructor arguments
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext,
                mockRuleStore,
                mockElementPath,
                emptyEventList
        );

        // Retrieve the locator from the interpreter
        Locator locator = interpreter.getLocator();

        // Assert: the locator should not be null and should be the interpreter itself
        assertNotNull("Locator should not be null", locator);
        assertSame("Locator should be the interpreter instance itself", interpreter, locator);
    }
}
