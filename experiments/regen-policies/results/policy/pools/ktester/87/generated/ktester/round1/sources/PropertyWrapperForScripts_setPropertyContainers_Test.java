package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.util.Collections;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class PropertyWrapperForScripts_setPropertyContainers_Test {

    /**
     * Instance of the class under test
     */
    private PropertyWrapperForScripts wrapper;

    /**
     * Mocked dependencies
     */
    @Mock
    private PropertyContainer mockLocal;

    @Mock
    private PropertyContainer mockContext;

    /**
     * A minimal concrete implementation of {@link PropertyContainer} used only for
     * test data when a real mock is not required. It delegates all calls to
     * {@link OptionHelper#nullSafeContains(String, String)} to keep the class
     * simple and avoid additional mocking boilerplate.
     */
    private static class DummyPropertyContainer implements PropertyContainer {

        @Override
        public String getProperty(String key) {
            return null;
        }

//         @Override
//         public boolean containsProperty(String key) {
//             return false;
//         }

//         @Override
//         public void addProperty(String key, String value) {
//             // no‑op
//         }

//         @Override
//         public void addProperty(String key, String value, boolean overwrite) {
//             // no‑op
//         }

        @Override
        public void addSubstitutionProperty(String key, String value) {
            // no‑op
        }

//         @Override
//         public void clear() {
//             // no‑op
//         }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            // Return an immutable empty map – sufficient for test purposes.
            return Collections.emptyMap();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        wrapper = new PropertyWrapperForScripts();
        // Mockito will initialise the @Mock fields automatically because of
        // the MockitoExtension.
    }

    /**
     * Supplies the four permutations of null / non‑null arguments.
     */
    private static Stream<Arguments> provideContainerCombinations() {
        // The mocks are created by Mockito in the test instance, but for the
        // static method source we need placeholders. The actual values are injected
        // by the test method parameters at runtime.
        return Stream.of(Arguments.of(null, null), Arguments.of(null, new DummyPropertyContainer()), Arguments.of(new DummyPropertyContainer(), null), Arguments.of(new DummyPropertyContainer(), new DummyPropertyContainer()));
    }

    @Test
    void setPropertyContainers_assignsLocalAndContextCorrectly() {
        // GIVEN – the wrapper instance is freshly created (handled in @BeforeEach)
        // WHEN – the method under test is invoked with the two mock containers
        wrapper.setPropertyContainers(mockLocal, mockContext);
        // THEN – the internal fields should reference the supplied containers
        assertSame(mockLocal, wrapper.local, "The 'local' field should reference the PropertyContainer passed as the first argument.");
        assertSame(mockContext, wrapper.context, "The 'context' field should reference the PropertyContainer passed as the second argument.");
    }

    @Test
    void setPropertyContainers_allowsNullValues() {
        // GIVEN – a wrapper instance (already created)
        // WHEN – null values are supplied
        wrapper.setPropertyContainers(null, null);
        // THEN – the fields should be set to null without throwing an exception
        assertNull(wrapper.local, "The 'local' field should be null when null is passed.");
        assertNull(wrapper.context, "The 'context' field should be null when null is passed.");
    }

    /**
     * Parameterized test that covers all four possible combinations of null / non‑null
     * arguments. This ensures the method behaves consistently regardless of which
     * argument is null.
     *
     * @param local   the {@link PropertyContainer} to pass as the first argument
     * @param context the {@link PropertyContainer} to pass as the second argument
     */
    @ParameterizedTest(name = "setPropertyContainers(local={0}, context={1})")
    @MethodSource("provideContainerCombinations")
    void setPropertyContainers_handlesAllArgumentCombinations(PropertyContainer local, PropertyContainer context) {
        // WHEN
        wrapper.setPropertyContainers(local, context);
        // THEN – the internal state must exactly match the supplied arguments
        assertSame(local, wrapper.local, () -> "Expected 'local' field to be " + (local == null ? "null" : "the provided mock"));
        assertSame(context, wrapper.context, () -> "Expected 'context' field to be " + (context == null ? "null" : "the provided mock"));
    }
}