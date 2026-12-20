package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.hook.ShutdownHook;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ContextUtil_addProperties_Test {

    @Mock
    Context mockContext;

    ContextUtil contextUtil;

    @BeforeEach
    void setupBeforeEach() {
        // ContextUtil has a constructor that accepts a Context (see production code).
        contextUtil = new ContextUtil(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions remain on the mock.
        verifyNoMoreInteractions(mockContext);
    }

    /**
     * Supplies a stream of arguments for {@link #addProperties_normalBehaviour(Properties, Map)}.
     *
     * Each argument consists of:
     * <ul>
     *   <li>a {@link Properties} instance to pass to the method under test</li>
     *   <li>a map describing the expected {@code putProperty(key,value)} invocations on the mock Context</li>
     * </ul>
     */
    private static Stream<Arguments> providePropertiesForNormalBehaviour() {
        // 1. empty Properties → no calls
        Properties empty = new Properties();
        // 2. single entry
        Properties one = new Properties();
        one.setProperty("key1", "value1");
        // 3. two entries
        Properties two = new Properties();
        two.setProperty("k1", "v1");
        two.setProperty("k2", "v2");
        return Stream.of(Arguments.of(empty, Collections.emptyMap()), Arguments.of(one, Map.of("key1", "value1")), Arguments.of(two, Map.of("k1", "v1", "k2", "v2")));
    }

    @Test
    void addProperties_nullProperties_noInteraction() {
        // given
        Properties props = null;
        // when
        contextUtil.addProperties(props);
        // then
        verifyNoInteractions(mockContext);
    }

    @Test
    void addProperties_multipleEntries_propertiesPutCalledForEach() {
        // given
        Properties props = new Properties();
        props.setProperty("key1", "value1");
        props.setProperty("key2", "value2");
        props.setProperty("key3", "value3");
        // when
        contextUtil.addProperties(props);
        // then
        verify(mockContext).putProperty("key1", "value1");
        verify(mockContext).putProperty("key2", "value2");
        verify(mockContext).putProperty("key3", "value3");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("providePropertiesForNormalBehaviour")
    @DisplayName("addProperties – normal behaviour with various property sets")
    void addProperties_normalBehaviour(Properties props, Map<String, String> expectedCalls) {
        // when
        contextUtil.addProperties(props);
        // then – verify each expected putProperty call
        expectedCalls.forEach((k, v) -> verify(mockContext).putProperty(k, v));
        // and – ensure no other interactions
        verifyNoMoreInteractions(mockContext);
    }

    @Test
    @DisplayName("addProperties – non‑String key causes ClassCastException")
    void addProperties_nonStringKey_throwsClassCastException() {
        // given: a Properties where the key is an Integer
        Properties props = new Properties() {

            @Override
            public Set<Map.Entry<Object, Object>> entrySet() {
                // create a single entry with a non‑String key
                Map.Entry<Object, Object> entry = new AbstractMap.SimpleEntry<>(Integer.valueOf(1), "value");
                return Set.of(entry);
            }
        };
        // when / then
        assertThrows(ClassCastException.class, () -> contextUtil.addProperties(props));
        // No interaction with the mock Context should have happened because the exception
        // occurs before any call to Context.putProperty.
        verifyNoInteractions(mockContext);
    }

    @Test
    @DisplayName("addProperties – non‑String value causes ClassCastException")
    void addProperties_nonStringValue_throwsClassCastException() {
        // given: a Properties where the value is an Integer
        Properties props = new Properties() {

            @Override
            public Set<Map.Entry<Object, Object>> entrySet() {
                Map.Entry<Object, Object> entry = new AbstractMap.SimpleEntry<>("key", Integer.valueOf(42));
                return Set.of(entry);
            }
        };
        // when / then
        assertThrows(ClassCastException.class, () -> contextUtil.addProperties(props));
        // No interaction with the mock Context should have happened.
        verifyNoInteractions(mockContext);
    }

    @Test
    @DisplayName("addProperties – null key triggers NullPointerException from Context")
    void addProperties_nullKey_throwsNullPointerExceptionFromContext() {
        // given: a Properties with a null key
        Properties props = new Properties() {

            @Override
            public Set<Map.Entry<Object, Object>> entrySet() {
                Map.Entry<Object, Object> entry = new AbstractMap.SimpleEntry<>(null, "value");
                return Set.of(entry);
            }
        };
        // Configure the mock to throw NPE when putProperty is called with a null key
        doThrow(new NullPointerException("key is null")).when(mockContext).putProperty(isNull(), anyString());
        // when / then
        NullPointerException ex = assertThrows(NullPointerException.class, () -> contextUtil.addProperties(props));
        assertEquals("key is null", ex.getMessage());
        // verify that the method attempted to store the property
        verify(mockContext).putProperty(null, "value");
    }

    @Test
    @DisplayName("addProperties – null value triggers NullPointerException from Context")
    void addProperties_nullValue_throwsNullPointerExceptionFromContext() {
        // given: a Properties with a null value
        Properties props = new Properties() {

            @Override
            public Set<Map.Entry<Object, Object>> entrySet() {
                Map.Entry<Object, Object> entry = new AbstractMap.SimpleEntry<>("key", null);
                return Set.of(entry);
            }
        };
        // Configure the mock to throw NPE when putProperty is called with a null value
        doThrow(new NullPointerException("value is null")).when(mockContext).putProperty(eq("key"), isNull());
        // when / then
        NullPointerException ex = assertThrows(NullPointerException.class, () -> contextUtil.addProperties(props));
        assertEquals("value is null", ex.getMessage());
        // verify that the method attempted to store the property
        verify(mockContext).putProperty("key", null);
    }

    @Test
    @DisplayName("addProperties – ContextUtil with null Context throws NullPointerException")
    void addProperties_contextIsNull_throwsNullPointerException() {
        // Construct a ContextUtil without a Context (the constructor accepts null)
        ContextUtil utilWithNullContext = new ContextUtil(null);
        // Prepare a non‑empty Properties – the exact content does not matter
        Properties props = new Properties();
        props.setProperty("anyKey", "anyValue");
        // when / then
        NullPointerException ex = assertThrows(NullPointerException.class, () -> utilWithNullContext.addProperties(props));
        // The NPE originates from the attempt to dereference the null 'context' field.
        // No interaction with a mock is possible here.
        // default NPE message
        assertNull(ex.getMessage());
    }
}