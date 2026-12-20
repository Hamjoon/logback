package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.hook.ShutdownHook;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ContextUtil_addGroovyPackages_Test {

    @Mock
    private Context // mock of the Context dependency
    mockContext;

    // spy on the class under test
    private ContextUtil contextUtilSpy;

    // for closing MockitoAnnotations if needed
    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks (handled by @ExtendWith(MockitoExtension.class) but kept for completeness)
        mocks = MockitoAnnotations.openMocks(this);
        // Create a real ContextUtil instance with the mocked Context and then spy on it.
        ContextUtil realInstance = new ContextUtil(mockContext);
        contextUtilSpy = spy(realInstance);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release Mockito resources.
        if (mocks != null) {
            mocks.close();
        }
        // Nullify fields to help GC and avoid accidental reuse.
        contextUtilSpy = null;
        mockContext = null;
    }

    /**
     * Supplies the test data for {@link #addGroovyPackages_variousScenarios}.
     *
     * @return a stream of arguments: description, input list, expected outcome
     */
    private static Stream<Arguments> provideAddGroovyPackagesCases() {
        // Helper to create a mutable ArrayList from varargs.
        java.util.function.Function<String[], List<String>> mutableList = arr -> new ArrayList<>(Arrays.asList(arr));
        return Stream.of(// 1. null list → NullPointerException
        Arguments.of("Passing a null list should cause NullPointerException", null, NullPointerException.class), // 2. empty mutable list → adds Groovy package
        Arguments.of("Empty mutable list should receive the Groovy runtime package", new ArrayList<>(), List.of(ContextUtil.GROOVY_RUNTIME_PACKAGE)), // 3. list without Groovy package → package appended
        Arguments.of("List without Groovy package should have it appended", mutableList.apply(new String[] { "com.example.foo" }), List.of("com.example.foo", ContextUtil.GROOVY_RUNTIME_PACKAGE)), // 4. list already containing Groovy package → unchanged
        Arguments.of("List already containing Groovy package should stay unchanged", mutableList.apply(new String[] { ContextUtil.GROOVY_RUNTIME_PACKAGE }), List.of(ContextUtil.GROOVY_RUNTIME_PACKAGE)), // 5. list with several unrelated entries → package appended
        Arguments.of("List with several unrelated entries should receive Groovy package at the end", mutableList.apply(new String[] { "a", "b", "c" }), List.of("a", "b", "c", ContextUtil.GROOVY_RUNTIME_PACKAGE)), // 6. unmodifiable list → UnsupportedOperationException
        Arguments.of("Unmodifiable list should cause UnsupportedOperationException", Collections.unmodifiableList(new ArrayList<>()), UnsupportedOperationException.class), // 7. list containing a null element → package appended after null
        Arguments.of("Mutable list with a null element should have Groovy package appended", mutableList.apply(new String[] { "a", null }), List.of("a", null, ContextUtil.GROOVY_RUNTIME_PACKAGE)), // 8. list with null then Groovy package → unchanged
        Arguments.of("List already containing Groovy package after a null should stay unchanged", mutableList.apply(new String[] { null, ContextUtil.GROOVY_RUNTIME_PACKAGE }), List.of(null, ContextUtil.GROOVY_RUNTIME_PACKAGE)), // 9. fixed‑size list from Arrays.asList → UnsupportedOperationException
        Arguments.of("Fixed‑size list from Arrays.asList should cause UnsupportedOperationException", Arrays.asList("x", "y"), UnsupportedOperationException.class), // 10. synchronized empty list → behaves like normal mutable list
        Arguments.of("Synchronized empty list should accept the Groovy runtime package", Collections.synchronizedList(new ArrayList<>()), List.of(ContextUtil.GROOVY_RUNTIME_PACKAGE)), // 11. Groovy package already at beginning followed by other elements → unchanged
        Arguments.of("List with Groovy package at the beginning should stay unchanged", mutableList.apply(new String[] { ContextUtil.GROOVY_RUNTIME_PACKAGE, "foo" }), List.of(ContextUtil.GROOVY_RUNTIME_PACKAGE, "foo")), // 12. duplicate non‑Groovy entries → Groovy package appended as a new element
        Arguments.of("List with duplicate non‑Groovy entries should still receive Groovy package appended", mutableList.apply(new String[] { "a", "a" }), List.of("a", "a", ContextUtil.GROOVY_RUNTIME_PACKAGE)));
    }

    @Test
    void addGroovyPackages_delegatesToAddFrameworkPackageWithGroovyRuntimePackage() {
        // GIVEN: an empty list that will receive framework packages
        List<String> frameworkPackages = new ArrayList<>();
        // WHEN: the method under test is invoked
        contextUtilSpy.addGroovyPackages(frameworkPackages);
        // THEN: verify that addFrameworkPackage was called exactly once with the expected arguments
        verify(contextUtilSpy, times(1)).addFrameworkPackage(frameworkPackages, ContextUtil.GROOVY_RUNTIME_PACKAGE);
    }

    /**
     * Parameterised test covering the exhaustive set of scenarios described in the
     * JSON test case specification.
     *
     * @param description a short description of the scenario (used as test name)
     * @param input       the list supplied to {@code addGroovyPackages}
     * @param expected    either the expected list after the call or the exception class that should be thrown
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideAddGroovyPackagesCases")
    void addGroovyPackages_variousScenarios(String description, List<String> input, Object expected) {
        if (expected instanceof Class) {
            // Expected an exception to be thrown.
            Class<? extends Throwable> exceptionClass = (Class<? extends Throwable>) expected;
            assertThrows(exceptionClass, () -> contextUtilSpy.addGroovyPackages(input), "Expected exception for case: " + description);
        } else {
            // Expected a successful modification of the list.
            @SuppressWarnings("unchecked")
            List<String> expectedList = (List<String>) expected;
            contextUtilSpy.addGroovyPackages(input);
            assertEquals(expectedList, input, "List contents differ for case: " + description);
        }
    }
}
