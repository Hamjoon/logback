package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import javax.naming.Context;
import javax.naming.NamingException;
import java.util.Hashtable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Map;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MockInitialContextFactory_getInitialContext_Test {

    /**
     * The mock context that will be returned by the factory.
     */
    private Context mockContext;

    /**
     * A dummy environment map – the factory should ignore it.
     */
    private Hashtable<String, String> dummyEnv;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for each test to avoid cross‑test contamination.
        mockContext = mock(MockInitialContext.class);
        dummyEnv = new Hashtable<>();
        dummyEnv.put("someKey", "someValue");
        // Ensure the static field is in a known state before each test.
        MockInitialContextFactory.mic = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the static field so that one test cannot affect another.
        MockInitialContextFactory.mic = null;
    }

    /**
     * Provides a variety of environment maps when {@code mic} is {@code null}.
     * The method must always return {@code null} regardless of the map content.
     */
    static Stream<Arguments> environmentsWhenMicIsNull() {
        return Stream.of(// null environment
        arguments((Hashtable<?, ?>) null), // empty Hashtable
        arguments(new Hashtable<>()), // Hashtable with a single entry
        arguments(mapOf("key", "value")), // Hashtable with multiple entries (including typical JNDI properties)
        arguments(mapOf("java.naming.provider.url", "ldap://example.com", "foo", "bar")), // Hashtable containing a null key
        arguments(mapOf(null, "value")), // Hashtable containing a null value
        arguments(mapOf("key", null)), // Hashtable containing both null key and null value
        arguments(mapOf(null, null)), // Hashtable with non‑String key/value types
        arguments(mapOf(1, "one", "str", new Object())), // Hashtable subclass with custom capacity/load factor
        arguments(customCapacityHashtable()), // Anonymous subclass that overrides put()
        arguments(anonymousSubclassHashtable()));
    }

    /**
     * Provides a variety of environment maps when {@code mic} is non‑null.
     * The method must always return the exact {@code mic} instance.
     */
    static Stream<Arguments> environmentsWhenMicIsNonNull() {
        // same set of environments, only the static field differs
        return environmentsWhenMicIsNull();
    }

    /**
     * Returns a Hashtable created with a non‑default initial capacity and load factor.
     */
    private static Hashtable<Object, Object> customCapacityHashtable() {
        Hashtable<Object, Object> ht = new Hashtable<>(32, 0.75f);
        ht.put("customKey", "customValue");
        return ht;
    }

    /**
     * Returns an anonymous subclass of Hashtable that overrides {@code put}.
     */
    private static Hashtable<Object, Object> anonymousSubclassHashtable() {
        return new Hashtable<Object, Object>() {

            @Override
            public Object put(Object key, Object value) {
                // Potential side‑effect could be added here; for the test we just delegate.
                return super.put(key, value);
            }
        };
    }

//     @Test
//     void getInitialContext_returnsConfiguredContext() throws NamingException {
//         // given: the static field is set to a mock context
//         MockInitialContextFactory.mic = mockContext;
//         // when: the factory is asked for an initial context
//         Context result = new MockInitialContextFactory().getInitialContext(dummyEnv);
//         // then: the same mock instance is returned
//         assertSame(mockContext, result, "Factory should return the static MockInitialContext instance");
//     }

    @Test
    void getInitialContext_returnsNullWhenNotInitialized() throws NamingException {
        // given: the static field remains null (default state)
        // when: the factory is asked for an initial context
        Context result = new MockInitialContextFactory().getInitialContext(dummyEnv);
        // then: null is returned
        assertNull(result, "Factory should return null when no MockInitialContext has been set");
    }

//     @Test
//     void getInitialContext_ignoresEnvironmentParameter() throws NamingException {
//         // given: a mock context is set and a non‑empty environment map
//         MockInitialContextFactory.mic = mockContext;
//         dummyEnv.put("anotherKey", "anotherValue");
//         // when: the factory is asked for an initial context with the environment map
//         Context result = new MockInitialContextFactory().getInitialContext(dummyEnv);
//         // then: the environment map does not influence the returned object
//         assertSame(mockContext, result);
//         // Additionally, verify that the mock context was never interacted with,
//         // proving that the method does not use the environment.
//         verifyNoInteractions(mockContext);
//     }

    @ParameterizedTest(name = "[mic=null] getInitialContext returns null for env={0}")
    @MethodSource("environmentsWhenMicIsNull")
    void getInitialContext_returnsNullWhenMicIsNull(Hashtable<?, ?> env) throws NamingException {
        // mic is left null by @BeforeEach
        Context result = new MockInitialContextFactory().getInitialContext(env);
        assertNull(result, "Expected null when static mic field is null");
    }

//     @ParameterizedTest(name = "[mic!=null] getInitialContext returns mic for env={0}")
//     @MethodSource("environmentsWhenMicIsNonNull")
//     void getInitialContext_returnsMicWhenInitialized(Hashtable<?, ?> env) throws NamingException {
//         // given: a custom mock (could represent a real MockInitialContext)
//         MockInitialContextFactory.mic = mockContext;
//         // when: the factory is asked for an initial context
//         Context result = new MockInitialContextFactory().getInitialContext(env);
//         // then: the same instance stored in mic is returned
//         assertSame(mockContext, result, "Factory should return the static MockInitialContext instance irrespective of environment");
//     }

    /**
     * Verifies that after resetting {@code mic} to {@code null} the factory again returns {@code null},
     * even if it had previously been initialized.
     */
//     @Test
//     void getInitialContext_returnsNullAfterMicReset() throws NamingException {
//         // Initialize mic first
//         MockInitialContextFactory.mic = mockContext;
//         assertNotNull(new MockInitialContextFactory().getInitialContext(dummyEnv));
//         // Reset mic to null
//         MockInitialContextFactory.mic = null;
//         // Subsequent calls must return null irrespective of environment
//         assertNull(new MockInitialContextFactory().getInitialContext(null));
//         assertNull(new MockInitialContextFactory().getInitialContext(new Hashtable<>()));
//     }

    /**
     * Repeated calls (with different environment arguments) must always return the same
     * reference stored in {@code mic}.
     */
//     @Test
//     void repeatedCallsReturnSameInstance() throws NamingException {
//         MockInitialContextFactory.mic = mockContext;
//         MockInitialContextFactory factory = new MockInitialContextFactory();
//         Hashtable<String, String> env1 = new Hashtable<>();
//         env1.put("a", "b");
//         Hashtable<String, String> env2 = new Hashtable<>();
//         env2.put("x", "y");
//         Context first = factory.getInitialContext(env1);
//         Context second = factory.getInitialContext(null);
//         Context third = factory.getInitialContext(env2);
//         Context fourth = factory.getInitialContext(new Hashtable<>());
//         assertSame(first, second, "All calls should return the identical instance");
//         assertSame(second, third, "All calls should return the identical instance");
//         assertSame(third, fourth, "All calls should return the identical instance");
//     }

    /**
     * Utility to create a Hashtable populated with the supplied key/value pairs.
     */
    @SafeVarargs
    private static Hashtable<Object, Object> mapOf(Object... keyVals) {
        Hashtable<Object, Object> ht = new Hashtable<>();
        for (int i = 0; i < keyVals.length; i += 2) {
            ht.put(keyVals[i], keyVals[i + 1]);
        }
        return ht;
    }
}