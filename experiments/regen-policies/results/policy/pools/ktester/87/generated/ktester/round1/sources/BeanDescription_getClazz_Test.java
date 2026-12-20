package ch.qos.logback.core.joran.util.beans;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class BeanDescription_getClazz_Test {

    /**
     * Instance under test.
     */
    private BeanDescription beanDescription;

    /**
     * A simple class used as the default target type for the {@link BeanDescription}.
     */
    private static final class SampleBean {
        // No members needed – the class exists solely for type identification.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create empty (unmodifiable) maps for getters, setters and adders.
        Map<String, Method> emptyGetterMap = Collections.emptyMap();
        Map<String, Method> emptySetterMap = Collections.emptyMap();
        Map<String, Method> emptyAdderMap = Collections.emptyMap();
        // Instantiate the BeanDescription with the SampleBean class.
        beanDescription = new BeanDescription(SampleBean.class, emptyGetterMap, emptySetterMap, emptyAdderMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; not strictly required.
        beanDescription = null;
    }

    /**
     * Supplies a stream of classes to be used by the parameterized test.
     */
    private static Stream<Class<?>> classProvider() {
        return Stream.of(// user defined class
        SampleBean.class, // regular JDK class
        String.class, // wrapper for primitive
        Integer.class, // collection type
        java.util.ArrayList.class);
    }

    @Test
    void getClazz_returnsClassSuppliedToConstructor() {
        // Given – the setup has already created a BeanDescription for SampleBean.
        // When
        Class<?> result = beanDescription.getClazz();
        // Then
        assertNotNull(result, "The returned class should not be null");
        assertEquals(SampleBean.class, result, "BeanDescription#getClazz() should return the class supplied to the constructor");
    }

    /**
     * Parameterized test that verifies {@link BeanDescription#getClazz()} works for a
     * variety of concrete classes, including primitives wrappers and user‑defined types.
     *
     * @param clazz the class to be wrapped by {@link BeanDescription}
     */
    @ParameterizedTest
    @MethodSource("classProvider")
    void getClazz_returnsCorrectClassForVariousTypes(Class<?> clazz) {
        // Arrange – create a fresh BeanDescription for the supplied class.
        Map<String, Method> emptyGetterMap = Collections.emptyMap();
        Map<String, Method> emptySetterMap = Collections.emptyMap();
        Map<String, Method> emptyAdderMap = Collections.emptyMap();
        BeanDescription bd = new BeanDescription(clazz, emptyGetterMap, emptySetterMap, emptyAdderMap);
        // Act
        Class<?> result = bd.getClazz();
        // Assert
        assertNotNull(result, "Resulting class must never be null");
        assertEquals(clazz, result, "BeanDescription#getClazz() should return exactly the class given to the constructor");
    }
}
