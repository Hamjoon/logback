package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.function.Consumer;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_getContext_Test {

    /**
     * Concrete instance of the abstract class under test.
     */
    private DynamicConverter<Object> converter;

    /**
     * Mocked Context that will be injected into the converter.
     */
    private Context mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // Create an anonymous concrete subclass of DynamicConverter for testing.
        converter = new DynamicConverter<Object>() {

            @Override
            public String convert(Object event) {
                // The conversion result is irrelevant for the getContext tests.
                return null;
            }
        };
        // Prepare a mock Context.
        mockContext = mock(Context.class);
        // Inject the mock Context into the converter.
        converter.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly necessary but keeps the pattern consistent.
        converter = null;
        mockContext = null;
    }

    /**
     * Supplies a stream of arguments for the {@code getContext_parameterised} test.
     *
     * Each argument consists of:
     * <ul>
     *   <li>A {@link Consumer} that prepares the {@link DynamicConverter} (e.g. calls setContext).</li>
     *   <li>The expected {@link Context} result (or {@code null}).</li>
     *   <li>A readable description used as the test display name.</li>
     * </ul>
     */
    static Stream<org.junit.jupiter.params.provider.Arguments> getContextScenarios() {
        // Mock contexts for the different scenarios
        Context mockContext1 = mock(Context.class);
        Context mockContext2 = mock(Context.class);
        return Stream.of(// 1. No context set at all → null
        arguments((Consumer<DynamicConverter<Object>>) c -> {
        }, null, "No Context set – should return null"), // 2. Single setContext → same instance
        arguments((Consumer<DynamicConverter<Object>>) c -> c.setContext(mockContext1), mockContext1, "After setContext(mockContext1) – should return mockContext1"), // 3. Set twice, second overrides first
        arguments((Consumer<DynamicConverter<Object>>) c -> {
            c.setContext(mockContext1);
            c.setContext(mockContext2);
        }, mockContext2, "After setContext(mockContext1) then setContext(mockContext2) – should return mockContext2"), // 4. Explicitly reset by passing null
        arguments((Consumer<DynamicConverter<Object>>) c -> {
            c.setContext(mockContext1);
            c.setContext(null);
        }, null, "After setContext(mockContext1) then setContext(null) – should return null"), // 5. Identity check – the returned reference must be the exact same object
        arguments((Consumer<DynamicConverter<Object>>) c -> c.setContext(mockContext1), mockContext1, "Identity check – getContext() must return the exact same instance supplied"));
    }

    @Test
    void getContext_returnsContextSetViaSetContext() {
        // GIVEN the converter has a Context set in @BeforeEach
        // WHEN getContext() is invoked
        Context returned = converter.getContext();
        // THEN the returned Context should be exactly the mock we injected.
        assertSame(mockContext, returned, "DynamicConverter#getContext() should return the Context that was set via setContext()");
    }

    @Test
    void getContext_returnsNullWhenContextNotSet() {
        // GIVEN a fresh converter without a Context
        DynamicConverter<Object> freshConverter = new DynamicConverter<Object>() {

            @Override
            public String convert(Object event) {
                return null;
            }
        };
        // WHEN getContext() is called without prior setContext()
        Context result = freshConverter.getContext();
        // THEN the result should be null (the default state of ContextAwareBase)
        assertNull(result, "DynamicConverter#getContext() should return null when no Context has been set");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("getContextScenarios")
    void getContext_parameterised(Consumer<DynamicConverter<Object>> setup, Context expected, String description) {
        // GIVEN a fresh concrete DynamicConverter
        DynamicConverter<Object> dc = new DynamicConverter<Object>() {

            @Override
            public String convert(Object event) {
                return null;
            }
        };
        // Apply the scenario‑specific preparation (e.g., setContext calls)
        setup.accept(dc);
        // WHEN getContext() is invoked
        Context actual = dc.getContext();
        // THEN verify the result matches the expected outcome
        if (expected == null) {
            assertNull(actual, () -> "Scenario failed: " + description + " – expected null");
        } else {
            assertSame(expected, actual, () -> "Scenario failed: " + description + " – expected the same instance");
        }
    }
}
