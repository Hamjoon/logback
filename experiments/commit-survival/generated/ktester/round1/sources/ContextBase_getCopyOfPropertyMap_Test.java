package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class ContextBase_getCopyOfPropertyMap_Test {

    private ContextBase context;

    /**
     * A Map that throws {@link ConcurrentModificationException} when its {@code entrySet()}
     * iterator is obtained. Used to simulate a concurrent modification during the copy
     * constructor of {@link HashMap}.
     */
    private static class CmeMap<K, V> extends HashMap<K, V> {

        CmeMap(Map<? extends K, ? extends V> m) {
            super(m);
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    throw new ConcurrentModificationException("Simulated CME");
                }

                @Override
                public int size() {
                    return CmeMap.super.size();
                }
            };
        }
    }

    /**
     * A Map that throws {@link IllegalStateException} when its {@code entrySet()}
     * iterator is obtained. Used to verify that such runtime exceptions propagate
     * from the copy constructor.
     */
    private static class IllegalStateMap<K, V> extends HashMap<K, V> {

        IllegalStateMap(Map<? extends K, ? extends V> m) {
            super(m);
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    throw new IllegalStateException("Simulated IllegalStateException");
                }

                @Override
                public int size() {
                    return IllegalStateMap.super.size();
                }
            };
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that initialises its internal maps.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // ContextBase does not hold external resources that need explicit cleanup.
        context = null;
    }

    @Test
    void returnsEmptyMapWhenNoPropertiesAdded() {
        Map<String, String> copy = context.getCopyOfPropertyMap();
        assertNotNull(copy, "Returned map should never be null");
        assertTrue(copy.isEmpty(), "Map should be empty when no properties have been put");
    }

    @Test
    void returnsCopyThatIsIndependentFromInternalMap() {
        // Arrange – add a property to the context
        context.putProperty("key1", "value1");
        context.putProperty("key2", "value2");
        // Act – obtain a copy
        Map<String, String> copy = context.getCopyOfPropertyMap();
        // Assert – copy contains the same entries
        assertEquals(2, copy.size());
        assertEquals("value1", copy.get("key1"));
        assertEquals("value2", copy.get("key2"));
        // Mutate the returned copy
        copy.put("key3", "value3");
        copy.remove("key1");
        // The internal propertyMap of ContextBase must remain unchanged
        assertEquals("value1", context.getProperty("key1"));
        assertNull(context.getProperty("key3"));
        assertEquals("value2", context.getProperty("key2"));
    }

    @Test
    void eachInvocationReturnsANewMapInstance() {
        context.putProperty("a", "1");
        Map<String, String> firstCopy = context.getCopyOfPropertyMap();
        Map<String, String> secondCopy = context.getCopyOfPropertyMap();
        // The two copies must be equal in content
        assertEquals(firstCopy, secondCopy);
        // But they must be distinct objects (different references)
        assertNotSame(firstCopy, secondCopy, "Each call should return a new HashMap instance");
    }

    @Test
    void returnsMapWithSingleEntry() {
        context.putProperty("key1", "value1");
        Map<String, String> copy = context.getCopyOfPropertyMap();
        assertEquals(1, copy.size());
        assertEquals("value1", copy.get("key1"));
    }

    @Test
    void returnsMapWithMultipleEntries() {
        context.putProperty("a", "1");
        context.putProperty("b", "2");
        context.putProperty("c", "3");
        Map<String, String> copy = context.getCopyOfPropertyMap();
        assertEquals(3, copy.size());
        assertEquals("1", copy.get("a"));
        assertEquals("2", copy.get("b"));
        assertEquals("3", copy.get("c"));
    }

    @Test
    void preservesNullValueInReturnedMap() {
        // putProperty allows a null value
        context.putProperty("nullKey", null);
        Map<String, String> copy = context.getCopyOfPropertyMap();
        assertEquals(1, copy.size());
        assertTrue(copy.containsKey("nullKey"));
        assertNull(copy.get("nullKey"));
    }

    @Test
    void throwsNullPointerExceptionWhenInternalMapIsNull() throws Exception {
        // Set the private field `propertyMap` to null via reflection
        Field mapField = ContextBase.class.getDeclaredField("propertyMap");
        mapField.setAccessible(true);
        mapField.set(context, null);
        // The copy constructor of HashMap will receive a null argument -> NPE
        assertThrows(NullPointerException.class, () -> context.getCopyOfPropertyMap(), "Expected NullPointerException when internal propertyMap is null");
    }

    @Test
    void throwsConcurrentModificationExceptionDuringCopy() throws Exception {
        // Replace the internal map with a custom implementation that throws CME on iteration
        Field mapField = ContextBase.class.getDeclaredField("propertyMap");
        mapField.setAccessible(true);
        mapField.set(context, new CmeMap<>(Map.of("k", "v")));
        assertThrows(ConcurrentModificationException.class, () -> context.getCopyOfPropertyMap(), "Expected ConcurrentModificationException from custom map during copy");
    }

    @Test
    void throwsIllegalStateExceptionDuringCopy() throws Exception {
        // Replace the internal map with a custom implementation that throws IllegalStateException on iterator()
        Field mapField = ContextBase.class.getDeclaredField("propertyMap");
        mapField.setAccessible(true);
        mapField.set(context, new IllegalStateMap<>(Map.of("x", "y")));
        assertThrows(IllegalStateException.class, () -> context.getCopyOfPropertyMap(), "Expected IllegalStateException from custom map during copy");
    }
}