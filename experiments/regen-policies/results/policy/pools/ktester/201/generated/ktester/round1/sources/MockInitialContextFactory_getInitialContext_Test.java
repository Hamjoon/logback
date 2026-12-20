package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import javax.naming.Context;
import javax.naming.NamingException;
import java.util.Hashtable;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class MockInitialContextFactory_getInitialContext_Test {

    /**
     * The mock that will be returned by the factory.
     */
    private MockInitialContext mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // By default we install a mock into the static field so that the
        // factory has a non‑null context unless a test explicitly clears it.
        mockContext = mock(MockInitialContext.class);
        MockInitialContextFactory.mic = mockContext;
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the static reference so that tests are isolated.
        MockInitialContextFactory.mic = null;
        mockContext = null;
    }

    /**
     * Supplies the different environment tables together with a flag indicating
     * whether {@link MockInitialContextFactory#initialize()} has been called.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideEnvironments() {
        // Helper to create a Hashtable with arbitrary entries.
        // The generic types are left raw because the method under test accepts Hashtable<?,?>.
        Hashtable<Object, Object> empty = new Hashtable<>();
        Hashtable<Object, Object> withProviderUrl = new Hashtable<>();
        withProviderUrl.put("java.naming.provider.url", "ldap://example.com");
        Hashtable<Object, Object> multipleArbitrary = new Hashtable<>();
        multipleArbitrary.put("key1", "value1");
        multipleArbitrary.put("key2", 123);
        multipleArbitrary.put(456, "value3");
        Hashtable<Object, Object> nullKeyAndValue = new Hashtable<>();
        nullKeyAndValue.put(null, null);
        Hashtable<Object, Object> nonStringKey = new Hashtable<>();
        nonStringKey.put(123, "value");
        Hashtable<Object, Object> nullValue = new Hashtable<>();
        nullValue.put("key", null);
        Hashtable<Object, Object> mixedEntries = new Hashtable<>();
        mixedEntries.put("stringKey", "stringValue");
        mixedEntries.put(789, null);
        mixedEntries.put(null, "nullKey");
        mixedEntries.put("nullValue", null);
        return Stream.of(arguments("mic not initialized, environment = null", null, false), arguments("mic not initialized, environment = empty Hashtable", empty, false), arguments("mic initialized via initialize(), environment = empty Hashtable", empty, true), arguments("mic initialized, environment contains provider URL entry", withProviderUrl, true), arguments("mic initialized, environment with multiple arbitrary entries", multipleArbitrary, true), arguments("mic initialized, environment with null key and null value", nullKeyAndValue, true), arguments("mic initialized, environment with non‑String key", nonStringKey, true), arguments("mic initialized, environment with null value for a valid key", nullValue, true), arguments("mic initialized, environment with mixed entries (String, Integer, nulls)", mixedEntries, true));
    }

    @Test
    void getInitialContext_returnsConfiguredContext() throws NamingException {
        // GIVEN
        Hashtable<String, String> env = new Hashtable<>();
        MockInitialContextFactory factory = new MockInitialContextFactory();
        // WHEN
        Context returned = factory.getInitialContext(env);
        // THEN
        assertSame(mockContext, returned, "The factory should return the static MockInitialContext that was set up.");
    }

    /**
     * Parameterized test that covers all scenarios described in the JSON test cases.
     *
     * <ul>
     *   <li>If {@code initialized} is {@code false}, the static field {@code mic}
     *       is cleared and the method must return {@code null} irrespective of the
     *       supplied environment (including {@code null}).</li>
     *   <li>If {@code initialized} is {@code true}, {@link MockInitialContextFactory#initialize()}
     *       is invoked, which creates a real {@link MockInitialContext} instance.
     *       The method must then return that exact instance, ignoring the content
     *       of the provided {@code Hashtable}.</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideEnvironments")
    void getInitialContext_variousScenarios(String description, Hashtable<?, ?> environment, boolean initialized) throws NamingException {
        // Arrange ------------------------------------------------------------
        if (initialized) {
            // Let the factory create its own real context.
            MockInitialContextFactory.initialize();
        } else {
            // Simulate the default state where the static field is not set.
            MockInitialContextFactory.mic = null;
        }
        MockInitialContextFactory factory = new MockInitialContextFactory();
        // Act ----------------------------------------------------------------
        Context result = factory.getInitialContext(environment);
        // Assert -------------------------------------------------------------
        if (initialized) {
            assertNotNull(result, "When initialized, the result must not be null.");
            assertTrue(result instanceof MockInitialContext, "When initialized, the result should be an instance of MockInitialContext.");
            // The factory should return the exact static instance.
            assertSame(MockInitialContextFactory.getContext(), result, "The returned context must be the same instance stored in the static field.");
        } else {
            assertNull(result, "When not initialized, the method must return null.");
        }
    }
}
