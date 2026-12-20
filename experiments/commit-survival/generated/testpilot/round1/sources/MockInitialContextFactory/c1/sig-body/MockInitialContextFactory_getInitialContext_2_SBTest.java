package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.MockInitialContextFactory;
import org.junit.Test;

import javax.naming.Context;
import javax.naming.NamingException;
import java.util.Hashtable;

import static org.junit.Assert.*;

public class MockInitialContextFactory_getInitialContext_2_SBTest {

    @Test
    public void testGetInitialContext() throws NamingException {
        // Prepare a simple environment table (can be empty – the factory should ignore it)
        Hashtable<String, String> env = new Hashtable<>();

        // Create the factory under test
        MockInitialContextFactory factory = new MockInitialContextFactory();

        // First call – should return a non‑null Context
        Context ctx1 = factory.getInitialContext(env);
        assertNotNull("The first Context returned should not be null", ctx1);

        // Second call with a different (empty) environment – the factory is expected to
        // return the same mock Context instance (as indicated by the source comment).
        Context ctx2 = factory.getInitialContext(new Hashtable<>());
        assertNotNull("The second Context returned should not be null", ctx2);

        // Verify that both calls return the identical Context instance
        assertSame("Both calls should return the same Context instance", ctx1, ctx2);
    }
}
