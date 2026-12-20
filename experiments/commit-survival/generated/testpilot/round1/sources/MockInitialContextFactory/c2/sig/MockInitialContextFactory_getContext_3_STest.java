package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.MockInitialContextFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MockInitialContextFactory_getContext_3_STest {

    @Test
    public void testGetContext() {
        // Obtain the mock initial context
        Object ctx = MockInitialContextFactory.getContext();

        // The context must not be null
        assertNotNull("MockInitialContextFactory.getContext() returned null", ctx);

        // It must be an instance of the expected inner class
        assertThat(ctx, instanceOf(MockInitialContextFactory.MockInitialContext.class));

        // Subsequent calls should return the same instance (factory caches the context)
        Object ctx2 = MockInitialContextFactory.getContext();
        assertSame("Subsequent calls to getContext() should return the same instance", ctx, ctx2);
    }
}
