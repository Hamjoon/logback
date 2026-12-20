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

    // Mocked dependency required by ContextUtil's constructor
    @Mock
    private Context mockContext;

    // Instance under test
    private ContextUtil contextUtil;

    private static class ExceptionOnAddList extends AbstractList<String> {

        private final List<String> delegate = new ArrayList<>();

        @Override
        public String get(int index) {
            return delegate.get(index);
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean add(String s) {
            throw new RuntimeException("add() forced failure");
        }

        @Override
        public boolean contains(Object o) {
            return delegate.contains(o);
        }
    }

    private static class IllegalArgumentOnAddList extends AbstractList<String> {

        private final List<String> delegate = new ArrayList<>();

        @Override
        public String get(int index) {
            return delegate.get(index);
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean add(String s) {
            throw new IllegalArgumentException("add() forced IllegalArgumentException");
        }

        @Override
        public boolean contains(Object o) {
            return delegate.contains(o);
        }
    }

    private static class ExceptionOnContainsList extends AbstractList<String> {

        private final List<String> delegate = new ArrayList<>();

        @Override
        public String get(int index) {
            return delegate.get(index);
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean contains(Object o) {
            throw new RuntimeException("contains() forced failure");
        }

        @Override
        public boolean add(String s) {
            delegate.add(s);
            return true;
        }
    }

    private static class ExceptionOnContainsNullList extends AbstractList<String> {

        private final List<String> delegate = new ArrayList<>();

        @Override
        public String get(int index) {
            return delegate.get(index);
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean contains(Object o) {
            if (o == null) {
                throw new NullPointerException("contains(null) forced NPE");
            }
            return delegate.contains(o);
        }

        @Override
        public boolean add(String s) {
            delegate.add(s);
            return true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with the mocked Context
        contextUtil = new ContextUtil(mockContext);
    }

    /**
     * Creates a mutable {@code List<String>} from the supplied elements.
     * The var‑args are typed as {@code Object} so that callers can pass
     * {@code null} values without a compilation warning.
     */
    private static List<String> list(Object... elements) {
        List<String> result = new ArrayList<>(elements.length);
        for (Object e : elements) {
            @SuppressWarnings("unchecked")
            String // may be null – that's fine
            s = (String) e;
            result.add(s);
        }
        return result;
    }

    /**
     * Provides a stream of arguments for the parameterised test
     * {@link #addFrameworkPackage_normalBehaviour(List, String, List)}.
     */
    private static Stream<Arguments> provideNormalCases() {
        // Build a very long package name (5 000 characters)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            sb.append('a');
        }
        String longPackage = sb.toString();
        return Stream.of(Arguments.of(list("com.example"), "org.test", list("com.example", "org.test")), Arguments.of(list("org.test"), "org.test", list("org.test")), Arguments.of(list(), "com.acme", list("com.acme")), Arguments.of(list("a", "b", "c"), "d", list("a", "b", "c", "d")), Arguments.of(list(), null, list((Object) null)), Arguments.of(list((Object) null), null, list((Object) null)), Arguments.of(list("x"), null, list("x", (Object) null)), Arguments.of(list("x", (Object) null), null, list("x", (Object) null)), Arguments.of(list("a", "a"), "a", list("a", "a")), Arguments.of(list("a"), "", list("a", "")), Arguments.of(list("a"), " A ", list("a", " A ")), Arguments.of(list("org.test"), "ORG.TEST", list("org.test", "ORG.TEST")), Arguments.of(list(), longPackage, list(longPackage)));
    }

    @Test
    void shouldAddPackageWhenNotPresent() {
        // given
        List<String> frameworkPackages = new ArrayList<>();
        String newPackage = "com.example.newpkg";
        // when
        contextUtil.addFrameworkPackage(frameworkPackages, newPackage);
        // then
        assertEquals(1, frameworkPackages.size(), "Framework packages list should contain exactly one element after addition");
        assertTrue(frameworkPackages.contains(newPackage), "Framework packages list should contain the newly added package");
    }

    @Test
    void shouldNotAddPackageWhenAlreadyPresent() {
        // given
        List<String> frameworkPackages = new ArrayList<>();
        String existingPackage = "com.example.existingpkg";
        // pre‑populate list
        frameworkPackages.add(existingPackage);
        // when
        contextUtil.addFrameworkPackage(frameworkPackages, existingPackage);
        // then
        assertEquals(1, frameworkPackages.size(), "Framework packages list size should remain unchanged when package already exists");
        assertTrue(frameworkPackages.contains(existingPackage), "Framework packages list should still contain the existing package");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideNormalCases")
    void addFrameworkPackage_normalBehaviour(List<String> initial, String packageName, List<String> expected) {
        List<String> frameworkPackages = new ArrayList<>(initial);
        contextUtil.addFrameworkPackage(frameworkPackages, packageName);
        assertEquals(expected, frameworkPackages);
    }

    @Test
    void addFrameworkPackage_nullList_throwsNPE() {
        List<String> frameworkPackages = null;
        assertThrows(NullPointerException.class, () -> contextUtil.addFrameworkPackage(frameworkPackages, "org.test"));
    }

    @Test
    void addFrameworkPackage_unmodifiableList_throwsUnsupportedOperationException() {
        List<String> frameworkPackages = Collections.unmodifiableList(new ArrayList<>());
        assertThrows(UnsupportedOperationException.class, () -> contextUtil.addFrameworkPackage(frameworkPackages, "new.pkg"));
    }

    @Test
    void addFrameworkPackage_listThrowsDuringAdd_throwsRuntimeException() {
        List<String> frameworkPackages = new ExceptionOnAddList();
        assertThrows(RuntimeException.class, () -> contextUtil.addFrameworkPackage(frameworkPackages, "y"));
    }

    @Test
    void addFrameworkPackage_listThrowsIllegalArgumentOnAdd_throwsIllegalArgumentException() {
        List<String> frameworkPackages = new IllegalArgumentOnAddList();
        assertThrows(IllegalArgumentException.class, () -> contextUtil.addFrameworkPackage(frameworkPackages, "new.pkg"));
    }

    @Test
    void addFrameworkPackage_listThrowsDuringContains_throwsRuntimeException() {
        List<String> frameworkPackages = new ExceptionOnContainsList();
        assertThrows(RuntimeException.class, () -> contextUtil.addFrameworkPackage(frameworkPackages, "org.test"));
    }

    @Test
    void addFrameworkPackage_listThrowsDuringContainsNull_throwsNullPointerException() {
        List<String> frameworkPackages = new ExceptionOnContainsNullList();
        assertThrows(NullPointerException.class, () -> contextUtil.addFrameworkPackage(frameworkPackages, null));
    }
}
