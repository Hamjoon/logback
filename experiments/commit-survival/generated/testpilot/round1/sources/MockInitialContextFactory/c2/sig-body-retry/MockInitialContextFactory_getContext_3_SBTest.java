package ch.qos.logback.core.testUtil;

import org.junit.Test;

import javax.naming.Context;

import static org.junit.Assert.*;

public class MockInitialContextFactory_getContext_3_SBTest {

    @Test
    public void testGetContext() {
        // Retrieve the context for the first time
        Context ctx1 = MockInitialContextFactory.getContext();
        // The returned context should not be null
        assertNotNull("First call to getContext() returned null", ctx1);

        // Retrieve the context a second time
        Context ctx2 = MockInitialContextFactory.getContext();
        // The factory should return the same instance each time (singleton behavior)
        assertSame("Subsequent calls to getContext() should return the same instance", ctx1, ctx2);
    }
}
