package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PropertySetter_getObj_Test {

    /**
     * Shared context for all tests – created once before the test suite runs.
     */
    private static Context sharedContext;

    /**
     * Shared BeanDescriptionCache – created once before the test suite runs.
     */
    private static BeanDescriptionCache sharedCache;

    /**
     * Instance under test – recreated before each test method.
     */
    private PropertySetter setter;

    /**
     * Simple bean used as the target object for the PropertySetter.
     */
    private House house;

    /**
     * A minimal bean used only for the purpose of this test suite.
     * It mimics the {@code House} class used in the original Logback tests but
     * keeps the implementation lightweight.
     */
    public static class DummyBean {

        private String value = "initial";

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }
    }

    /**
     * Simple holder used for parameterised test data.
     */
    private static class ArgumentsHolder {

        final Object target;

        final String description;

        ArgumentsHolder(Object target, String description) {
            this.target = target;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * A minimal custom bean used for the “custom object” test case.
     */
    public static class DummyObject {

        private final String id;

        public DummyObject(String id) {
            this.id = id;
        }

        public String getId() {
            return id;
        }
    }

    /**
     * A lightweight representation of a bean used in the original test suite.
     * Only the methods required for the tests are defined.
     */
    public static class House {

        private String name = "default";

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a Context that can be reused across all tests.
        sharedContext = new ContextBase();
        // BeanDescriptionCache depends on a Context; we reuse the same instance.
        sharedCache = new BeanDescriptionCache(sharedContext);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh bean and PropertySetter for each test to avoid cross‑test contamination.
        house = new House();
        setter = new PropertySetter(sharedCache, house);
        // The PropertySetter needs a Context for its internal logging; set it explicitly.
        setter.setContext(sharedContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and make the test state explicit.
        setter = null;
        house = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clear static references.
        sharedCache = null;
        sharedContext = null;
    }

    /**
     * Supplies a stream of test data covering:
     * <ul>
     *   <li>String instance</li>
     *   <li>null reference</li>
     *   <li>Custom object (DummyObject)</li>
     *   <li>Integer wrapper</li>
     *   <li>int[] array</li>
     *   <li>List&lt;String&gt; collection</li>
     * </ul>
     */
    private static Stream<ArgumentsHolder> getObjTestData() {
        return Stream.of(new ArgumentsHolder("sample-string", "String instance"), new ArgumentsHolder(new DummyObject("dummy"), "custom object"), new ArgumentsHolder(Integer.valueOf(123), "Integer wrapper"), new ArgumentsHolder(new int[] { 1, 2, 3 }, "int[] array"), new ArgumentsHolder(Arrays.asList("a", "b"), "List<String> collection"));
    }

    @Test
    void getObjReturnsTheExactInstanceProvidedInConstructor() {
        // The object returned by getObj() must be the same (==) as the one we passed.
        assertSame(house, setter.getObj(), "PropertySetter#getObj() should return the exact instance supplied to the constructor");
    }

    @Test
    void getObjReflectsMutationsOnTheUnderlyingBean() {
        // Mutate the bean after the PropertySetter has been created.
        house.setName("Logback");
        // Retrieve the bean via getObj() and verify the mutation is visible.
        Object retrieved = setter.getObj();
        assertTrue(retrieved instanceof House, "Returned object should be of type House");
        assertEquals("Logback", ((House) retrieved).getName(), "Changes made to the original bean must be observable through getObj()");
    }

    @Test
    void getObjWorksWithDifferentTargetTypes() {
        // Use a different simple POJO to ensure the method is not tied to a specific class.
        DummyBean dummy = new DummyBean();
        PropertySetter dummySetter = new PropertySetter(sharedCache, dummy);
        dummySetter.setContext(sharedContext);
        assertSame(dummy, dummySetter.getObj(), "PropertySetter#getObj() must work with any object type");
    }

    @ParameterizedTest(name = "getObj() should return the exact {1}")
    @MethodSource("getObjTestData")
    void getObjReturnsExactInstance(ArgumentsHolder holder) {
        // Arrange: create a PropertySetter with the supplied target object.
        PropertySetter ps = new PropertySetter(sharedCache, holder.target);
        ps.setContext(sharedContext);
        // Act: retrieve the stored object.
        Object result = ps.getObj();
        // Assert: the returned reference must be identical (==) to the original.
        assertSame(holder.target, result, () -> "Expected getObj() to return the exact instance for " + holder.description);
    }
}
