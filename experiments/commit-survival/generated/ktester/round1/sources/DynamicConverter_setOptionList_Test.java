package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.params.provider.Arguments;
// <-- added import
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_setOptionList_Test {

    private TestDynamicConverter converter;

    /**
     * Simple concrete subclass of {@link DynamicConverter} used for testing.
     */
    private static class TestDynamicConverter extends DynamicConverter<String> {

        @Override
        public String convert(String event) {
            // No conversion logic needed for the option‑list tests.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        converter = new TestDynamicConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – not strictly necessary but keeps the pattern clear.
        converter = null;
    }

    /**
     * Supplies test arguments for the {@link #setOptionListVariousScenarios}
     * parameterized test. Each argument contains:
     * <ul>
     *   <li>the list to pass to {@code setOptionList}</li>
     *   <li>a description used in the test name</li>
     *   <li>a verification lambda that receives the converter after the call</li>
     * </ul>
     */
    private static Stream<Arguments> optionListProvider() {
        // 1. Normal mutable list
        List<String> normal = new ArrayList<>(Arrays.asList("first", "second", "third"));
        // 2. Empty list
        List<String> empty = new ArrayList<>();
        // 3. Null list
        List<String> nullList = null;
        // 4. Single element
        List<String> single = new ArrayList<>(Collections.singletonList("onlyOne"));
        // 5. Mutable list that will be mutated after the call
        List<String> mutable = new ArrayList<>(Collections.singletonList("mutable"));
        // 6. Unmodifiable list
        List<String> unmodifiable = Collections.unmodifiableList(new ArrayList<>(Arrays.asList("alpha", "beta")));
        // 7. List with a null element in the middle
        List<String> withNullMiddle = new ArrayList<>(Arrays.asList("first", null, "third"));
        // 8. List whose first element is null
        List<String> leadingNull = new ArrayList<>(Arrays.asList(null, "second"));
        // 9. Duplicate values
        List<String> duplicates = new ArrayList<>(Arrays.asList("dup", "dup"));
        // 10. Large list (0‑999)
        List<String> large = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            large.add(String.valueOf(i));
        }
        return Stream.of(arguments(normal, "normal mutable list", (Consumer<TestDynamicConverter>) c -> {
            assertSame(normal, c.getOptionList());
            assertEquals(3, c.getOptionList().size());
        }), arguments(empty, "empty list", (Consumer<TestDynamicConverter>) c -> {
            assertSame(empty, c.getOptionList());
            assertTrue(c.getOptionList().isEmpty());
            assertNull(c.getFirstOption());
        }), arguments(nullList, "null list", (Consumer<TestDynamicConverter>) c -> {
            assertNull(c.getOptionList());
            assertNull(c.getFirstOption());
        }), arguments(single, "single‑element list", (Consumer<TestDynamicConverter>) c -> {
            assertSame(single, c.getOptionList());
            assertEquals(1, c.getOptionList().size());
            assertEquals("onlyOne", c.getFirstOption());
        }), arguments(mutable, "mutable list that will be mutated later", (Consumer<TestDynamicConverter>) c -> {
            assertSame(mutable, c.getOptionList());
            mutable.add("changed");
            assertEquals(2, c.getOptionList().size(), "Internal list should reflect mutation because no defensive copy is made");
            assertEquals("changed", c.getOptionList().get(1));
        }), arguments(unmodifiable, "unmodifiable list", (Consumer<TestDynamicConverter>) c -> {
            assertSame(unmodifiable, c.getOptionList());
            assertThrows(UnsupportedOperationException.class, () -> c.getOptionList().add("new"));
        }), arguments(withNullMiddle, "list with null element in the middle", (Consumer<TestDynamicConverter>) c -> {
            assertSame(withNullMiddle, c.getOptionList());
            assertEquals(3, c.getOptionList().size());
            assertNull(c.getOptionList().get(1));
            assertEquals("first", c.getFirstOption());
        }), arguments(leadingNull, "list whose first element is null", (Consumer<TestDynamicConverter>) c -> {
            assertSame(leadingNull, c.getOptionList());
            assertEquals(2, c.getOptionList().size());
            assertNull(c.getOptionList().get(0));
            assertNull(c.getFirstOption(), "First option should be null when the first list element is null");
        }), arguments(duplicates, "list containing duplicate values", (Consumer<TestDynamicConverter>) c -> {
            assertSame(duplicates, c.getOptionList());
            assertEquals(2, c.getOptionList().size());
            assertEquals("dup", c.getOptionList().get(0));
            assertEquals("dup", c.getOptionList().get(1));
        }), arguments(large, "large list of size 1000", (Consumer<TestDynamicConverter>) c -> {
            assertSame(large, c.getOptionList());
            assertEquals(1000, c.getOptionList().size());
            assertEquals("0", c.getOptionList().get(0));
            assertEquals("999", c.getOptionList().get(999));
        }));
    }

    @Test
    @DisplayName("setOptionList should store the provided list")
    void setOptionListStoresList() {
        // given
        List<String> options = Arrays.asList("first", "second", "third");
        // when
        converter.setOptionList(options);
        // then
        assertSame(options, converter.getOptionList(), "The option list returned by getOptionList() should be the same instance that was set");
    }

    @Test
    @DisplayName("setOptionList should allow null values")
    void setOptionListAcceptsNull() {
        // when
        converter.setOptionList(null);
        // then
        assertNull(converter.getOptionList(), "The option list should be null after setting a null value");
    }

    @Test
    @DisplayName("setOptionList should affect getFirstOption accordingly")
    void setOptionListUpdatesFirstOption() {
        // given
        List<String> options = Arrays.asList("alpha", "beta");
        // when
        converter.setOptionList(options);
        // then
        assertEquals("alpha", converter.getFirstOption(), "getFirstOption() should return the first element of the list supplied to setOptionList()");
    }

    @Test
    @DisplayName("setOptionList with empty list results in null from getFirstOption")
    void setOptionListEmptyList() {
        // given
        List<String> empty = List.of();
        // when
        converter.setOptionList(empty);
        // then
        assertNull(converter.getFirstOption(), "When the option list is empty, getFirstOption() should return null");
    }

    @ParameterizedTest(name = "setOptionList with {1}")
    @MethodSource("optionListProvider")
    @DisplayName("setOptionList various scenarios")
    void setOptionListVariousScenarios(List<String> optionList, String description, Consumer<TestDynamicConverter> verifier) {
        // when
        converter.setOptionList(optionList);
        // then
        verifier.accept(converter);
    }

    @Test
    @DisplayName("Second call to setOptionList replaces previous list")
    void secondCallReplacesPreviousList() {
        List<String> first = new ArrayList<>(Collections.singletonList("old"));
        List<String> second = new ArrayList<>(Arrays.asList("new", "replacement"));
        // first call
        converter.setOptionList(first);
        assertSame(first, converter.getOptionList());
        // second call
        converter.setOptionList(second);
        assertSame(second, converter.getOptionList(), "The second call should replace the previously stored list");
        assertEquals(2, converter.getOptionList().size());
        assertEquals("new", converter.getFirstOption());
    }

    @Test
    @DisplayName("Clearing the original mutable list after setOptionList is reflected")
    void clearingOriginalListReflectsInsideConverter() {
        List<String> original = new ArrayList<>(Collections.singletonList("toBeCleared"));
        converter.setOptionList(original);
        assertEquals(1, converter.getOptionList().size());
        // Mutate the original list after it has been set
        original.clear();
        assertTrue(converter.getOptionList().isEmpty(), "Because the converter stores the reference, clearing the original list should result in an empty internal list");
    }

    @Test
    @DisplayName("Custom List implementation is stored unchanged")
    void customListImplementationIsStored() {
        // Anonymous custom list extending AbstractList
        List<String> customList = new AbstractList<>() {

            private final List<String> backing = new ArrayList<>(Arrays.asList("c1", "c2"));

            @Override
            public String get(int index) {
                return backing.get(index);
            }

            @Override
            public int size() {
                return backing.size();
            }

            // Custom behaviour not present in a normal List
            private String customListMethod() {
                // <-- made private to satisfy anonymous class rules
                return "custom";
            }
        };
        converter.setOptionList(customList);
        // Verify the exact same instance is returned
        assertSame(customList, converter.getOptionList(), "The custom list instance should be stored without conversion");
        // Cast back to the anonymous type to call the custom method
        @SuppressWarnings("unchecked")
        List<String> retrieved = converter.getOptionList();
        assertEquals("c1", retrieved.get(0));
        assertEquals("c2", retrieved.get(1));
        // Use reflection to invoke the custom method (since the compile‑time type is List)
        try {
            var method = retrieved.getClass().getDeclaredMethod("customListMethod");
            method.setAccessible(true);
            Object result = method.invoke(retrieved);
            assertEquals("custom", result);
        } catch (Exception e) {
            fail("Custom method should be invokable via reflection", e);
        }
    }
}
