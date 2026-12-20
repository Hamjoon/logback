package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link SaxEventInterpreter#getRuleStore()}.
 */
public class SaxEventInterpreter_getRuleStore_14_SBTest {

    @Test
    public void testGetRuleStore() {
        // Arrange: create mocks for the required collaborators
        Context mockContext = Mockito.mock(Context.class);
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);

        // Act: instantiate the interpreter with the mocked RuleStore
        SaxEventInterpreter interpreter = new SaxEventInterpreter(mockContext, mockRuleStore);

        // Assert: the getter should return the same RuleStore instance that was supplied
        assertSame("The returned RuleStore should be the same instance that was passed to the constructor",
                mockRuleStore, interpreter.getRuleStore());
    }
}
