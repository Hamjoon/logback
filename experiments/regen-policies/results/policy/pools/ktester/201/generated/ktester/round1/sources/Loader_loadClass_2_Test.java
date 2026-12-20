package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.ClassNotFoundException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Loader_loadClass_2_Test {

    /**
     * Mocked static scope for {@link Loader}
     */
    private MockedStatic<Loader> loaderStaticMock;

    /**
     * Mocked ClassLoader that will be returned by {@code Loader.getTCL()}
     */
    private ClassLoader mockTcl;

    @BeforeEach
    void setupBeforeEach() {
        // Create a static mock that calls real methods by default
        loaderStaticMock = Mockito.mockStatic(Loader.class, Mockito.CALLS_REAL_METHODS);
        mockTcl = mock(ClassLoader.class);
        // By default delegate all static calls to the real implementation,
        // except for getTCL which we control.
        loaderStaticMock.when(Loader::getTCL).thenReturn(mockTcl);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock so that it does not leak into other tests
        loaderStaticMock.close();
    }

    /**
     * Helper to set/reset the private static {@code ignoreTCL} flag.
     */
    private static void setIgnoreTCL(boolean value) throws Exception {
        Field f = Loader.class.getDeclaredField("ignoreTCL");
        f.setAccessible(true);
        f.setBoolean(null, value);
    }

    @Test
    void loadClass_usesThreadContextClassLoaderWhenItSucceeds() throws Exception {
        // GIVEN – a TCL that can load the requested class
        when(mockTcl.loadClass("java.lang.String")).thenReturn((Class) String.class);
        // WHEN
        Class<?> result = Loader.loadClass("java.lang.String");
        // THEN
        assertEquals(String.class, result, "Should return the class loaded by the TCL");
        // Verify that the TCL was indeed consulted
        verify(mockTcl, times(1)).loadClass("java.lang.String");
    }

    @Test
    void loadClass_fallsBackToClassForNameWhenTCLFails() throws Exception {
        // GIVEN – a TCL that throws (simulating security exception, null loader, etc.)
        when(mockTcl.loadClass(anyString())).thenThrow(new RuntimeException("simulated failure"));
        // WHEN
        Class<?> result = Loader.loadClass("java.lang.Integer");
        // THEN
        assertEquals(Integer.class, result, "Should fall back to Class.forName when TCL cannot load the class");
        // Verify that the TCL was consulted exactly once before the fallback
        verify(mockTcl, times(1)).loadClass("java.lang.Integer");
    }

    @Test
    void ignoreTCL_true_directClassForName() throws Exception {
        // GIVEN – flag set to true, bypassing TCL
        setIgnoreTCL(true);
        // No need to stub getTCL; it should never be consulted.
        // WHEN
        Class<?> result = Loader.loadClass("java.lang.String");
        // THEN
        assertEquals(String.class, result, "With ignoreTCL=true, loadClass must call Class.forName directly");
        // Verify that the mocked TCL was never used
        verifyNoInteractions(mockTcl);
        // Reset flag for other tests
        setIgnoreTCL(false);
    }

    @Test
    void ignoreTCL_false_tclLoadsClassSuccessfully() throws Exception {
        // GIVEN – ignoreTCL is false (default) and TCL can load Integer
        when(mockTcl.loadClass("java.lang.Integer")).thenReturn((Class) Integer.class);
        // WHEN
        Class<?> result = Loader.loadClass("java.lang.Integer");
        // THEN
        assertEquals(Integer.class, result);
        verify(mockTcl, times(1)).loadClass("java.lang.Integer");
    }

    @Test
    void ignoreTCL_false_tclIsNull_fallbackToClassForName() throws Exception {
        // GIVEN – getTCL() returns null, causing a NullPointerException inside loadClass
        loaderStaticMock.when(Loader::getTCL).thenReturn(null);
        // WHEN
        Class<?> result = Loader.loadClass("java.util.ArrayList");
        // THEN
        assertEquals(java.util.ArrayList.class, result, "When TCL is null, loadClass should fall back to Class.forName");
    }

    @Test
    void ignoreTCL_false_tclThrowsSecurityException_fallbackToClassForName() throws Exception {
        // GIVEN – TCL throws SecurityException
        when(mockTcl.loadClass(anyString())).thenThrow(new SecurityException("simulated security"));
        // WHEN
        Class<?> result = Loader.loadClass("java.lang.String");
        // THEN
        assertEquals(String.class, result, "SecurityException from TCL must be caught and Class.forName used as fallback");
        verify(mockTcl, times(1)).loadClass("java.lang.String");
    }

    @Test
    void ignoreTCL_false_tclCannotFindClass_fallbackToClassForName() throws Exception {
        // GIVEN – TCL throws ClassNotFoundException for BigDecimal
        when(mockTcl.loadClass("java.math.BigDecimal")).thenThrow(new ClassNotFoundException("not found"));
        // WHEN
        Class<?> result = Loader.loadClass("java.math.BigDecimal");
        // THEN
        assertEquals(java.math.BigDecimal.class, result, "When TCL cannot find the class, loadClass must fall back to Class.forName");
        verify(mockTcl, times(1)).loadClass("java.math.BigDecimal");
    }

//     @Test
//     void ignoreTCL_false_classNotFoundOverall_throwsClassNotFoundException() {
//         // GIVEN – TCL throws ClassNotFoundException and Class.forName also fails
//         when(mockTcl.loadClass("non.existent.FooBar")).thenThrow(new ClassNotFoundException("not on TCL"));
//         // No special stubbing needed for Class.forName – it will naturally throw
//         // WHEN / THEN
//         assertThrows(ClassNotFoundException.class, () -> Loader.loadClass("non.existent.FooBar"), "If both TCL and Class.forName cannot locate the class, the exception must propagate");
//         verify(mockTcl, times(1)).loadClass("non.existent.FooBar");
//     }

    @Test
    void ignoreTCL_true_flagResetAfterTest() throws Exception {
        // GIVEN – set flag to true, verify behavior, then reset
        setIgnoreTCL(true);
        try {
            Class<?> result = Loader.loadClass("java.lang.Boolean");
            assertEquals(Boolean.class, result, "With ignoreTCL=true, class should be loaded via Class.forName");
        } finally {
            // Ensure flag is restored even if assertion fails
            setIgnoreTCL(false);
        }
        // Verify that subsequent call (with flag false) uses TCL again
        when(mockTcl.loadClass("java.lang.Boolean")).thenReturn((Class) Boolean.class);
        Class<?> afterReset = Loader.loadClass("java.lang.Boolean");
        assertEquals(Boolean.class, afterReset);
        verify(mockTcl, times(1)).loadClass("java.lang.Boolean");
    }

    @Test
    void ignoreTCL_true_nullClassName_throwsNullPointerException() throws Exception {
        // GIVEN – flag true and null class name
        setIgnoreTCL(true);
        try {
            // WHEN / THEN
            assertThrows(NullPointerException.class, () -> Loader.loadClass(null), "Class.forName(null) should throw NullPointerException");
        } finally {
            // Reset flag for other tests
            setIgnoreTCL(false);
        }
    }
}