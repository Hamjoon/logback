package ch.qos.logback.core.testUtil;

import org.junit.Before;
import org.junit.Test;

import java.util.Hashtable;
import java.util.Map;

import static org.junit.Assert.*;

public class MockInitialContextFactoryTest {

    /**
     * Ensure that the static {@code mic} field is (re)initialised before each test.
     * The {@link MockInitialContextFactory#initialize()} method creates a fresh
     * {@link MockInitialContext} instance and assigns it to the static field.
     */
    @Before
    public void setUp() {
        // Reset the static field to a known state.
        MockInitialContextFactory.mic = null;
        MockInitialContextFactory.initialize();
        assertNotNull("setUp: mic must be non‑null after initialize()", MockInitialContextFactory.mic);
    }

    @Test
    public void testStaticBlockInitialisesContext() {
        // The static block of MockInitialContextFactory calls initialize().
        // Accessing the class forces static initialisation.
        Class<?> clazz = MockInitialContextFactory.class;
        assertNotNull("Static field mic should be initialised by the static block", MockInitialContextFactory.mic);
        assertTrue("mic must be an instance of MockInitialContext", MockInitialContextFactory.mic instanceof MockInitialContext);
    }

    @Test
    public void testInitializeCreatesNewContext() {
        // Clear the static field, call initialize and verify a new instance is created.
        MockInitialContextFactory.mic = null;
        assertNull("mic should be null before initialise()", MockInitialContextFactory.mic);

        MockInitialContextFactory.initialize();

        assertNotNull("mic must be non‑null after initialise()", MockInitialContextFactory.mic);
        assertTrue("mic must be an instance of MockInitialContext after initialise()", MockInitialContextFactory.mic instanceof MockInitialContext);
    }

    @Test
    public void testGetContextReturnsSameInstance() {
        MockInitialContext contextFromGetter = MockInitialContextFactory.getContext();
        assertNotNull("getContext() must not return null", contextFromGetter);

        MockInitialContext contextFromFactory = (MockInitialContext) new MockInitialContextFactory()
                .getInitialContext(new Hashtable<>());

        assertSame("Both ways of obtaining the context must return the same instance",
                contextFromGetter, contextFromFactory);
    }

    @Test
    public void testGetInitialContextReturnsStaticInstanceEvenWithNullEnv() throws Exception {
        MockInitialContext context = (MockInitialContext) new MockInitialContextFactory()
                .getInitialContext(null);
        assertSame("When environment is null the same static context must be returned",
                MockInitialContextFactory.getContext(), context);
    }

    @Test
    public void testLookupWorksThroughFactoryReturnedContext() throws Exception {
        // Arrange: put a value into the static context's map.
        MockInitialContext staticContext = MockInitialContextFactory.getContext();
        Map<String, Object> map = staticContext.map;
        String key = "myKey";
        String expectedValue = "myValue";
        map.put(key, expectedValue);

        // Act: obtain a context via the factory and perform a lookup.
        MockInitialContext obtainedContext = (MockInitialContext) new MockInitialContextFactory()
                .getInitialContext(new Hashtable<>());

        Object actual = obtainedContext.lookup(key);

        // Assert
        assertEquals("lookup should return the value stored in the map", expectedValue, actual);
    }

    @Test
    public void testMultipleCallsReturnIdenticalContextInstances() {
        MockInitialContextFactory factory = new MockInitialContextFactory();

        MockInitialContext first = (MockInitialContext) factory.getInitialContext(new Hashtable<>());
        MockInitialContext second = (MockInitialContext) factory.getInitialContext(new Hashtable<>());

        assertSame("Subsequent calls must return the exact same MockInitialContext instance", first, second);
    }

    @Test
    public void testContextMapIsSharedAcrossFactoryCalls() throws Exception {
        // Put a value via one context instance.
        MockInitialContext first = (MockInitialContext) new MockInitialContextFactory()
                .getInitialContext(new Hashtable<>());
        first.map.put("sharedKey", "sharedValue");

        // Retrieve via another context instance and verify the same map entry exists.
        MockInitialContext second = (MockInitialContext) new MockInitialContextFactory()
                .getInitialContext(new Hashtable<>());

        assertEquals("The map should be the same shared instance across factory calls",
                "sharedValue", second.map.get("sharedKey"));
    }
}
