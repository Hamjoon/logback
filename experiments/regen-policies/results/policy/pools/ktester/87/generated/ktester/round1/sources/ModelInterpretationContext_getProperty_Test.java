package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.util.VariableSubstitutionsHelper;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getProperty_Test {

    @Mock
    Context // Mockito will create a mock Context
    mockContext;

    ModelInterpretationContext mic;

    @Mock
    VariableSubstitutionsHelper // mock the helper that actually resolves properties
    mockHelper;

    @BeforeEach
    void setupBeforeEach()throws Exception {
        // create a fresh instance for every test
        mic = new ModelInterpretationContext(mockContext);
        // by default inject the mocked helper – individual tests can override this
        setHelper(mockHelper);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the test tidy
        mic = null;
    }

    /**
     * Helper to inject a {@link VariableSubstitutionsHelper} (or {@code null})
     * into the {@code ModelInterpretationContext} via reflection.
     */
    private void setHelper(VariableSubstitutionsHelper helper) throws Exception {
        Field f = ModelInterpretationContext.class.getDeclaredField("variableSubstitutionsHelper");
        f.setAccessible(true);
        f.set(mic, helper);
    }

    @Test
    void getProperty_returnsValueWhenKeyExists() {
        // given
        String key = "app.name";
        String expected = "MyApp";
        when(mockHelper.getProperty(key)).thenReturn(expected);
        // when
        String actual = mic.getProperty(key);
        // then
        assertEquals(expected, actual, "getProperty should forward the call to VariableSubstitutionsHelper and return its value");
        verify(mockHelper, times(1)).getProperty(key);
    }

    @Test
    void getProperty_returnsNullWhenKeyDoesNotExist() {
        // given
        String key = "non.existent";
        when(mockHelper.getProperty(key)).thenReturn(null);
        // when
        String actual = mic.getProperty(key);
        // then
        assertNull(actual, "getProperty should return null when the helper returns null");
        verify(mockHelper, times(1)).getProperty(key);
    }

    @Test
    void getProperty_returnsNullWhenKeyIsNull() {
        // given
        when(mockHelper.getProperty(null)).thenReturn(null);
        // when
        String actual = mic.getProperty(null);
        // then
        assertNull(actual, "getProperty should return null for a null key when the helper returns null");
        verify(mockHelper, times(1)).getProperty(null);
    }

    /* --------------------------------------------------------------
     *  Error handling – helper not initialised (null)
     * -------------------------------------------------------------- */
    @Test
    void getProperty_throwsNullPointerExceptionWhenHelperIsNull() throws Exception {
        // given: explicitly set the helper field to null
        setHelper(null);
        String anyKey = "any.key";
        // when / then
        assertThrows(NullPointerException.class, () -> mic.getProperty(anyKey), "When variableSubstitutionsHelper is null, getProperty should throw NPE");
    }

    /* --------------------------------------------------------------
     *  Exception propagation – IllegalArgumentException from helper
     * -------------------------------------------------------------- */
    @Test
    void getProperty_propagatesIllegalArgumentException() {
        // given
        String badKey = "invalid key with spaces";
        when(mockHelper.getProperty(badKey)).thenThrow(new IllegalArgumentException("illegal key"));
        // when / then
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> mic.getProperty(badKey), "IllegalArgumentException from the helper must propagate unchanged");
        assertEquals("illegal key", thrown.getMessage());
        verify(mockHelper, times(1)).getProperty(badKey);
    }

    /* --------------------------------------------------------------
     *  Exception propagation – IllegalStateException from helper
     * -------------------------------------------------------------- */
    @Test
    void getProperty_propagatesIllegalStateException() {
        // given
        String anyKey = "any.key";
        when(mockHelper.getProperty(anyKey)).thenThrow(new IllegalStateException("internal failure"));
        // when / then
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> mic.getProperty(anyKey), "IllegalStateException from the helper must propagate unchanged");
        assertEquals("internal failure", thrown.getMessage());
        verify(mockHelper, times(1)).getProperty(anyKey);
    }

    /* --------------------------------------------------------------
     *  Error handling – helper throws NullPointerException for null key
     * -------------------------------------------------------------- */
    @Test
    void getProperty_propagatesNullPointerExceptionFromHelper() {
        // given
        when(mockHelper.getProperty(null)).thenThrow(new NullPointerException("null key not allowed"));
        // when / then
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> mic.getProperty(null), "NullPointerException thrown by the helper should propagate");
        assertEquals("null key not allowed", thrown.getMessage());
        verify(mockHelper, times(1)).getProperty(null);
    }
}