package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ContextAwareBase_getDeclaredOrigin_Test {

    /**
     * Instance created with the default constructor – its declared origin should be itself.
     */
    private ContextAwareBase defaultInstance;

    /**
     * Instance created with an explicit {@link ContextAware} origin.
     */
    private ContextAwareBase customInstance;

    /**
     * Mocked {@link ContextAware} used as an explicit origin.
     */
    @Mock
    private ContextAware mockedOrigin;

    /**
     * Simple POJO used to verify that arbitrary user‑defined objects are returned
     * unchanged by {@code getDeclaredOrigin()}.
     */
    private static final class CustomOrigin {

        private final int id;

        private final String name;

        CustomOrigin(int id, String name) {
            this.id = id;
            this.name = name;
        }

        // Getters (not strictly needed for the test, but useful for debugging)
        int getId() {
            return id;
        }

        String getName() {
            return name;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test interference.
        // declaredOrigin = this
        defaultInstance = new ContextAwareBase();
        // declaredOrigin = mockedOrigin
        customInstance = new ContextAwareBase(mockedOrigin);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – helps the GC in long test suites.
        defaultInstance = null;
        customInstance = null;
    }

    /**
     * Supplies the different origin objects used by the parameterized test.
     */
    private static Stream<Arguments> declaredOriginProvider() {
        CustomOrigin custom = new CustomOrigin(7, "origin");
        return Stream.of(Arguments.of(null, null, "When the ContextAwareBase instance is created with a null declaredOrigin, getDeclaredOrigin() should return null."), Arguments.of("testOrigin", "testOrigin", "When declaredOrigin is set to a String value (\"testOrigin\"), getDeclaredOrigin() should return that exact String instance."), Arguments.of(42, 42, "When declaredOrigin is set to an Integer value (42), getDeclaredOrigin() should return that Integer instance."), Arguments.of(custom, custom, "When declaredOrigin is set to a custom object (instance of CustomOrigin), getDeclaredOrigin() should return the same object reference."));
    }

    /**
     * Utility that force‑sets the {@code declaredOrigin} field of a {@link ContextAwareBase}
     * instance using reflection. The field is package‑private and {@code final}, but
     * reflection can bypass these restrictions for testing purposes.
     *
     * @param instance the instance whose field should be modified
     * @param value    the value to assign to {@code declaredOrigin}
     */
    private static void setDeclaredOriginViaReflection(ContextAwareBase instance, Object value) throws Exception {
        Field field = ContextAwareBase.class.getDeclaredField("declaredOrigin");
        field.setAccessible(true);
        // Remove the 'final' modifier if the runtime requires it.
        // In most JVMs setting a final field via reflection works after setAccessible(true).
        field.set(instance, value);
    }

    @Test
    void getDeclaredOrigin_returnsSelfWhenUsingNoArgConstructor() {
        // When the no‑arg constructor is used, the declared origin should be the instance itself.
        Object origin = defaultInstance.getDeclaredOrigin();
        assertSame(defaultInstance, origin, "The declared origin of a ContextAwareBase created with the no‑arg constructor should be the instance itself.");
    }

    @Test
    void getDeclaredOrigin_returnsProvidedOriginWhenUsingContextAwareConstructor() {
        // When a ContextAware is supplied, getDeclaredOrigin must return that exact object.
        Object origin = customInstance.getDeclaredOrigin();
        assertSame(mockedOrigin, origin, "The declared origin should be the ContextAware instance supplied to the constructor.");
    }

    /**
     * Parameterized test that verifies {@code getDeclaredOrigin()} returns the exact
     * object that we inject into the {@code declaredOrigin} field via reflection.
     *
     * <p>The test covers {@code null}, a {@link String}, an {@link Integer},
     * and a user‑defined {@link CustomOrigin} instance.</p>
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("declaredOriginProvider")
    void getDeclaredOrigin_returnsInjectedValue(Object injectedOrigin, Object expected, String description) throws Exception {
        // Create a fresh instance using the no‑arg constructor (declaredOrigin = this by default)
        ContextAwareBase instance = new ContextAwareBase();
        // Replace the internal 'declaredOrigin' field with the test value.
        setDeclaredOriginViaReflection(instance, injectedOrigin);
        // Retrieve the origin via the method under test.
        Object actual = instance.getDeclaredOrigin();
        // Assertion differs for null vs non‑null values.
        if (expected == null) {
            assertNull(actual, description);
        } else {
            assertSame(expected, actual, description);
        }
    }
}
