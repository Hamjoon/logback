package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class ContextUtil_addFrameworkPackage_Test {

    @Mock
    private Context // dependency required by ContextUtil constructor
    mockContext;

    private ContextUtil contextUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with the mocked Context.
        contextUtil = new ContextUtil(mockContext);
    }

    /**
     * Provides arguments for the normal add / no‑add scenarios where the list
     * is mutable and non‑null.
     */
    private static Stream<Arguments> provideNormalScenarios() {
        return Stream.of(// package not present -> should be added
        Arguments.of(new ArrayList<>(List.of("org.example")), "org.test", List.of("org.example", "org.test")), // package already present -> list unchanged
        Arguments.of(new ArrayList<>(List.of("org.example")), "org.example", List.of("org.example")));
    }

    @Test
    void addFrameworkPackage_AddsWhenPackageIsAbsent() {
        // given
        List<String> frameworkPackages = new ArrayList<>();
        String newPackage = "com.example.newpkg";
        // when
        contextUtil.addFrameworkPackage(frameworkPackages, newPackage);
        // then
        assertEquals(1, frameworkPackages.size(), "The list should contain exactly one element after adding a new package.");
        assertTrue(frameworkPackages.contains(newPackage), "The newly added package should be present in the list.");
    }

    @Test
    void addFrameworkPackage_DoesNotAddWhenPackageAlreadyPresent() {
        // given
        List<String> frameworkPackages = new ArrayList<>();
        String existingPackage = "com.example.existing";
        // pre‑populate the list
        frameworkPackages.add(existingPackage);
        // when
        contextUtil.addFrameworkPackage(frameworkPackages, existingPackage);
        // then
        assertEquals(1, frameworkPackages.size(), "The list size should remain unchanged when the package is already present.");
        assertEquals(existingPackage, frameworkPackages.get(0), "The original package should remain unchanged.");
    }

    @ParameterizedTest(name = "[{index}] addFrameworkPackage({0}, \"{1}\")")
    @MethodSource("provideNormalScenarios")
    void addFrameworkPackage_ParameterizedNormalScenarios(List<String> initialList, String packageName, List<String> expectedList) {
        // when
        contextUtil.addFrameworkPackage(initialList, packageName);
        // then
        assertEquals(expectedList, initialList, "The resulting list does not match the expected state.");
    }

    /**
     * Scenario: the supplied list reference is {@code null}.
     * Expected: a {@link NullPointerException} because the method invokes
     * {@code frameworkPackages.contains(...)} without a null‑check.
     */
    @Test
    void addFrameworkPackage_NullList_ThrowsNullPointerException() {
        // given
        List<String> nullList = null;
        String pkg = "org.foo";
        // when / then
        assertThrows(NullPointerException.class, () -> contextUtil.addFrameworkPackage(nullList, pkg), "Calling addFrameworkPackage with a null list should throw NPE.");
    }

    /**
     * Scenario: {@code packageName} is {@code null} and the list does not already contain {@code null}.
     * Expected: {@code null} is added to the list.
     */
    @Test
    void addFrameworkPackage_NullPackage_AddsNullWhenAbsent() {
        // given
        List<String> frameworkPackages = new ArrayList<>();
        // when
        contextUtil.addFrameworkPackage(frameworkPackages, null);
        // then
        assertEquals(1, frameworkPackages.size(), "List should contain exactly one element after adding null.");
        assertNull(frameworkPackages.get(0), "The element added should be null.");
    }

    /**
     * Scenario: both the list already contains {@code null} and {@code packageName} is {@code null}.
     * Expected: the list remains unchanged (no duplicate null).
     */
    @Test
    void addFrameworkPackage_NullPackage_NoAddWhenNullAlreadyPresent() {
        // given
        List<String> frameworkPackages = new ArrayList<>(Collections.singletonList(null));
        // when
        contextUtil.addFrameworkPackage(frameworkPackages, null);
        // then
        assertEquals(1, frameworkPackages.size(), "List size should remain 1 because null is already present.");
        assertNull(frameworkPackages.get(0), "The existing null element should remain unchanged.");
    }

    /**
     * Scenario: an unmodifiable list is supplied. Adding a new element should
     * trigger {@link UnsupportedOperationException}.
     */
    @Test
    void addFrameworkPackage_UnmodifiableList_ThrowsUnsupportedOperationException() {
        // given
        List<String> unmodifiable = Collections.unmodifiableList(new ArrayList<>());
        String newPkg = "org.new";
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> contextUtil.addFrameworkPackage(unmodifiable, newPkg), "Adding to an unmodifiable list should throw UnsupportedOperationException.");
    }
}
