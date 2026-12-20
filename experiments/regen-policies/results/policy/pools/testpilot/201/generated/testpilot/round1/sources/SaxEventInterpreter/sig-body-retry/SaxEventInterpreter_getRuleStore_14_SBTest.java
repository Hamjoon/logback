package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertSame;

/**
 * Test for {@link SaxEventInterpreter#getRuleStore()}.
 */
public class SaxEventInterpreter_getRuleStore_14_SBTest {

    @Test
    public void testGetRuleStore() {
        // Arrange: create mocks for the required collaborators
        Context mockContext = Mockito.mock(Context.class);
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> emptyEventList = Collections.emptyList();

        // Act: instantiate the interpreter with the mocked collaborators
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext,
                mockRuleStore,
                mockElementPath,
                emptyEventList
        );

        // Assert: the getter should return the same RuleStore instance that was supplied
        assertSame(
                "The returned RuleStore should be the same instance that was passed to the constructor",
                mockRuleStore,
                interpreter.getRuleStore()
        );
    }
}
