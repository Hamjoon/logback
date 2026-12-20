package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link SaxEventInterpreter#getRuleStore()}.
 */
public class SaxEventInterpreter_getRuleStore_14_STest {

    @Test
    public void testGetRuleStore() {
        // Arrange: create a mock Context (the interpreter only needs a non‑null reference)
        Context mockContext = Mockito.mock(Context.class);

        // Create a RuleStore instance that we will pass to the interpreter
        SimpleRuleStore customStore = new SimpleRuleStore(mockContext);

        // The other constructor arguments can be simple empty objects
        ElementPath elementPath = new ElementPath();
        List<SaxEvent> emptyEventList = new ArrayList<>();

        // Act: instantiate the interpreter with the custom RuleStore
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext, customStore, elementPath, emptyEventList);

        // Assert: getRuleStore now returns the custom store we supplied
        RuleStore retrievedStore = interpreter.getRuleStore();
        assertSame("getRuleStore should return the store that was supplied via the constructor",
                customStore, retrievedStore);
    }
}
