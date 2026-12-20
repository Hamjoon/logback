package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.naming.Context;
import java.util.Hashtable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MockInitialContextFactory_getInitialContext_Test {

    /**
     * Mocked context that will be returned by the factory.
     */
    private MockInitialContext mockContext;

    /**
     * Instance of the factory under test.
     */
    private MockInitialContextFactory factory;

    /**
     * Simple holder for the parameters of the parameterised test.
     */
    private static class TestCase {

        final boolean micInitiallySet;

        final Hashtable<?, ?> environment;

        final boolean expectNullResult;

        final boolean expectSameInstance;

        final String description;

        TestCase(boolean micInitiallySet, Hashtable<?, ?> environment, boolean expectNullResult, boolean expectSameInstance, String description) {
            this.micInitiallySet = micInitiallySet;
            this.environment = environment;
            this.expectNullResult = expectNullResult;
            this.expectSameInstance = expectSameInstance;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for every test method.
        mockContext = mock(MockInitialContext.class);
        // Assign the mock to the package‑private static field.
        MockInitialContextFactory.mic = mockContext;
        // Instantiate the factory (no state is kept in the instance itself).
        factory = new MockInitialContextFactory();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the static field so that subsequent tests start from a clean state.
        MockInitialContextFactory.mic = null;
        mockContext = null;
        factory = null;
    }

    private static Stream<TestCase> getInitialContextCases() {
        return Stream.of(new TestCase(true, new Hashtable<>(), false, true, "mic set, non‑null environment"), new TestCase(true, null, false, true, "mic set, null environment"), new TestCase(false, new Hashtable<>(), true, false, "mic not set, non‑null environment"), new TestCase(false, null, true, false, "mic not set, null environment"));
    }

    @Test
    void getInitialContext_returnsConfiguredMockContext() throws Exception {
        // GIVEN
        Hashtable<String, String> env = new Hashtable<>();
        // WHEN
        Context result = factory.getInitialContext(env);
        // THEN
        assertSame(mockContext, result, "The factory should return the static mock context");
    }

    @Test
    void getInitialContext_withNullEnvironment_returnsConfiguredMockContext() throws Exception {
        // GIVEN
        // (environment is null)
        // WHEN
        Context result = factory.getInitialContext(null);
        // THEN
        assertSame(mockContext, result, "The factory should ignore a null environment and return the static mock context");
    }

    @Test
    void initialize_setsStaticContextIfNotAlreadySet() throws Exception {
        // GIVEN
        // Clear any existing static context.
        MockInitialContextFactory.mic = null;
        // WHEN
        MockInitialContextFactory.initialize();
        // THEN
        assertNotNull(MockInitialContextFactory.getContext(), "initialize() should create a non‑null MockInitialContext");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("getInitialContextCases")
    void getInitialContext_behaviour(TestCase tc) throws Exception {
        if (tc.micInitiallySet) {
            MockInitialContextFactory.initialize();
            assertNotNull(MockInitialContextFactory.mic, "initialize() should have populated MockInitialContextFactory.mic");
        } else {
            MockInitialContextFactory.mic = null;
        }
        Context result = factory.getInitialContext(tc.environment);
        if (tc.expectNullResult) {
            assertNull(result, tc.description);
        } else {
            assertNotNull(result, tc.description);
            if (tc.expectSameInstance) {
                MockInitialContext expected = MockInitialContextFactory.getContext();
                assertSame(expected, result, "Factory should return the exact instance stored in the static field");
            }
        }
    }

    @Test
    void getInitialContext_returnsConfiguredMockContext_directAssignment() throws Exception {
        MockInitialContextFactory.mic = mockContext;
        Context result = factory.getInitialContext(new Hashtable<>());
        assertSame(mockContext, result, "When the static field is manually set, getInitialContext must return that instance");
    }

    @Test
    void getInitialContext_withNullEnvironment_returnsConfiguredMockContext_directAssignment() throws Exception {
        MockInitialContextFactory.mic = mockContext;
        Context result = factory.getInitialContext(null);
        assertSame(mockContext, result, "Null environment must be ignored and the static mock context returned");
    }

    @Test
    void initialize_createsAndStoresMockInitialContext() throws Exception {
        MockInitialContextFactory.mic = null;
        MockInitialContextFactory.initialize();
        MockInitialContext created = MockInitialContextFactory.getContext();
        assertNotNull(created, "initialize() should create a non‑null MockInitialContext");
        assertSame(created, factory.getInitialContext(new Hashtable<>()), "Factory must return the instance created by initialize()");
    }
}
