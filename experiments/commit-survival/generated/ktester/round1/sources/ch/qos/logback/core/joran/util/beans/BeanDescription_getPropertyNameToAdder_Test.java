import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BeanDescription_getPropertyNameToAdder_Test {

    // any class works
    private static final Class<?> DUMMY_CLASS = String.class;

    /**
     * Mocks for the reflective Method objects that would be used as add‑ers.
     */
    @Mock
    private Method mockAdderOne;

    @Mock
    private Method mockAdderTwo;

    /**
     * The BeanDescription instance under test.
     */
//     private BeanDescription beanDescription;

    /**
     * The map that we pass to the constructor – it will be wrapped by an unmodifiable view.
     */
    private Map<String, Method> propertyNameToAdder;

    class SampleBean {

        // The adder method that the BeanDescription must recognise.
        public void addListener(String listener) {
            // No implementation needed for the test.
        }
    }

    /**
     * A simple bean class used by some of the tests.
     */
//     class SampleBean {

        // The adder method that the BeanDescription must recognise.
        public void addListener(String listener) {
            // No implementation needed for the test.
        }
    }

//     class SampleBean {

        // The adder method that the BeanDescription must recognise.
        public void addListener(String listener) {
            // No implementation needed for the test.
        }
    }

    // No implementation needed for the test.
    @BeforeEach
    void setupBeforeEach() {
        // Build a mutable map that will be supplied to the constructor.
        propertyNameToAdder = new HashMap<>();
        propertyNameToAdder.put("first", mockAdderOne);
        propertyNameToAdder.put("second", mockAdderTwo);
        // The other two maps are required by the constructor but are irrelevant for this
        // particular test, so we pass empty immutable maps.
        Map<String, Method> emptyGetterMap = Collections.emptyMap();
        Map<String, Method> emptySetterMap = Collections.emptyMap();
        // BeanDescription has a protected constructor; because this test class lives in the
        // same package we can invoke it directly.
//         beanDescription = new BeanDescription(DUMMY_CLASS, emptyGetterMap, emptySetterMap, propertyNameToAdder);
    }

    /**
     * Verify that {@code getPropertyNameToAdder()} returns a map that contains the
     * entries supplied to the constructor.
     */
    @Test
    void getPropertyNameToAdder_returnsSuppliedMapContents() {
        Map<String, Method> result = beanDescription.getPropertyNameToAdder();
        // The map should contain exactly the two entries we added.
        assertEquals(2, result.size(), "Map size should match the number of supplied add‑ers");
        assertSame(mockAdderOne, result.get("first"), "First entry should map to mockAdderOne");
        assertSame(mockAdderTwo, result.get("second"), "Second entry should map to mockAdderTwo");
    }

    /**
     * The map returned by {@code getPropertyNameToAdder()} must be unmodifiable.
     * Attempting to modify it should throw {@link UnsupportedOperationException}.
     */
    @Test
    void getPropertyNameToAdder_returnsUnmodifiableMap() {
        Map<String, Method> result = beanDescription.getPropertyNameToAdder();
        assertThrows(UnsupportedOperationException.class, () -> result.put("third", mockAdderOne), "Returned map should be unmodifiable");
    }

    /**
     * Changes to the original mutable map after the BeanDescription has been created
     * are reflected in the unmodifiable view (because the view wraps the original map).
     * This test confirms that behaviour, ensuring the wrapper is not a defensive copy.
     */
    @Test
    void modificationsToOriginalMapAreReflectedInReturnedMap() {
        // Add a new entry to the original mutable map.
        Method extraMock = mockAdderOne;
        propertyNameToAdder.put("extra", extraMock);
        Map<String, Method> result = beanDescription.getPropertyNameToAdder();
        // The new entry should now be visible through the BeanDescription's map.
        assertTrue(result.containsKey("extra"), "New entry added to original map should appear in returned map");
        assertSame(extraMock, result.get("extra"));
    }

    /**
     * <strong>Scenario:</strong> a bean defines an {@code addListener(String)} method.
     * The {@link BeanDescription} should expose a map entry with key {@code "listener"}
     * that points to the corresponding {@link Method} object.
     *
     * <p>This test mirrors the JSON test case
     * {@code getPropertyNameToAdder_withAdderMethod}.</p>
     */
//     @Test
//     void getPropertyNameToAdder_withAdderMethod_returnsCorrectMapping() throws NoSuchMethodException {
//         // ---------------------------------------------------------------------
//         // 1️⃣  Define a minimal bean class that contains an adder method.
//         // ---------------------------------------------------------------------
//         class SampleBean {
// 
//             // The adder method that the BeanDescription must recognise.
//             public void addListener(String listener) {
//                 // No implementation needed for the test.
//             }
//         }
//         Method adderMethod = SampleBean.class.getMethod("addListener", String.class);
//         // property name derived by stripping the "add" prefix and decapitalising.
//         // ---------------------------------------------------------------------
//         Map<String, Method> adderMap = new HashMap<>();
//         // "listener" is the derived property name
//         adderMap.put("listener", adderMethod);
//         // ---------------------------------------------------------------------
//         // 4️⃣  Construct a BeanDescription for SampleBean using the protected ctor.
//         // ---------------------------------------------------------------------
//         BeanDescription description = new BeanDescription(SampleBean.class, Collections.emptyMap(), Collections.emptyMap(), adderMap);
//         // ---------------------------------------------------------------------
//         // 5️⃣  Verify that the map returned by getPropertyNameToAdder() contains
//         // exactly the expected entry.
//         // ---------------------------------------------------------------------
//         Map<String, Method> result = description.getPropertyNameToAdder();
//         assertEquals(1, result.size(), "The adder map should contain exactly one entry for the addListener method");
//         assertTrue(result.containsKey("listener"), "The key 'listener' should be present in the returned map");
//         assertSame(adderMethod, result.get("listener"), "The value for key 'listener' must be the Method object representing addListener(String)");
//     }
}