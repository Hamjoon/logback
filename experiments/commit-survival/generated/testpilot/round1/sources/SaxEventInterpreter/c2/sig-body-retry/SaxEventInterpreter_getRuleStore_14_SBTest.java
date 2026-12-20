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
 *
 * The test verifies that the {@code SaxEventInterpreter} returns the {@code RuleStore}
 * instance supplied via its constructor.
 */
public class SaxEventInterpreter_getRuleStore_14_SBTest {

    @Test
    public void testGetRuleStore() {
        // Arrange: create the required collaborators
        Context mockContext = Mockito.mock(Context.class);
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> emptyEventList = new ArrayList<>();

        // Act: instantiate the interpreter with the mocked dependencies
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext,
                mockRuleStore,
                mockElementPath,
                emptyEventList
        );

        // Assert: the RuleStore returned by the interpreter is the same instance that was injected
        assertNotNull("RuleStore should not be null", interpreter.getRuleStore());
        assertSame("getRuleStore should return the RuleStore supplied via the constructor",
                mockRuleStore, interpreter.getRuleStore());
    }
}
