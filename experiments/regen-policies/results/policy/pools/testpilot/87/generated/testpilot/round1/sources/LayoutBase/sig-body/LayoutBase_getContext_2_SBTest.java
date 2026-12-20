package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutBase#getContext()}.
 */
public class LayoutBase_getContext_2_SBTest {

    @Test
    public void testGetContext() {
        // Create a concrete LayoutBase instance (LayoutBase is abstract)
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                return null; // not relevant for this test
            }
        };

        // Initially the context should be null
        assertNull("Context should be null before it is set", layout.getContext());

        // Mock a Context and set it on the layout
        Context mockContext = Mockito.mock(Context.class);
        layout.setContext(mockContext);

        // Verify that getContext returns the same instance that was set
        assertSame("getContext should return the Context that was set", mockContext, layout.getContext());
    }
}
