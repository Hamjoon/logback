package ch.qos.logback.core.joran.util.beans;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class BeanDescription_getGetter_Test {

    /**
     * Cached Method objects for the SampleBean getters.
     */
    private static Method nameGetter;

    private static Method valueGetter;

    /**
     * Instance of the class under test.
     */
    private BeanDescription beanDescription;

    /**
     * Sample bean used only for obtaining {@link Method} objects via reflection.
     */
    static class SampleBean {

        public String getName() {
            return "sample";
        }

        public int getValue() {
            return 42;
        }

        // Not a getter (different prefix) – should not be in the map
        public void setName(String name) {
        }
    }

    @BeforeAll
    static void setupBeforeAll() throws NoSuchMethodException {
        // Resolve the getter methods once for the whole test suite.
        nameGetter = SampleBean.class.getMethod("getName");
        valueGetter = SampleBean.class.getMethod("getValue");
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build the map that the BeanDescription will expose.
        Map<String, Method> getterMap = new HashMap<>();
        getterMap.put("name", nameGetter);
        getterMap.put("value", valueGetter);
        // BeanDescription's constructor is protected, so we create an anonymous
        // subclass that simply forwards the arguments.
        beanDescription = new BeanDescription(SampleBean.class, getterMap, Collections.emptyMap(), Collections.emptyMap()) {
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // No mutable state to clean up between tests.
        beanDescription = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release static references.
        nameGetter = null;
        valueGetter = null;
    }

    @Test
    void getGetter_returnsCorrectMethod_forExistingProperty() {
        // given – already set up in @BeforeEach
        // when
        Method resultName = beanDescription.getGetter("name");
        Method resultValue = beanDescription.getGetter("value");
        // then
        assertSame(nameGetter, resultName, "Getter for 'name' should be the cached Method");
        assertSame(valueGetter, resultValue, "Getter for 'value' should be the cached Method");
    }

    @Test
    void getGetter_returnsNull_forNonExistingProperty() {
        // given – property "age" does not exist in the map
        // when
        Method result = beanDescription.getGetter("age");
        // then
        assertNull(result, "Getter for an unknown property should be null");
    }

    /**
     * Simulates a corrupted {@code BeanDescription} where the internal
     * {@code propertyNameToGetter} map is {@code null}. The {@code getGetter}
     * implementation directly dereferences the map, therefore a
     * {@link NullPointerException} is expected.
     */
    @Test
    void getGetter_throwsNullPointerException_whenInternalMapIsNull() throws Exception {
        // Use reflection to set the private final field to null.
        Field mapField = BeanDescription.class.getDeclaredField("propertyNameToGetter");
        mapField.setAccessible(true);
        mapField.set(beanDescription, null);
        // Verify that the method indeed throws NPE.
        assertThrows(NullPointerException.class, () -> beanDescription.getGetter("anyProperty"), "Calling getGetter when internal map is null should throw NullPointerException");
    }
}
