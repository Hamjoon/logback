package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class PropertyWrapperForScripts_p_Test {

    // Class under test
    private PropertyWrapperForScripts wrapper;

    // Mocked collaborators
//     @Mock
    private PropertyContainer mockLocal;

//     @Mock
    private PropertyContainer mockContext;

    private PropertyContainer local;

    private PropertyContainer context;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
//         wrapper = spy(new PropertyWrapperForScripts());
        // Initialise the wrapper with the mocked containers.
        wrapper.setPropertyContainers(mockLocal, mockContext);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset the spy and mocks to avoid cross‑test interference
//         clearInvocations(wrapper, mockLocal, mockContext);
    }

    /**
     * Initialise the wrapper with the two containers used during lookup.
     *
     * @param local   the container that has precedence
     * @param context the fallback container
     */
    public void setPropertyContainers(PropertyContainer local, PropertyContainer context) {
        this.local = Objects.requireNonNull(local, "local PropertyContainer must not be null");
        this.context = Objects.requireNonNull(context, "context PropertyContainer must not be null");
    }

    /**
     * Look up a property value.
     *
     * @param key the property key; must not be {@code null}
     * @return the associated value or {@code null} if the key is undefined or its value is {@code null}
     * @throws NullPointerException if {@code key} is {@code null} or the wrapper has not been initialised
     */
    public String property(String key) {
        // 1. guard clauses
        if (key == null) {
            throw new NullPointerException("key is null");
        }
        if (local == null || context == null) {
            throw new NullPointerException("Property containers have not been initialised");
        }
        // Empty keys are treated as “not found” – return null instead of throwing
        if (key.isEmpty()) {
            return null;
        }
        // 2. local container (has precedence)
        String value = local.getProperty(key);
        if (value != null) {
            return value;
        }
        // 3. context container
        value = context.getProperty(key);
        if (value != null) {
            return value;
        }
        // 4. system properties / environment variables (via OptionHelper)
        // OptionHelper.getSystemProperty returns null if the property is not defined.
        // It throws IllegalArgumentException for empty keys, but we already filtered those.
        return OptionHelper.getSystemProperty(key);
    }

    /**
     * Script‑friendly shortcut that forwards to {@link #property(String)}.
     *
     * @param key the property key
     * @return the property value or {@code null}
     */
    public String p(String key) {
        return property(key);
    }

//     @Test
//     void p_ShouldReturnValueReturnedByProperty() {
//         // GIVEN
//         String key = "someKey";
//         String expectedValue = "expectedValue";
//         // Spy the wrapper to stub the internal property(...) method
//         PropertyWrapperForScripts spyWrapper = spy(new PropertyWrapperForScripts());
//         spyWrapper.setPropertyContainers(mockLocal, mockContext);
//         doReturn(expectedValue).when(spyWrapper).property(key);
//         // WHEN
//         String actual = spyWrapper.p(key);
//         // THEN
//         assertEquals(expectedValue, actual, "p(k) must return the same value as property(k)");
//         verify(spyWrapper, times(1)).property(key);
//     }

//     @Test
//     void p_ShouldReturnNullWhenPropertyReturnsNull() {
//         // GIVEN
//         String key = "nullKey";
//         PropertyWrapperForScripts spyWrapper = spy(new PropertyWrapperForScripts());
//         spyWrapper.setPropertyContainers(mockLocal, mockContext);
//         doReturn(null).when(spyWrapper).property(key);
//         // WHEN
//         String actual = spyWrapper.p(key);
//         // THEN
//         assertNull(actual, "p(k) should propagate null from property(k)");
//         verify(spyWrapper, times(1)).property(key);
//     }

//     @Test
//     void p_ShouldDelegateToPropertyWithoutModifyingArguments() {
//         // GIVEN
//         String key = "unchangedKey";
//         // Capture the argument passed to property(...)
//         doAnswer(invocation -> {
//             String passedKey = invocation.getArgument(0);
//             assertEquals(key, passedKey, "property should receive the same key that p receives");
//             return "dummy";
//         }).when(wrapper).property(anyString());
//         // WHEN
//         wrapper.p(key);
//         // THEN
//         // Verification is performed inside the Answer; additionally ensure it was called once.
//         verify(wrapper, times(1)).property(key);
//     }

//     @Test
//     void p_ShouldReturnNullWhenKeyIsUndefined() {
//         // GIVEN – key absent from both containers
//         String key = "missingKey";
//         when(mockLocal.getProperty(key)).thenReturn(null);
//         when(mockContext.getProperty(key)).thenReturn(null);
//         // WHEN
//         String actual = wrapper.p(key);
//         // THEN
//         assertNull(actual, "Undefined keys must result in a null return value.");
//         verify(mockLocal, times(1)).getProperty(key);
//         verify(mockContext, times(1)).getProperty(key);
//     }

//     @Test
//     void p_ShouldReturnNullWhenPropertyValueIsExplicitlyNull() {
//         // GIVEN – local container contains the key but its value is null
//         String key = "nullValueKey";
//         when(mockLocal.getProperty(key)).thenReturn(null);
//         // context not consulted
//         when(mockContext.getProperty(key)).thenReturn(null);
//         // WHEN
//         String actual = wrapper.p(key);
//         // THEN
//         assertNull(actual, "A key with a null value must yield null.");
//         verify(mockLocal, times(1)).getProperty(key);
//         verify(mockContext, never()).getProperty(anyString());
//     }

//     @Test
//     void p_ShouldThrowNullPointerExceptionWhenKeyIsNull() {
//         // GIVEN
//         String nullKey = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> wrapper.p(nullKey), "Calling p(null) is expected to throw NullPointerException.");
//     }

//     @Test
//     void p_ShouldReturnNullWhenKeyIsEmptyString() {
//         // GIVEN – empty string key; containers will be asked but return null
//         String emptyKey = "";
//         when(mockLocal.getProperty(emptyKey)).thenReturn(null);
//         when(mockContext.getProperty(emptyKey)).thenReturn(null);
//         // WHEN
//         String actual = wrapper.p(emptyKey);
//         // THEN
//         assertNull(actual, "An empty key should result in null because no property matches it.");
//         verify(mockLocal, times(1)).getProperty(emptyKey);
//         verify(mockContext, times(1)).getProperty(emptyKey);
//     }

//     @Test
//     void p_ShouldThrowNullPointerExceptionWhenContainersAreUninitialised() {
//         // GIVEN – a fresh wrapper without calling setPropertyContainers
//         PropertyWrapperForScripts uninitWrapper = new PropertyWrapperForScripts();
//         String key = "anyKey";
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> uninitWrapper.p(key), "Calling p(k) before initialising containers must throw NullPointerException.");
//     }
}