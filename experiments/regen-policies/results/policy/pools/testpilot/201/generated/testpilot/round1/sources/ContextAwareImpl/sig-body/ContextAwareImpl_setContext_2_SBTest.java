package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

public class ContextAwareImpl_setContext_2_SBTest {

    @Test
    public void testSetContext() {
        // Arrange
        ContextAwareImpl impl = new ContextAwareImpl();
        Context ctx1 = Mockito.mock(Context.class);
        Context ctx2 = Mockito.mock(Context.class);

        // Act & Assert – first set should succeed
        impl.setContext(ctx1);
        assertThat("Context should be set to ctx1", impl.getContext(), sameInstance(ctx1));

        // Act & Assert – setting the same instance again should be a no‑op, not throw
        impl.setContext(ctx1);
        assertThat("Context should remain ctx1 after re‑setting same instance", impl.getContext(), sameInstance(ctx1));

        // Act & Assert – setting a different context must throw IllegalStateException
        try {
            impl.setContext(ctx2);
            fail("Expected IllegalStateException when setting a different Context");
        } catch (IllegalStateException ise) {
            // expected exception
            assertThat(ise.getMessage(), containsString("Context has been already set"));
        }

        // Verify that the original context is still unchanged
        assertThat("Context should still be ctx1 after failed attempt", impl.getContext(), sameInstance(ctx1));
    }
}
