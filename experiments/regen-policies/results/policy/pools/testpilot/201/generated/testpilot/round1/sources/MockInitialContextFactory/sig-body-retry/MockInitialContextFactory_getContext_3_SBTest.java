package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.MockInitialContextFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class MockInitialContextFactory_getContext_3_SBTest {

    @Test
    public void testGetContext() {
        // Obtain the context for the first time
        MockInitialContextFactory.MockInitialContext ctx1 = MockInitialContextFactory.getContext();
        // The returned context must not be null
        assertNotNull("MockInitialContextFactory.getContext() should not return null", ctx1);

        // Obtain the context a second time
        MockInitialContextFactory.MockInitialContext ctx2 = MockInitialContextFactory.getContext();

        // Subsequent calls must return the exact same instance (singleton behaviour)
        assertSame("MockInitialContextFactory.getContext() should return the same instance on subsequent calls", ctx1, ctx2);
    }
}
