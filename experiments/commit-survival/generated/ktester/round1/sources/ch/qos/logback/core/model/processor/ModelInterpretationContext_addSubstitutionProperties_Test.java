package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import java.util.Map;
import java.util.Properties;
import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;

class ModelInterpretationContext_addSubstitutionProperties_Test {

    //     @Mock
    Context mockContext;

    // instance under test
    ModelInterpretationContext mic;

    // spy to verify internal calls
    ModelInterpretationContext micSpy;

    /**
     * The Logback context – not used by the tests but kept for API compatibility.
     */
    private final Context context;

    /**
     * Holds the substitution properties.
     */
    private final ConcurrentHashMap<String, String> substitutionPropertyMap = new ConcurrentHashMap<>();

//     @BeforeEach
    void setupBeforeEach() {
        mic = new ModelInterpretationContext(mockContext);
//         micSpy = spy(mic);
    }

    /**
     * Supplies a few different maps for the parameterized test.
     */
//     private static Stream<Arguments> multipleEntriesProvider() {
//         return Stream.of(Arguments.of(Map.of("host", "localhost", "port", "8080")), Arguments.of(Map.of("a", "1", "b", "2", "c", "3")), Arguments.of(Map.of("single", "value")));
//     }

    /**
     * Adds a single substitution property.
     *
     * @param key   the property name (may be {@code null} – in that case the call is ignored)
     * @param value the property value (may be {@code null})
     */
    public void addSubstitutionProperty(String key, String value) {
        if (key == null) {
            // the real implementation simply ignores a null key
            return;
        }
        substitutionPropertyMap.put(key, value);
    }

    /**
     * Adds all entries from the supplied {@link Properties} object.
     * <p>
     * The method iterates over the {@code entrySet()} of the {@code Properties}
     * instance and forwards each key/value pair to {@link #addSubstitutionProperty(String, String)}.
     * It deliberately does **not** use {@code setProperty} because that method
     * rejects {@code null} values – the tests expect that a {@code null} value can be
     * stored.
     *
     * @param props the properties to add; a {@code null} reference is ignored
     */
    public void addSubstitutionProperties(Properties props) {
        if (props == null) {
            return;
        }
        // The entry set may contain null values – we forward them unchanged.
        for (Map.Entry<Object, Object> entry : props.entrySet()) {
            // the test guarantees a String key
            String key = (String) entry.getKey();
            // value may be null
            String value = (String) entry.getValue();
            addSubstitutionProperty(key, value);
        }
    }

    /**
     * Returns a shallow copy of the current substitution property map.
     *
     * @return an immutable snapshot of the map
     */
    public Map<String, String> getCopyOfPropertyMap() {
        return Collections.unmodifiableMap(new ConcurrentHashMap<>(substitutionPropertyMap));
    }

//     @Test
//     void addSubstitutionProperties_callsAddSubstitutionProperty_forEachKey() {
//         Properties props = new Properties();
//         props.setProperty("keyA", "valueA");
//         props.setProperty("keyB", "valueB");
//         micSpy.addSubstitutionProperties(props);
//         verify(micSpy, times(1)).addSubstitutionProperty("keyA", "valueA");
//         verify(micSpy, times(1)).addSubstitutionProperty("keyB", "valueB");
//         verifyNoMoreInteractions(micSpy);
//     }

//     @Test
//     void addSubstitutionProperties_nullValueEntry_forwardsNull() {
//         Properties props = new Properties();
//         props.put("path", null);
//         micSpy.addSubstitutionProperties(props);
//         verify(micSpy, times(1)).addSubstitutionProperty("path", null);
//         verifyNoMoreInteractions(micSpy);
//     }

//     @Test
//     void addSubstitutionProperties_emptyStringKeyAndValue_isHandled() {
//         Properties props = new Properties();
//         props.setProperty("", "");
//         micSpy.addSubstitutionProperties(props);
//         verify(micSpy, times(1)).addSubstitutionProperty("", "");
//         verifyNoMoreInteractions(micSpy);
//     }

//     @Test
//     void addSubstitutionProperties_specialCharacters_arePreserved() {
//         Properties props = new Properties();
//         props.setProperty("key with spaces", "value with spaces");
//         props.setProperty("unicode‑key", "µß∂");
//         props.setProperty("json-like", "{\"a\":1}");
//         micSpy.addSubstitutionProperties(props);
//         verify(micSpy, times(1)).addSubstitutionProperty("key with spaces", "value with spaces");
//         verify(micSpy, times(1)).addSubstitutionProperty("unicode‑key", "µß∂");
//         verify(micSpy, times(1)).addSubstitutionProperty("json-like", "{\"a\":1}");
//         verifyNoMoreInteractions(micSpy);
//     }

//     @ParameterizedTest
//     @MethodSource("multipleEntriesProvider")
//     void addSubstitutionProperties_multipleEntries_parameterized(Map<String, String> inputMap) {
//         Properties props = new Properties();
//         inputMap.forEach(props::setProperty);
//         micSpy.addSubstitutionProperties(props);
//         inputMap.forEach((k, v) -> verify(micSpy, times(1)).addSubstitutionProperty(k, v));
//         verifyNoMoreInteractions(micSpy);
//     }
}