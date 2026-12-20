package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LayoutBase_setContext_1_SBTest {

    @Test
    public void testSetContext() {
        // Create a concrete instance of the abstract LayoutBase class
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // Minimal implementation for testing purposes
                return event;
            }
        };

        // Mock a Context instance
        Context mockContext = Mockito.mock(Context.class);

        // Invoke the method under test
        layout.setContext(mockContext);

        // Verify that the internal context field was set correctly
        assertSame("The context should be set to the mock instance", mockContext, layout.getContext());
    }
}
