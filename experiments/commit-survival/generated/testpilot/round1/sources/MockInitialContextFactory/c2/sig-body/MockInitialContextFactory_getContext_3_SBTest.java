package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.MockInitialContextFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class MockInitialContextFactory_getContext_3_SBTest {

    @Test
    public void testGetContext() {
        // Retrieve the context for the first time
        MockInitialContextFactory.MockInitialContext ctx1 = MockInitialContextFactory.getContext();
        // The returned context should not be null
        assertNotNull("First call to getContext() returned null", ctx1);

        // Retrieve the context a second time
        MockInitialContextFactory.MockInitialContext ctx2 = MockInitialContextFactory.getContext();
        // The factory should return the same instance each time (singleton behavior)
        assertSame("Subsequent calls to getContext() should return the same instance", ctx1, ctx2);
    }
}
