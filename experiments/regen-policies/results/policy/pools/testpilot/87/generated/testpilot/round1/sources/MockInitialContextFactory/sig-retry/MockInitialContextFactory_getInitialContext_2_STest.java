package ch.qos.logback.core.testUtil;

import java.util.Hashtable;
import javax.naming.Context;
import javax.naming.NamingException;

import org.junit.Test;
import static org.junit.Assert.*;

public class MockInitialContextFactory_getInitialContext_2_STest {

    @Test
    public void testGetInitialContext() throws NamingException {
        // Prepare a simple environment table
        Hashtable<String, String> env = new Hashtable<>();
        env.put("testKey", "testValue");

        // Create an instance of the factory (the method is non‑static)
        MockInitialContextFactory factory = new MockInitialContextFactory();

        // Invoke the method under test
        Context ctx = factory.getInitialContext(env);

        // Basic sanity checks
        assertNotNull("The returned Context should not be null", ctx);
        assertTrue("The returned object should be an instance of MockInitialContext",
                ctx instanceof MockInitialContext);

        // Verify that the environment supplied to the factory is preserved
        MockInitialContext mockCtx = (MockInitialContext) ctx;
        Hashtable<?, ?> returnedEnv = mockCtx.getEnvironment();
        assertNotNull("The MockInitialContext should expose a non‑null environment", returnedEnv);
        assertEquals("The environment should contain the original entry",
                "testValue", returnedEnv.get("testKey"));
    }
}
