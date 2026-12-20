package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContextUtil_addGroovyPackages_Test {

    @Mock
    Context // mock for the Context dependency
    mockContext;

    // real instance
    ContextUtil contextUtil;

    // spy to verify internal method call
    ContextUtil spyContextUtil;

    /**
     * A list that throws a {@link RuntimeException} from its {@code add}
     * method. Used to verify that {@code addGroovyPackages} does not swallow
     * unexpected runtime exceptions.
     */
    private static class ThrowingList<E> extends ArrayList<E> {

        @Override
        public boolean add(E e) {
            throw new RuntimeException("Intentional add failure");
        }
    }

    /**
     * A list that throws an {@link IllegalStateException} from its
     * {@code contains} method. This mimics a list that fails while checking
     * for duplicate entries.
     */
    private static class ThrowingContainsList<E> extends ArrayList<E> {

        @Override
        public boolean contains(Object o) {
            throw new IllegalStateException("Intentional contains failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real ContextUtil with the mocked Context
        contextUtil = new ContextUtil(mockContext);
        // Spy on the real instance to intercept the protected call to addFrameworkPackage
        spyContextUtil = Mockito.spy(contextUtil);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid interference between tests
        clearInvocations(mockContext, spyContextUtil);
    }

    /**
     * Supplies mutable list instances together with the expected content
     * after {@code addGroovyPackages} has been invoked.
     */
    private static Stream<Arguments> mutableListProvider() {
        return Stream.of(// empty list -> only groovy package
        Arguments.of(new ArrayList<String>(), List.of(ContextUtil.GROOVY_RUNTIME_PACKAGE), "empty mutable list"), // list with other packages -> groovy appended
        Arguments.of(new ArrayList<>(List.of("com.example.app", "org.other")), List.of("com.example.app", "org.other", ContextUtil.GROOVY_RUNTIME_PACKAGE), "list with other packages"), // list already containing groovy + another entry -> unchanged
        Arguments.of(new ArrayList<>(List.of(ContextUtil.GROOVY_RUNTIME_PACKAGE, "com.example")), List.of(ContextUtil.GROOVY_RUNTIME_PACKAGE, "com.example"), "list already contains groovy and another entry"), // list with null elements -> groovy appended after nulls
        Arguments.of(new ArrayList<>(Arrays.asList(null, null)), Arrays.asList(null, null, ContextUtil.GROOVY_RUNTIME_PACKAGE), "list with multiple nulls"), // synchronized list -> behaves like normal mutable list
        Arguments.of(Collections.synchronizedList(new ArrayList<>(List.of("a"))), List.of("a", ContextUtil.GROOVY_RUNTIME_PACKAGE), "synchronized mutable list"));
    }

    /**
     * Supplies list instances that are immutable or have a fixed size,
     * expecting {@link UnsupportedOperationException}.
     */
    private static Stream<Arguments> unsupportedOperationProvider() {
        return Stream.of(Arguments.of(Collections.unmodifiableList(new ArrayList<>()), "unmodifiable empty list"), Arguments.of(Arrays.asList("com.foo"), "fixed‑size list from Arrays.asList"));
    }

    /**
     * Supplies custom list implementations that deliberately throw
     * exceptions from specific methods.
     */
    private static Stream<Arguments> customExceptionProvider() {
        return Stream.of(Arguments.of(new ThrowingList<>(), RuntimeException.class, "custom list whose add throws RuntimeException"), Arguments.of(new ThrowingContainsList<>(), IllegalStateException.class, "custom list whose contains throws IllegalStateException"));
    }

    @Test
    void addGroovyPackages_delegatesToAddFrameworkPackage_withGroovyRuntimePackage() {
        // GIVEN
        List<String> frameworkPackages = new ArrayList<>();
        // WHEN
        spyContextUtil.addGroovyPackages(frameworkPackages);
        // THEN
        verify(spyContextUtil, times(1)).addFrameworkPackage(frameworkPackages, ContextUtil.GROOVY_RUNTIME_PACKAGE);
    }

    @Test
    void addGroovyPackages_doesNotModifyListWhenAlreadyContainsGroovyPackage() {
        // GIVEN
        List<String> frameworkPackages = new ArrayList<>();
        frameworkPackages.add(ContextUtil.GROOVY_RUNTIME_PACKAGE);
        // WHEN
        spyContextUtil.addGroovyPackages(frameworkPackages);
        // THEN
        assertEquals(1, frameworkPackages.size(), "The list should not have duplicate Groovy runtime package entries");
        assertEquals(ContextUtil.GROOVY_RUNTIME_PACKAGE, frameworkPackages.get(0));
        verify(spyContextUtil, times(1)).addFrameworkPackage(frameworkPackages, ContextUtil.GROOVY_RUNTIME_PACKAGE);
    }

    @Test
    void addGroovyPackages_throwsNullPointerException_whenListIsNull() {
        // GIVEN
        List<String> nullList = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> spyContextUtil.addGroovyPackages(nullList));
        verify(spyContextUtil, never()).addFrameworkPackage(any(), anyString());
    }

    @ParameterizedTest(name = "addGroovyPackages should produce expected list for {2}")
    @MethodSource("mutableListProvider")
    void addGroovyPackages_mutableLists_modifyAsExpected(List<String> input, List<String> expected, String description) {
        // WHEN
        contextUtil.addGroovyPackages(input);
        // THEN
        assertEquals(expected, input, "Unexpected list content for case: " + description);
    }

    @ParameterizedTest(name = "addGroovyPackages should throw UnsupportedOperationException for {1}")
    @MethodSource("unsupportedOperationProvider")
    void addGroovyPackages_unsupportedOperationException(List<String> input, String description) {
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> contextUtil.addGroovyPackages(input), "Expected UnsupportedOperationException for: " + description);
    }

    @ParameterizedTest(name = "addGroovyPackages should propagate {1} from custom list ({2})")
    @MethodSource("customExceptionProvider")
    void addGroovyPackages_customListExceptions(List<String> input, Class<? extends Throwable> expectedException, String description) {
        // WHEN / THEN
        assertThrows(expectedException, () -> contextUtil.addGroovyPackages(input), "Exception should propagate for: " + description);
    }

    @Test
    void addGroovyPackages_checkedListThrowsClassCastException() {
        // A checked list enforces the runtime type; adding a String to a
        // List<Integer> wrapped as a checked List<String> triggers ClassCastException.
        @SuppressWarnings("unchecked")
        List // raw list to bypass generic mismatch
        raw = new ArrayList<Integer>();
        List<String> checked = Collections.checkedList(raw, String.class);
        assertThrows(ClassCastException.class, () -> contextUtil.addGroovyPackages(checked), "Adding Groovy package to a checked list with incompatible element type should fail");
    }
}
