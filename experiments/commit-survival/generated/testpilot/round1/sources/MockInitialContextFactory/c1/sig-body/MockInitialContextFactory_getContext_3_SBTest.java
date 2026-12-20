package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.MockInitialContextFactory;
import ch.qos.logback.core.testUtil.MockInitialContextFactory.MockInitialContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MockInitialContextFactory_getContext_3_SBTest {

    @Test
    public void testGetContext() {
        // First retrieval should return a non‑null MockInitialContext instance
        MockInitialContext ctx1 = MockInitialContextFactory.getContext();
        assertNotNull("First call to getContext() returned null", ctx1);
        assertThat(ctx1, instanceOf(MockInitialContext.class));

        // Subsequent retrievals should return the same instance (singleton behaviour)
        MockInitialContext ctx2 = MockInitialContextFactory.getContext();
        assertSame("Subsequent calls to getContext() should return the same instance", ctx1, ctx2);
    }
}
