package ch.qos.logback.core.joran.util.beans;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class BeanDescription_getSetter_Test {

    // ----- collaborators ----------------------------------------------------
    @Mock
    Map<String, Method> // not used in these tests
    mockGetterMap;

    @Mock
    Map<String, Method> mockSetterMap;

    @Mock
    Map<String, Method> mockAdderMap;

    // ----- system under test ------------------------------------------------
    BeanDescription beanDescription;

    // ----- test data --------------------------------------------------------
    Method expectedMethod;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock Method that will be returned by the setter map
        expectedMethod = mock(Method.class);
        // Stub the setter map: return the mock Method for a known property name
        when(mockSetterMap.get("knownProperty")).thenReturn(expectedMethod);
        // For any other key, the default Mockito behaviour (null) is fine
        // Instantiate the BeanDescription using the protected constructor.
        // An anonymous subclass is used because the constructor is not public.
        beanDescription = new BeanDescription(// any class – not used by getSetter
        String.class, mockGetterMap, mockSetterMap, mockAdderMap) {
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid interference between tests
        reset(mockGetterMap, mockSetterMap, mockAdderMap);
    }

    @Test
    void getSetter_returnsMethodWhenPropertyExists() {
        // given – property name that is present in the map
        String propertyName = "knownProperty";
        // when
        Method actual = beanDescription.getSetter(propertyName);
        // then
        assertNotNull(actual, "The returned Method should not be null for a known property");
        assertSame(expectedMethod, actual, "The returned Method should be the one stored in the map");
        // Verify that the map was queried with the exact key
        verify(mockSetterMap, times(1)).get(propertyName);
    }

    @Test
    void getSetter_returnsNullWhenPropertyDoesNotExist() {
        // given – a property name that was not stubbed in the map
        String unknownProperty = "unknownProperty";
        // when
        Method actual = beanDescription.getSetter(unknownProperty);
        // then
        assertNull(actual, "The method should be null when the property is not present in the map");
        // Verify that the map was queried with the unknown key
        verify(mockSetterMap, times(1)).get(unknownProperty);
    }

    // -----------------------------------------------------------------------
    @Test
    void getSetter_nullPropertyName_returnsNull() {
        // given: no special stubbing for null key (default returns null)
        // when
        Method actual = beanDescription.getSetter(null);
        // then
        assertNull(actual);
        verify(mockSetterMap, times(1)).get(null);
    }

    // -----------------------------------------------------------------------
    @Test
    void getSetter_keyMappedToNull_returnsNull() {
        // given: explicitly map "nullValue" -> null (Mockito default already does this)
        when(mockSetterMap.get("nullValue")).thenReturn(null);
        // when
        Method actual = beanDescription.getSetter("nullValue");
        // then
        assertNull(actual);
        verify(mockSetterMap, times(1)).get("nullValue");
    }

    // -----------------------------------------------------------------------
    @Test
    void getSetter_emptyMapAlwaysReturnsNull() {
        // replace the mock with a real empty map
        Map<String, Method> emptyMap = Collections.emptyMap();
        beanDescription = new BeanDescription(String.class, mockGetterMap, emptyMap, mockAdderMap) {
        };
        Method actual = beanDescription.getSetter("anyProperty");
        assertNull(actual);
    }

    // -----------------------------------------------------------------------
    @Test
    void getSetter_nullKeyWithMethod_returnsAssociatedMethod() throws Exception {
        // real map that contains a null key
        Map<String, Method> map = new HashMap<>();
        expectedMethod = Object.class.getMethod("toString");
        map.put(null, expectedMethod);
        beanDescription = new BeanDescription(String.class, mockGetterMap, map, mockAdderMap) {
        };
        Method actual = beanDescription.getSetter(null);
        assertNotNull(actual);
        assertSame(expectedMethod, actual);
    }

    // -----------------------------------------------------------------------
    @Test
    void getSetter_caseSensitiveLookup_returnsNullOnWrongCase() {
        Map<String, Method> map = new HashMap<>();
        // key with capital N
        map.put("Name", mock(Method.class));
        beanDescription = new BeanDescription(String.class, mockGetterMap, map, mockAdderMap) {
        };
        // lower‑case lookup
        Method actual = beanDescription.getSetter("name");
        assertNull(actual);
    }

    // -----------------------------------------------------------------------
    @Test
    void getSetter_whitespaceSensitiveLookup_returnsNullWhenTrimmed() {
        Map<String, Method> map = new HashMap<>();
        // key with surrounding spaces
        map.put(" name ", mock(Method.class));
        beanDescription = new BeanDescription(String.class, mockGetterMap, map, mockAdderMap) {
        };
        // no spaces
        Method actual = beanDescription.getSetter("name");
        assertNull(actual);
    }

    // -----------------------------------------------------------------------
    @Test
    void getSetter_emptyStringKey_returnsAssociatedMethod() throws Exception {
        Map<String, Method> map = new HashMap<>();
        expectedMethod = Object.class.getMethod("toString");
        map.put("", expectedMethod);
        beanDescription = new BeanDescription(String.class, mockGetterMap, map, mockAdderMap) {
        };
        Method actual = beanDescription.getSetter("");
        assertNotNull(actual);
        assertSame(expectedMethod, actual);
    }

    // -----------------------------------------------------------------------
    @Test
    void getSetter_specialCharactersKey_returnsMethod() throws Exception {
        Map<String, Method> map = new HashMap<>();
        expectedMethod = Integer.class.getMethod("parseInt", String.class);
        map.put("prop-1", expectedMethod);
        beanDescription = new BeanDescription(String.class, mockGetterMap, map, mockAdderMap) {
        };
        Method actual = beanDescription.getSetter("prop-1");
        assertNotNull(actual);
        assertSame(expectedMethod, actual);
    }

    // -----------------------------------------------------------------------
    @Test
    void getSetter_multipleEntries_selectsCorrectMethod() throws Exception {
        Map<String, Method> map = new HashMap<>();
        map.put("a", mock(Method.class));
        expectedMethod = String.class.getMethod("trim");
        map.put("b", expectedMethod);
        map.put("c", mock(Method.class));
        beanDescription = new BeanDescription(String.class, mockGetterMap, map, mockAdderMap) {
        };
        Method actual = beanDescription.getSetter("b");
        assertNotNull(actual);
        assertSame(expectedMethod, actual);
    }

    // -----------------------------------------------------------------------
    @Test
    void getSetter_staticMethodKey_returnsMethod() throws Exception {
        Map<String, Method> map = new HashMap<>();
        // static method
        expectedMethod = Integer.class.getMethod("parseInt", String.class);
        map.put("staticParse", expectedMethod);
        beanDescription = new BeanDescription(String.class, mockGetterMap, map, mockAdderMap) {
        };
        Method actual = beanDescription.getSetter("staticParse");
        assertNotNull(actual);
        assertSame(expectedMethod, actual);
    }

    // -----------------------------------------------------------------------
    @Test
    void getSetter_nullInternalMap_throwsNPE() {
        // Construct BeanDescription with a null setter map
        beanDescription = new BeanDescription(String.class, mockGetterMap, // <-- null map
        null, mockAdderMap) {
        };
        assertThrows(NullPointerException.class, () -> beanDescription.getSetter("anyProperty"));
    }
}
