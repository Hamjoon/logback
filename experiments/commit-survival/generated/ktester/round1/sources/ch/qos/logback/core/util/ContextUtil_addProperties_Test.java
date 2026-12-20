package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.Properties;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.stream.IntStream;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class ContextUtil_addProperties_Test {

    // Mocked Context that will receive property insertions
    @Mock
    private Context mockContext;

    // Instance under test
    private ContextUtil contextUtil;

    /**
     * Helper class that behaves like {@link Properties} but permits {@code null}
     * keys and values.  It stores entries in an internal {@link HashMap} and
     * delegates {@code entrySet()} to that map, allowing the test to supply
     * {@code null} keys/values without triggering the {@code Hashtable}
     * restrictions.
     */
    private static class NullAllowedProperties extends Properties {

        private final Map<Object, Object> delegate = new HashMap<>();

        @Override
        public synchronized Object put(Object key, Object value) {
            return delegate.put(key, value);
        }

        @Override
        public Set<Map.Entry<Object, Object>> entrySet() {
            return delegate.entrySet();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // ContextUtil has a constructor that accepts a Context
        contextUtil = new ContextUtil(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction leakage between tests
        reset(mockContext);
    }

    @Test
    @DisplayName("addProperties(null) should be a no‑op and not interact with Context")
    void testAddPropertiesWithNull() {
        // Act
        contextUtil.addProperties(null);
        // Assert – verify that no interaction with the mocked Context occurred
        verifyNoInteractions(mockContext);
    }

    @Test
    @DisplayName("addProperties(Properties) should forward each entry to Context.putProperty")
    void testAddPropertiesWithValidProperties() {
        // Arrange
        Properties props = new Properties();
        props.setProperty("key1", "value1");
        props.setProperty("key2", "value2");
        props.setProperty("key3", "value3");
        // Act
        contextUtil.addProperties(props);
        // Assert – each key/value pair must be passed exactly once to Context.putProperty
        verify(mockContext, times(1)).putProperty("key1", "value1");
        verify(mockContext, times(1)).putProperty("key2", "value2");
        verify(mockContext, times(1)).putProperty("key3", "value3");
        // No additional interactions should have happened
        verifyNoMoreInteractions(mockContext);
    }

    @Test
    @DisplayName("addProperties(empty Properties) should not call Context.putProperty")
    void testAddPropertiesWithEmptyProperties() {
        // Arrange
        Properties empty = new Properties();
        // Act
        contextUtil.addProperties(empty);
        // Assert – nothing should be forwarded to the context
        verifyNoInteractions(mockContext);
    }

    @Test
    @DisplayName("addProperties(single entry) forwards exactly one putProperty call")
    void testAddPropertiesSingleEntry() {
        // Arrange
        Properties props = new Properties();
        props.setProperty("key1", "value1");
        // Act
        contextUtil.addProperties(props);
        // Assert
        verify(mockContext, times(1)).putProperty("key1", "value1");
        verifyNoMoreInteractions(mockContext);
    }

    @Test
    @DisplayName("addProperties(multiple entries) forwards each entry to Context")
    void testAddPropertiesMultipleEntries() {
        // Arrange
        Properties props = new Properties();
        props.setProperty("a", "1");
        props.setProperty("b", "2");
        props.setProperty("c", "3");
        // Act
        contextUtil.addProperties(props);
        // Assert – order is not important
        verify(mockContext, times(1)).putProperty("a", "1");
        verify(mockContext, times(1)).putProperty("b", "2");
        verify(mockContext, times(1)).putProperty("c", "3");
        verifyNoMoreInteractions(mockContext);
    }

    @Test
    @DisplayName("addProperties(non‑String key) throws ClassCastException")
    void testAddPropertiesNonStringKey() {
        // Arrange: use Hashtable put to insert a non‑String key
        Properties props = new Properties();
        props.put(Integer.valueOf(10), "val");
        // Act & Assert
        assertThrows(ClassCastException.class, () -> contextUtil.addProperties(props), "Casting a non‑String key should raise ClassCastException");
    }

    @Test
    @DisplayName("addProperties(non‑String value) throws ClassCastException")
    void testAddPropertiesNonStringValue() {
        // Arrange: insert a non‑String value
        Properties props = new Properties();
        props.put("key", Integer.valueOf(5));
        // Act & Assert
        assertThrows(ClassCastException.class, () -> contextUtil.addProperties(props), "Casting a non‑String value should raise ClassCastException");
    }

    @Test
    @DisplayName("addProperties(null key entry) propagates NullPointerException")
    void testAddPropertiesNullKey() {
        // Arrange: use the custom Properties subclass that allows null keys
        Properties props = new NullAllowedProperties();
        props.put(null, "value");
        // Configure the mock to throw NPE when a null key is supplied
        doThrow(new NullPointerException("null key")).when(mockContext).putProperty(isNull(), anyString());
        // Act & Assert
        assertThrows(NullPointerException.class, () -> contextUtil.addProperties(props), "Null key should cause NullPointerException when forwarded to Context");
    }

    @Test
    @DisplayName("addProperties(null value entry) propagates NullPointerException")
    void testAddPropertiesNullValue() {
        // Arrange: use the custom Properties subclass that allows null values
        Properties props = new NullAllowedProperties();
        props.put("key", null);
        // Configure the mock to throw NPE when a null value is supplied
        doThrow(new NullPointerException("null value")).when(mockContext).putProperty(anyString(), isNull());
        // Act & Assert
        assertThrows(NullPointerException.class, () -> contextUtil.addProperties(props), "Null value should cause NullPointerException when forwarded to Context");
    }

    @Test
    @DisplayName("addProperties(duplicate key) forwards only the last value")
    void testAddPropertiesDuplicateKey() {
        // Arrange: the second call overwrites the first in a Properties object
        Properties props = new Properties();
        props.setProperty("dup", "first");
        // overwrites
        props.setProperty("dup", "second");
        // Act
        contextUtil.addProperties(props);
        // Assert – only one call with the final value
        verify(mockContext, times(1)).putProperty("dup", "second");
        verifyNoMoreInteractions(mockContext);
    }

    @Test
    @DisplayName("addProperties(empty string key/value) forwards correctly")
    void testAddPropertiesEmptyStringKeyAndValue() {
        // Arrange
        Properties props = new Properties();
        props.setProperty("", "");
        // Act
        contextUtil.addProperties(props);
        // Assert
        verify(mockContext, times(1)).putProperty("", "");
        verifyNoMoreInteractions(mockContext);
    }

    @Test
    @DisplayName("addProperties(large map of 100 entries) forwards all entries")
    void testAddPropertiesLargeMap() {
        // Arrange
        Properties props = new Properties();
        IntStream.range(0, 100).forEach(i -> props.setProperty("k" + i, "v" + i));
        // Act
        contextUtil.addProperties(props);
        // Assert – verify 100 distinct calls
        verify(mockContext, times(100)).putProperty(anyString(), anyString());
        // Optional: verify a few concrete pairs to be extra safe
        verify(mockContext).putProperty("k0", "v0");
        verify(mockContext).putProperty("k99", "v99");
        verifyNoMoreInteractions(mockContext);
    }

    @Test
    @DisplayName("addProperties with null Context should throw NullPointerException")
    void testAddPropertiesNullContext() {
        // Arrange: create a ContextUtil whose internal context field is null.
        // The constructor that accepts a Context allows passing null.
        ContextUtil utilWithNullContext = new ContextUtil(null);
        Properties props = new Properties();
        props.setProperty("someKey", "someValue");
        // Act & Assert
        assertThrows(NullPointerException.class, () -> utilWithNullContext.addProperties(props), "Calling addProperties when the internal Context is null should raise NPE");
    }
}
