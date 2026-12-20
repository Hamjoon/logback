package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.MockInitialContextFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link MockInitialContextFactory#getContext()}.
 */
public class MockInitialContextFactory_getContext_3_STest {

    @Test
    public void testGetContext() {
        // Obtain the mock initial context
        Object ctx = MockInitialContextFactory.getContext();

        // Verify that the returned object is not null
        assertNotNull("The context returned by getContext() should not be null", ctx);

        // Verify that the returned object is of the expected type
        assertThat("The context should be an instance of MockInitialContextFactory.MockInitialContext",
                ctx, Matchers.instanceOf(MockInitialContextFactory.MockInitialContext.class));

        // Verify that repeated calls return distinct instances (the factory creates a new mock each time)
        Object ctx2 = MockInitialContextFactory.getContext();
        assertNotSame("Two successive calls to getContext() should return different instances",
                ctx, ctx2);
    }
}
