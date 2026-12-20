package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpreter#getSaxEventInterpretationContext()}.
 */
public class SaxEventInterpreter_getSaxEventInterpretationContext_3_STest {

    @Test
    public void testGetSaxEventInterpretationContext() {
        // Arrange: create a mock Context, RuleStore and ElementPath and a minimal event list
        Context mockContext = Mockito.mock(Context.class);
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> emptyEventList = new ArrayList<>();

        // SaxEventInterpreter is abstract, so we provide a no‑op implementation
        SaxEventInterpreter interpreter = new SaxEventInterpreter(mockContext,
                                                                mockRuleStore,
                                                                mockElementPath,
                                                                emptyEventList) {
            @Override
            protected void interpret(SaxEvent event) {
                // no‑op for this test
            }
        };

        // Act: retrieve the interpretation context
        SaxEventInterpreter.SaxEventInterpretationContext ic = interpreter.getSaxEventInterpretationContext();

        // Assert: the returned object is not null and wraps the same Context we supplied
        assertNotNull("Interpretation context should not be null", ic);
        assertSame("Interpretation context should hold the original Context",
                mockContext, ic.getContext());
    }
}
