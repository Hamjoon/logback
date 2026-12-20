package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getRuleStore_14_STest {

    @Test
    public void testGetRuleStore() {
        // Arrange: create a mock RuleStore and a real Context
        Context context = new ContextBase();
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);

        // The SaxEventInterpreter constructor also requires an ElementPath and a List<SaxEvent>.
        // For the purpose of this test we can safely pass a fresh ElementPath instance and an empty list.
        ElementPath elementPath = new ElementPath();
        List<SaxEvent> emptyEventList = Collections.emptyList();

        // Act: instantiate the interpreter with the mock RuleStore and the additional required arguments
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, mockRuleStore, elementPath, emptyEventList);

        // Assert: getRuleStore should return the same instance that was supplied
        assertSame(
                "The RuleStore returned by getRuleStore() should be the same instance passed to the constructor",
                mockRuleStore,
                interpreter.getRuleStore()
        );
    }
}
