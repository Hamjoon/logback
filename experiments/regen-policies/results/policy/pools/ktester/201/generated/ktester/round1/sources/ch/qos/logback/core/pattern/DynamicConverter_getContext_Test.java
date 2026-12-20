package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;

import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link DynamicConverter#getContext()} and {@link DynamicConverter#setContext(Context)}.
 */
class DynamicConverter_getContext_Test {

    private DynamicConverter<Object> converter;
    private Context mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // Create a concrete instance of the abstract DynamicConverter for testing.
        converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // conversion logic is irrelevant for these tests
            }
        };
        // Mock a Context and inject it.
        mockContext = mock(Context.class);
        converter.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        converter = null;
        mockContext = null;
    }

    /**
     * Provides different scenarios for {@link DynamicConverter#getContext()}.
     */
    static Stream<Arguments> getContextScenarios() {
        Context mockContext1 = mock(Context.class);
        Context mockContext2 = mock(Context.class);
        return Stream.of(
                // 1. No context set at all → null
                arguments((Consumer<DynamicConverter<Object>>) c -> {
                    // nothing
                }, null, "No Context set – should return null"),

                // 2. Single setContext → same instance
                arguments((Consumer<DynamicConverter<Object>>) c -> c.setContext(mockContext1),
                        mockContext1,
                        "After setContext(mockContext1) – should return mockContext1"),

                // 3. Set twice, second overrides first
                arguments((Consumer<DynamicConverter<Object>>) c -> {
                    c.setContext(mockContext1);
                    c.setContext(mockContext2);
                }, mockContext2,
                        "After setContext(mockContext1) then setContext(mockContext2) – should return mockContext2"),

                // 4. Explicitly reset by passing null
                arguments((Consumer<DynamicConverter<Object>>) c -> {
                    c.setContext(mockContext1);
                    c.setContext(null);
                }, null,
                        "After setContext(mockContext1) then setContext(null) – should return null"),

                // 5. Identity check – the returned reference must be the exact same object
                arguments((Consumer<DynamicConverter<Object>>) c -> c.setContext(mockContext1),
                        mockContext1,
                        "Identity check – getContext() must return the exact same instance supplied")
        );
    }

    @Test
    void getContext_returnsContextSetViaSetContext() {
        Context returned = converter.getContext();
        assertSame(mockContext, returned,
                "DynamicConverter#getContext() should return the Context that was set via setContext()");
    }

    @Test
    void getContext_returnsNullWhenContextNotSet() {
        DynamicConverter<Object> freshConverter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null;
            }
        };
        Context result = freshConverter.getContext();
        assertNull(result,
                "DynamicConverter#getContext() should return null when no Context has been set");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("getContextScenarios")
    void getContext_parameterised(Consumer<DynamicConverter<Object>> setup,
                                 Context expected,
                                 String description) {
        DynamicConverter<Object> dc = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null;
            }
        };
        setup.accept(dc);
        Context actual = dc.getContext();
        if (expected == null) {
            assertNull(actual, () -> "Scenario failed: " + description + " – expected null");
        } else {
            assertSame(expected, actual,
                    () -> "Scenario failed: " + description + " – expected the same instance");
        }
    }
}