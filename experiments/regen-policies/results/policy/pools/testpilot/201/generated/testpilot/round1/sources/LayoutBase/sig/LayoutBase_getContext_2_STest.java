package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link LayoutBase#getContext()}.
 */
public class LayoutBase_getContext_2_STest {

    // Simple concrete implementation of the abstract LayoutBase
    private static class DummyLayout extends LayoutBase<String> {
        @Override
        public String doLayout(String event) {
            // trivial implementation – just return the event string
            return event;
        }
    }

    @Test
    public void testGetContext() {
        // Arrange: create layout and a mock Context
        DummyLayout layout = new DummyLayout();
        assertNull("Context should be null before it is set", layout.getContext());

        Context mockContext = Mockito.mock(Context.class);

        // Act: set the context
        layout.setContext(mockContext);

        // Assert: getContext returns the same instance that was set
        assertThat("getContext should return the context that was set",
                layout.getContext(),
                Matchers.sameInstance(mockContext));
    }
}
