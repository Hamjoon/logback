package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DefineModel_setScopeStr_Test {

    private DefineModel defineModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        defineModel = new DefineModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests
        defineModel = null;
    }

    @Test
    void setScopeStr_assignsGivenValue() {
        // given
        String expected = "myScope";
        // when
        defineModel.setScopeStr(expected);
        // then
        assertEquals(expected, defineModel.getScopeStr(), "The scopeStr should be set to the value provided to setScopeStr");
    }

    @Test
    void setScopeStr_allowsNullValue() {
        // given
        String expected = null;
        // when
        defineModel.setScopeStr(expected);
        // then
        assertNull(defineModel.getScopeStr(), "The scopeStr should be null after setting a null value");
    }

    /**
     * Parameterized test that mirrors the JSON test case group
     * {@code setScopeStr_NormalString}.
     *
     * <p>Each CSV entry represents a distinct input value for {@code scopeStr}.
     * The expectation is that {@link DefineModel#getScopeStr()} returns exactly
     * the same string that was set.</p>
     */
    @ParameterizedTest(name = "setScopeStr_NormalString – scopeStr=''{0}''")
    @CsvSource({ // JSON case: {"parameter":"scopeStr","value":"\"application\""}
    "'application'" })
    void setScopeStr_NormalString(String scopeStr) {
        // when
        defineModel.setScopeStr(scopeStr);
        // then
        assertEquals(scopeStr, defineModel.getScopeStr(), "The getter should return the same string that was set via setScopeStr");
    }
}
