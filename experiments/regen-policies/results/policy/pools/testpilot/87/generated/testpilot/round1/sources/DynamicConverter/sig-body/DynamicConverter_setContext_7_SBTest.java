package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class DynamicConverter_setContext_7_SBTest {

    @Test
    public void testSetContext() {
        // arrange
        Context mockContext = Mockito.mock(Context.class);
        TestDynamicConverter converter = new TestDynamicConverter();

        // pre‑condition: no context is set
        assertNull(converter.cab.getContext());

        // act
        converter.setContext(mockContext);

        // assert: the ContextAwareBase inside the converter now holds the supplied context
        assertSame("Context should be delegated to the internal ContextAwareBase",
                mockContext, converter.cab.getContext());
    }

    // Minimal concrete subclass of the abstract DynamicConverter so we can instantiate it.
    private static class TestDynamicConverter extends DynamicConverter<Object> {
        @Override
        protected String convert(Object event) {
            return null; // not relevant for this test
        }
    }
}
