package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests for {@link SaxEventInterpreter#getRuleStore()}.
 */
public class SaxEventInterpreter_getRuleStore_14_SBTest {

    @Test
    public void testGetRuleStore() {
        // Arrange: create a mock Context and the other required constructor arguments
        Context mockContext = Mockito.mock(Context.class);
        RuleStore defaultStore = new DefaultRuleStore();          // the default RuleStore
        ElementPath elementPath = new ElementPath();              // empty element path
        List<SaxEvent> saxEvents = new ArrayList<>();             // empty event list

        // The interpreter should provide a non‑null default RuleStore after construction
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext, defaultStore, elementPath, saxEvents);
        RuleStore retrievedDefault = interpreter.getRuleStore();
        assertNotNull("Default RuleStore should not be null", retrievedDefault);
        assertSame("The RuleStore returned should be the one supplied to the constructor",
                defaultStore, retrievedDefault);

        // Act: create a new interpreter with a mocked RuleStore
        RuleStore mockStore = Mockito.mock(RuleStore.class);
        SaxEventInterpreter interpreterWithMock = new SaxEventInterpreter(
                mockContext, mockStore, elementPath, saxEvents);

        // Assert: getRuleStore must return the mock that was set via the constructor
        RuleStore retrievedMock = interpreterWithMock.getRuleStore();
        assertSame("getRuleStore should return the RuleStore that was supplied to the constructor",
                mockStore, retrievedMock);
    }
}
