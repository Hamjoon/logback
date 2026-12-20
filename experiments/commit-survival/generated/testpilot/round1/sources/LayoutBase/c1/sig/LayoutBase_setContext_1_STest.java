package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.spi.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

public class LayoutBase_setContext_1_STest {

    @Test
    public void testSetContext() {
        // Arrange: create a mock Context and a concrete LayoutBase instance
        Context mockContext = Mockito.mock(Context.class);
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return null; // simple stub implementation
            }
        };

        // Act: set the mock context
        layout.setContext(mockContext);

        // Assert: the layout should return the same context instance
        assertThat(layout.getContext(), is(mockContext));

        // Additional check: a second call should replace the context
        Context anotherContext = Mockito.mock(Context.class);
        layout.setContext(anotherContext);
        assertThat(layout.getContext(), is(anotherContext));
    }
}
