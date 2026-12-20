package ch.qos.logback.core.joran.util.beans;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class BeanDescription_getPropertyNameToGetter_Test {

    // -------------------------------------------------------------------------
    private BeanDescription beanDescription;

    // the map that will be passed to the constructor
    private Map<String, Method> mutableGetterMap;

    @Mock
    private Method // mock for property "a"
    mockGetterA;

    @Mock
    private Method // mock for property "b"
    mockGetterB;

    @BeforeEach
    void setupBeforeEach() {
        // Prepare a mutable map that mimics the internal representation
        mutableGetterMap = new HashMap<>();
        mutableGetterMap.put("a", mockGetterA);
        mutableGetterMap.put("b", mockGetterB);
        // The other maps are not relevant for the current focal method,
        // but they must be supplied to the protected constructor.
        Map<String, Method> emptySetterMap = Collections.emptyMap();
        Map<String, Method> emptyAdderMap = Collections.emptyMap();
        // BeanDescription has a protected constructor, so we create an anonymous
        // subclass to be able to instantiate it inside the test.
        beanDescription = new BeanDescription(String.class, mutableGetterMap, emptySetterMap, emptyAdderMap) {
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly required)
        beanDescription = null;
        mutableGetterMap = null;
    }

    @Test
    void getPropertyNameToGetter_returnsUnmodifiableMapWithSameEntries() {
        // GIVEN – beanDescription is already created in @BeforeEach
        // WHEN
        Map<String, Method> result = beanDescription.getPropertyNameToGetter();
        // THEN
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(2, result.size(), "Map should contain exactly the entries supplied to the constructor");
        assertSame(mockGetterA, result.get("a"), "Getter for 'a' should be the mock passed in the constructor");
        assertSame(mockGetterB, result.get("b"), "Getter for 'b' should be the mock passed in the constructor");
        // The map returned by BeanDescription must be unmodifiable.
        assertThrows(UnsupportedOperationException.class, () -> result.put("c", mockGetterA), "Returned map should be unmodifiable");
    }

    @Test
    void getPropertyNameToGetter_reflectsChangesToOriginalMap_beforeConstruction() {
        // GIVEN – a fresh mutable map with a single entry
        Map<String, Method> freshMap = new HashMap<>();
        freshMap.put("x", mockGetterA);
        BeanDescription bd = new BeanDescription(Integer.class, freshMap, Collections.emptyMap(), Collections.emptyMap()) {
        };
        // WHEN – we add another entry to the original map *after* the BeanDescription is created
        freshMap.put("y", mockGetterB);
        // THEN – the view returned by the BeanDescription reflects the updated state
        Map<String, Method> view = bd.getPropertyNameToGetter();
        assertEquals(2, view.size(), "View should reflect the current state of the original map");
        assertSame(mockGetterA, view.get("x"), "Getter for 'x' should be the original mock");
        assertSame(mockGetterB, view.get("y"), "Getter for 'y' should be the newly added mock");
    }
}
