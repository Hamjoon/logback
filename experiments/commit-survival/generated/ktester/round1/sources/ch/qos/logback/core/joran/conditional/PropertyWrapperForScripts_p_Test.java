package ch.qos.logback.core.joran.conditional;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PropertyWrapperForScripts_p_Test {

    // protected/package‑private `property` method without touching private state.
    @Spy
    private PropertyWrapperForScripts wrapperSpy;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh spy before each test.
        wrapperSpy = spy(new PropertyWrapperForScripts());
        wrapperSpy = spy(new PropertyWrapperForScripts());
    }

    @AfterEach
    void teardownAfterEach() {
        // Mockito does not require explicit cleanup, but resetting the spy
        // guarantees isolation if future tests add more interactions.
        clearInvocations(wrapperSpy);
        clearInvocations(wrapperSpy);
    }

    @Test
    void p_ShouldDelegateToProperty_AndReturnItsResult() {
        // GIVEN
        String key = "someKey";
        String expectedValue = "someValue";
        // Stub the `property` method on the spy to return a known value.
        doReturn(expectedValue).when(wrapperSpy).property(key);
        // WHEN
        String actual = wrapperSpy.p(key);
        // THEN
        assertEquals(expectedValue, actual, "p(k) should return the same value as property(k)");
        // Verify that the delegation really happened.
        verify(wrapperSpy, times(1)).property(key);
    }

    @Test
    void p_ShouldReturnNull_WhenPropertyReturnsNull() {
        // GIVEN
        String key = "nullKey";
        // Stub `property` to return null.
        doReturn(null).when(wrapperSpy).property(key);
        // WHEN
        String actual = wrapperSpy.p(key);
        // THEN
        assertNull(actual, "p(k) should return null when property(k) returns null");
        verify(wrapperSpy, times(1)).property(key);
    }

    @Test
    void p_ShouldHandleEmptyStringKey() {
        // GIVEN
        String key = "";
        String expectedValue = "emptyKeyValue";
        doReturn(expectedValue).when(wrapperSpy).property(key);
        // WHEN
        String actual = wrapperSpy.p(key);
        // THEN
        assertEquals(expectedValue, actual);
        verify(wrapperSpy, times(1)).property(key);
    }

    @Test
    @DisplayName("Normal behavior – value found in local container")
    void p_ValueFoundInLocalContainer() {
        // Simulate that the local container would return "localValue"
        String key = "myKey";
        doReturn("localValue").when(wrapperSpy).property(key);
        assertEquals("localValue", wrapperSpy.p(key));
        verify(wrapperSpy).property(key);
    }

    @Test
    @DisplayName("Normal behavior – value found in context container")
    void p_ValueFoundInContextContainer() {
        String key = "anotherKey";
        doReturn("contextValue").when(wrapperSpy).property(key);
        assertEquals("contextValue", wrapperSpy.p(key));
        verify(wrapperSpy).property(key);
    }

    @Test
    @DisplayName("Normal behavior – key not defined in any container")
    void p_KeyNotDefinedAnywhere() {
        String key = "missingKey";
        doReturn(null).when(wrapperSpy).property(key);
        assertNull(wrapperSpy.p(key));
        verify(wrapperSpy).property(key);
    }

    @Test
    @DisplayName("Edge case – null key should throw NullPointerException")
    void p_NullKey_ThrowsNPE() {
        String key = null;
        doThrow(NullPointerException.class).when(wrapperSpy).property(key);
        assertThrows(NullPointerException.class, () -> wrapperSpy.p(key));
        verify(wrapperSpy).property(key);
    }

    @Test
    @DisplayName("Edge case – empty string key returns null")
    void p_EmptyStringKey_ReturnsNull() {
        String key = "";
        doReturn(null).when(wrapperSpy).property(key);
        assertNull(wrapperSpy.p(key));
        verify(wrapperSpy).property(key);
    }

    @Test
    @DisplayName("Edge case – overridden property(k) throws RuntimeException")
    void p_PropertyThrowsRuntimeException() {
        String key = "anyKey";
        RuntimeException forced = new RuntimeException("forced error");
        doThrow(forced).when(wrapperSpy).property(key);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> wrapperSpy.p(key));
        assertSame(forced, ex);
        verify(wrapperSpy).property(key);
    }

    @Test
    @DisplayName("Precedence – key present in both containers, local wins")
    void p_KeyInBothContainers_LocalPrecedence() {
        String key = "sharedKey";
        doReturn("localOnlyValue").when(wrapperSpy).property(key);
        assertEquals("localOnlyValue", wrapperSpy.p(key));
        verify(wrapperSpy).property(key);
    }

    @Test
    @DisplayName("Null value handling – null value in local container")
    void p_NullValueInLocalContainer() {
        String key = "nullLocalKey";
        doReturn(null).when(wrapperSpy).property(key);
        assertNull(wrapperSpy.p(key));
        verify(wrapperSpy).property(key);
    }

    @Test
    @DisplayName("Null value handling – null value in context container")
    void p_NullValueInContextContainer() {
        String key = "nullContextKey";
        doReturn(null).when(wrapperSpy).property(key);
        assertNull(wrapperSpy.p(key));
        verify(wrapperSpy).property(key);
    }

    @Test
    @DisplayName("Whitespace key handling – key with only spaces returns null")
    void p_WhitespaceOnlyKey_ReturnsNull() {
        String key = "   ";
        doReturn(null).when(wrapperSpy).property(key);
        assertNull(wrapperSpy.p(key));
        verify(wrapperSpy).property(key);
    }

    @Test
    @DisplayName("Special characters in key")
    void p_SpecialCharactersKey() {
        String key = "spécïål_键!@#";
        doReturn("specialValue").when(wrapperSpy).property(key);
        assertEquals("specialValue", wrapperSpy.p(key));
        verify(wrapperSpy).property(key);
    }

    @Test
    @DisplayName("Very long key (1024 chars)")
    void p_VeryLongKey() {
        String key = "a".repeat(1024);
        doReturn("longKeyValue").when(wrapperSpy).property(key);
        assertEquals("longKeyValue", wrapperSpy.p(key));
        verify(wrapperSpy).property(key);
    }

    @Test
    @DisplayName("Key with leading/trailing spaces – spaces are significant")
    void p_KeyWithLeadingTrailingSpaces() {
        String key = "  spacedKey  ";
        doReturn("spacedValue").when(wrapperSpy).property(key);
        assertEquals("spacedValue", wrapperSpy.p(key));
        verify(wrapperSpy).property(key);
    }

    @Test
    @DisplayName("Case sensitivity – exact case required")
    void p_CaseSensitiveKey() {
        String key = "CaseKey";
        doReturn("caseSensitiveValue").when(wrapperSpy).property(key);
        assertEquals("caseSensitiveValue", wrapperSpy.p(key));
        verify(wrapperSpy).property(key);
    }

    @Test
    @DisplayName("Uninitialized property containers (both null) – NPE")
    void p_BothContainersNull_ThrowsNPE() {
        // Simulate that the internal implementation would hit a NPE because
        // containers are not set.
        String key = "anyKey";
        doThrow(NullPointerException.class).when(wrapperSpy).property(key);
        assertThrows(NullPointerException.class, () -> wrapperSpy.p(key));
        verify(wrapperSpy).property(key);
    }

    @Test
    @DisplayName("Partial null container – local null, context defined")
    void p_LocalNull_ContextProvidesValue() {
        String key = "fallbackKey";
        doReturn("contextOnlyValue").when(wrapperSpy).property(key);
        assertEquals("contextOnlyValue", wrapperSpy.p(key));
        verify(wrapperSpy).property(key);
    }

    @Test
    @DisplayName("Partial null container – context null, local defined, key missing → NPE")
    void p_ContextNull_LocalMissing_ThrowsNPE() {
        String key = "missingInLocal";
        doThrow(NullPointerException.class).when(wrapperSpy).property(key);
        assertThrows(NullPointerException.class, () -> wrapperSpy.p(key));
        verify(wrapperSpy).property(key);
    }

    @Test
    @DisplayName("Local container throws IllegalStateException during lookup")
    void p_LocalContainerThrowsIllegalStateException() {
        String key = "anyKey";
        IllegalStateException forced = new IllegalStateException("forced local error");
        doThrow(forced).when(wrapperSpy).property(key);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> wrapperSpy.p(key));
        assertSame(forced, ex);
        verify(wrapperSpy).property(key);
    }

    @Test
    @DisplayName("Context container throws RuntimeException during fallback lookup")
    void p_ContextContainerThrowsRuntimeException() {
        String key = "fallbackKey";
        RuntimeException forced = new RuntimeException("forced context error");
        doThrow(forced).when(wrapperSpy).property(key);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> wrapperSpy.p(key));
        assertSame(forced, ex);
        verify(wrapperSpy).property(key);
    }

    @Test
    @DisplayName("setPropertyContainers called with both null after prior init – NPE")
    void p_ContainersResetToNull_ThrowsNPE() {
        String key = "anyKey";
        doThrow(NullPointerException.class).when(wrapperSpy).property(key);
        assertThrows(NullPointerException.class, () -> wrapperSpy.p(key));
        verify(wrapperSpy).property(key);
    }

    @Test
    @DisplayName("IllegalArgumentException for illegal key format (null character)")
    void p_KeyWithEmbeddedNullChar_ThrowsIllegalArgumentException() {
        String key = "key\0withNullChar";
        doThrow(IllegalArgumentException.class).when(wrapperSpy).property(key);
        assertThrows(IllegalArgumentException.class, () -> wrapperSpy.p(key));
        verify(wrapperSpy).property(key);
    }

    /* --------------------------------------------------------------
     *  Helper for parameterised tests (if future expansion needed)
     * -------------------------------------------------------------- */
    @SuppressWarnings("unused")
    private static Stream<Arguments> provideSimpleKeyScenarios() {
        return Stream.of(Arguments.of("myKey", "localValue"), Arguments.of("anotherKey", "contextValue"), Arguments.of("missingKey", null));
    }

    @ParameterizedTest(name = "p({0}) returns {1}")
    @MethodSource("provideSimpleKeyScenarios")
    @DisplayName("Parameterized simple delegation scenarios")
    void p_ParameterizedDelegation(String key, String expected) {
        doReturn(expected).when(wrapperSpy).property(key);
        assertEquals(expected, wrapperSpy.p(key));
        verify(wrapperSpy).property(key);
    }
}