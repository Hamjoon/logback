package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.MockInitialContextFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import javax.naming.Context;

public class MockInitialContextFactory_getContext_3_STest {

    @Test
    public void testGetContext() {
        // First retrieval should yield a non‑null instance of the expected type
        Context ctx1 = MockInitialContextFactory.getContext();
        assertNotNull("MockInitialContextFactory.getContext() returned null", ctx1);
        assertThat("Returned object is not a Context",
                ctx1, Matchers.instanceOf(Context.class));

        // Subsequent calls must return the same (singleton) instance
        Context ctx2 = MockInitialContextFactory.getContext();
        assertSame("MockInitialContextFactory.getContext() should return the same instance on repeated calls",
                ctx1, ctx2);
    }
}
