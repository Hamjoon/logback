package ch.qos.logback.core.testUtil;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import javax.naming.Context;
import javax.naming.NamingException;
import java.lang.reflect.Field;
import java.util.Hashtable;

import static org.junit.Assert.*;

public class MockInitialContextFactoryTest {

    private MockInitialContext originalMic;

    /** Helper to set the private static field `mic` via reflection. */
    private void setStaticMic(MockInitialContext value) throws Exception {
        Field f = MockInitialContextFactory.class.getDeclaredField("mic");
        f.setAccessible(true);
        f.set(null, value);
    }

    @Before
    public void captureOriginalMic() throws Exception {
        Field f = MockInitialContextFactory.class.getDeclaredField("mic");
        f.setAccessible(true);
        originalMic = (MockInitialContext) f.get(null);
    }

    @After
    public void restoreOriginalMic() throws Exception {
        setStaticMic(originalMic);
    }

    // -----------------------------------------------------------------
    // Basic functional tests
    // -----------------------------------------------------------------

    @Test
    public void testStaticInitializerCreatesContext() {
        MockInitialContext ctx = MockInitialContextFactory.getContext();
        assertNotNull("Static initializer should have created a MockInitialContext", ctx);
    }

    @Test
    public void testInitializeCreatesNewContext() throws Exception {
        MockInitialContext before = MockInitialContextFactory.getContext();
        assertNotNull("Before initialise, mic must be non‑null", before);

        MockInitialContextFactory.initialize();

        MockInitialContext after = MockInitialContextFactory.getContext();
        assertNotNull("After initialise, mic must still be non‑null", after);
        assertNotSame("A new MockInitialContext should have been created", before, after);
    }

    @Test
    public void testGetInitialContextReturnsSameInstance() throws NamingException {
        Hashtable<String, String> env = new Hashtable<>();
        Context ctxFromFactory = MockInitialContextFactory.getInitialContext(env);
        MockInitialContext ctxFromGetter = MockInitialContextFactory.getContext();

        assertSame("getInitialContext should return the same instance as getContext()", ctxFromGetter, ctxFromFactory);
    }

    @Test
    public void testGetInitialContextAcceptsNullEnvironment() throws NamingException {
        Context ctx = MockInitialContextFactory.getInitialContext(null);
        assertSame("When environment is null, still returns the stored context",
                MockInitialContextFactory.getContext(), ctx);
    }

    // -----------------------------------------------------------------
    // Edge‑case & error‑scenario tests
    // -----------------------------------------------------------------

    @Test
    public void testGetContextWhenMicIsNull() throws Exception {
        setStaticMic(null);
        assertNull("getContext should return null when internal mic is null",
                MockInitialContextFactory.getContext());
    }

    @Test
    public void testGetInitialContextWhenMicIsNull() throws Exception {
        setStaticMic(null);
        Context ctx = MockInitialContextFactory.getInitialContext(new Hashtable<>());
        assertNull("getInitialContext should return null when internal mic is null", ctx);
    }

    @Test
    public void testGetInitialContextWhenMicIsNullAndEnvironmentIsNull() throws Exception {
        setStaticMic(null);
        Context ctx = MockInitialContextFactory.getInitialContext(null);
        assertNull("Even with null environment, getInitialContext should return null when mic is null", ctx);
    }
}
