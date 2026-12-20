package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.Context; // corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutBase#setContext(Context)}.
 */
public class LayoutBase_setContext_1_SBTest {

    @Test
    public void testSetContext() {
        // Arrange: create a mock Context and a concrete LayoutBase instance
        Context mockContext = Mockito.mock(Context.class);
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // Not needed for this test
                return null;
            }
        };

        // Act: set the context
        layout.setContext(mockContext);

        // Assert: the internal context should be the same instance we passed
        assertThat(layout.getContext(), Matchers.sameInstance(mockContext));
    }
}
