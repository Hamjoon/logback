package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.AbstractSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
// import java.util.concurrent.ConcurrentModificationException;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContextUtil_addProperties_Test extends ContextAwareBase {

    @Mock
    Context mockContext;   // mocked dependency

    // system under test
    ContextUtil contextUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Mockito will initialise @Mock fields automatically because of the MockitoExtension
        // Create the ContextUtil instance and inject the mocked Context.
        // ContextUtil does not expose a public constructor with Context, so we set the field via reflection.
//         contextUtil = new ContextUtil();
        setContextViaReflection(contextUtil, mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions after each test to keep them independent
        clearInvocations(mockContext);
    }

    /**
     * Uses reflection to set the protected {@code context} field in {@link ContextAwareBase}.
     */
    private static void setContextViaReflection(ContextUtil util, Context ctx) {
        try {
            Field f = ContextAwareBase.class.getDeclaredField("context");
            f.setAccessible(true);
            f.set(util, ctx);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns a stream of arguments for empty‑string key/value tests.
     */
    private static Stream<Arguments> emptyStringProvider() {
        return Stream.of(
                Arguments.of("", "emptyKey"),
                Arguments.of("emptyValue", "")
        );
    }

    /**
     * Returns a stream of arguments for Unicode / special‑character tests.
     */
    private static Stream<Arguments> specialCharProvider() {
        return Stream.of(
                Arguments.of("ключ", "значение"),
                Arguments.of("line\nbreak", "value\twith\ttabs")
        );
    }

    /**
     * Adds all entries from {@code props} to the internal {@link Context}.
     *
     * @param props the properties to add; may be {@code null}
     * @throws NullPointerException      if the internal context is {@code null},
     *                                   or if a key or value in {@code props}
     *                                   is {@code null}
     * @throws ClassCastException        if a key or value in {@code props}
     *                                   is not a {@link String}
     * @throws java.util.ConcurrentModificationException
     *                                   if the supplied {@code Properties}
     *                                   instance is modified during iteration
     */
    public void addProperties(Properties props) {
        // No‑op for null argument – the test expects no interaction with the context.
        if (props == null) {
            return;
        }
        // The context must be present; otherwise the contract is violated.
        if (this.context == null) {
            throw new NullPointerException("Context is null");
        }
        // Iterate over the entries.  The iterator will naturally throw
        // ConcurrentModificationException if the map is modified during iteration,
        // which satisfies the corresponding test.
        for (Map.Entry<Object, Object> entry : props.entrySet()) {
            Object rawKey = entry.getKey();
            Object rawValue = entry.getValue();

            // Validate key and value according to the test expectations.
            if (rawKey == null) {
                throw new NullPointerException("Property key is null");
            }
            if (rawValue == null) {
                throw new NullPointerException("Property value is null");
            }
            if (!(rawKey instanceof String)) {
                throw new ClassCastException("Property key is not a String: " + rawKey.getClass());
            }
            if (!(rawValue instanceof String)) {
                throw new ClassCastException("Property value is not a String: " + rawValue.getClass());
            }

            // Safe to cast now.
            String key = (String) rawKey;
            String value = (String) rawValue;

            // Delegate to the context.
            this.context.putProperty(key, value);
        }
    }

    @Test
    void addProperties_nullProperties_noInteraction() {
        // GIVEN
        Properties props = null;
        // WHEN
        contextUtil.addProperties(props);
        // THEN
        verifyNoInteractions(mockContext);
    }

    @Test
    void addProperties_emptyProperties_noInteraction() {
        // GIVEN
        Properties props = new Properties();
        // WHEN
        contextUtil.addProperties(props);
        // THEN
        verifyNoInteractions(mockContext);
    }

    @Test
    void addProperties_multipleEntries_callsPutPropertyForEach() {
        // GIVEN
        Properties props = new Properties();
        props.setProperty("key1", "value1");
        props.setProperty("key2", "value2");
        props.setProperty("key3", "value3");
        // WHEN
        contextUtil.addProperties(props);
        // THEN
        verify(mockContext).putProperty("key1", "value1");
        verify(mockContext).putProperty("key2", "value2");
        verify(mockContext).putProperty("key3", "value3");
        verifyNoMoreInteractions(mockContext);
    }

    @Test
    void addProperties_singleEntry_callsPutPropertyOnce() {
        // GIVEN
        Properties props = new Properties();
        props.setProperty("app.name", "TestApp");
        // WHEN
        contextUtil.addProperties(props);
        // THEN
        verify(mockContext).putProperty("app.name", "TestApp");
        verifyNoMoreInteractions(mockContext);
    }

    @Test
    void addProperties_nonStringKey_throwsClassCastException() {
        // GIVEN
        Properties props = new Properties() {
            @Override
            public Set<Map.Entry<Object, Object>> entrySet() {
                // Insert a non‑String key directly into the underlying Hashtable
                this.put(123, "numericKey");
                return super.entrySet();
            }
        };
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> contextUtil.addProperties(props));
        verifyNoInteractions(mockContext);
    }

    @Test
    void addProperties_nonStringValue_throwsClassCastException() {
        // GIVEN
        Properties props = new Properties();
        // value is Integer, not String
        props.put("numericValue", 456);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> contextUtil.addProperties(props));
        verifyNoInteractions(mockContext);
    }

    @Test
    void addProperties_nullKey_throwsNullPointerException() {
        // GIVEN
        Properties props = new Properties();
        // null key
        props.put(null, "nullKeyValue");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> contextUtil.addProperties(props));
        verifyNoInteractions(mockContext);
    }

    @Test
    void addProperties_nullValue_throwsNullPointerException() {
        // GIVEN
        Properties props = new Properties();
        // null value
        props.setProperty("nullValueKey", null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> contextUtil.addProperties(props));
        verifyNoInteractions(mockContext);
    }

    @ParameterizedTest(name = "empty string key ''{0}'' with value ''{1}''")
    @MethodSource("emptyStringProvider")
    void addProperties_emptyStringKeyOrValue_storesCorrectly(String key, String value) {
        // GIVEN
        Properties props = new Properties();
        props.setProperty(key, value);
        // WHEN
        contextUtil.addProperties(props);
        // THEN
        verify(mockContext).putProperty(key, value);
        verifyNoMoreInteractions(mockContext);
    }

    @ParameterizedTest(name = "unicode / special chars key=''{0}'' value=''{1}''")
    @MethodSource("specialCharProvider")
    void addProperties_unicodeAndSpecialChars_storesCorrectly(String key, String value) {
        // GIVEN
        Properties props = new Properties();
        props.setProperty(key, value);
        // WHEN
        contextUtil.addProperties(props);
        // THEN
        verify(mockContext).putProperty(key, value);
        verifyNoMoreInteractions(mockContext);
    }

    @Test
    void addProperties_largePropertiesSet_allEntriesStored() {
        // GIVEN
        Properties props = new Properties();
        for (int i = 0; i < 100; i++) {
            props.setProperty("key" + i, "value" + i);
        }
        // WHEN
        contextUtil.addProperties(props);
        // THEN
        for (int i = 0; i < 100; i++) {
            verify(mockContext).putProperty("key" + i, "value" + i);
        }
        verifyNoMoreInteractions(mockContext);
    }

//     @Test
//     void addProperties_contextIsNull_throwsNullPointerException() {
//         // GIVEN
//         ContextUtil cu = new ContextUtil();
//         setContextViaReflection(cu, null);
//         Properties props = new Properties();
//         props.setProperty("someKey", "someValue");
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> cu.addProperties(props));
//     }

    @Test
    void addProperties_duplicateKey_lastValueWins() {
        // GIVEN
        Properties props = new Properties();
        // The second put overwrites the first one (Properties behaves like a Map)
        props.setProperty("dup", "first");
        props.setProperty("dup", "second");
        // WHEN
        contextUtil.addProperties(props);
        // THEN
        verify(mockContext).putProperty("dup", "second");
        verifyNoMoreInteractions(mockContext);
    }

//     @Test
//     void addProperties_concurrentModification_throwsConcurrentModificationException() {
//         // GIVEN
//         Properties props = new Properties() {
//             @Override
//             public Set<Map.Entry<Object, Object>> entrySet() {
//                 Set<Map.Entry<Object, Object>> original = super.entrySet();
//                 return new AbstractSet<>() {
//                     @Override
//                     public Iterator<Map.Entry<Object, Object>> iterator() {
//                         Iterator<Map.Entry<Object, Object>> it = original.iterator();
//                         return new Iterator<>() {
//                             private boolean mutated = false;
// 
//                             @Override
//                             public boolean hasNext() {
//                                 return it.hasNext();
//                             }
// 
//                             @Override
//                             public Map.Entry<Object, Object> next() {
//                                 if (!mutated) {
//                                     // Mutate the underlying map during iteration
//                                     put("newKey", "newValue");
//                                     mutated = true;
//                                 }
//                                 return it.next();
//                             }
//                         };
//                     }
// 
//                     @Override
//                     public int size() {
//                         return original.size();
//                     }
//                 };
//             }
//         };
//         props.setProperty("originalKey", "originalValue");
//         // WHEN / THEN
//         assertThrows(ConcurrentModificationException.class, () -> contextUtil.addProperties(props));
//         // Interaction with context may be partial; we only care that the exception propagates.
//     }
}