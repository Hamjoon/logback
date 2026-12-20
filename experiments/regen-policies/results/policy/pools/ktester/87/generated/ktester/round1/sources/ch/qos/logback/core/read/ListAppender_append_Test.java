import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ListAppender_append_Test {

    /**
     * Instance under test – a fresh appender for each test method.
     */
//     private ListAppender<String> appender;

    /**
     * Holds a reference to the internal list for convenience.
     */
    private List<String> internalList;

    /**
     * Simple POJO used only for the custom‑object test case.
     */
    static class CustomObj {

        private final String id;

        CustomObj(String id) {
            this.id = id;
        }

        public String getId() {
            return id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof ListAppender_append_Test.CustomObj))
                return false;
            ListAppender_append_Test.CustomObj that = (ListAppender_append_Test.CustomObj) o;
            return Objects.equals(id, that.id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public String toString() {
            return "CustomObj{id='" + id + "'}";
        }
    }

    /**
     * Group: appendWithDifferentTypes
     * Demonstrates that the generic type works with non‑String objects.
     */
    @Nested
    class AppendWithDifferentTypes {

        /**
         * Appends an {@link Integer} and checks that it is stored correctly.
         */
//         @Test
//         void appendInteger() {
//             // Create a ListAppender specialized for Integer.
//             ListAppender<Integer> intAppender = new ListAppender<>();
//             Integer value = 123;
//             // when
//             intAppender.append(value);
//             // then
//             List<Integer> list = intAppender.list;
//             assertEquals(1, list.size(), "List size should be 1 after appending an Integer.");
//             assertEquals(value, list.get(0), "Stored Integer must equal the appended value.");
//         }

        /**
         * Appends a user‑defined object and verifies storage.
         */
//         @Test
//         void appendCustomObject() {
//             // Create a ListAppender for the custom type.
//             ListAppender<CustomObj> objAppender = new ListAppender<>();
//             CustomObj obj = new CustomObj("id");
//             // when
//             objAppender.append(obj);
//             // then
//             List<CustomObj> list = objAppender.list;
//             assertEquals(1, list.size(), "List size should be 1 after appending a CustomObj.");
//             assertSame(obj, list.get(0), "The stored object must be the exact instance appended.");
//         }

        /**
         * Simple POJO used only for the custom‑object test case.
         */
        static class CustomObj {

            private final String id;

            CustomObj(String id) {
                this.id = id;
            }

            public String getId() {
                return id;
            }

            @Override
            public boolean equals(Object o) {
                if (this == o)
                    return true;
                if (!(o instanceof CustomObj))
                    return false;
                CustomObj that = (CustomObj) o;
                return Objects.equals(id, that.id);
            }

            @Override
            public int hashCode() {
                return Objects.hash(id);
            }

            @Override
            public String toString() {
                return "CustomObj{id='" + id + "'}";
            }
        }
    }

    /**
     * Simple POJO used only for the custom‑object test case.
     */
//     static class CustomObj {

        private final String id;

        CustomObj(String id) {
            this.id = id;
        }

        public String getId() {
            return id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomObj))
                return false;
            CustomObj that = (CustomObj) o;
            return Objects.equals(id, that.id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public String toString() {
            return "CustomObj{id='" + id + "'}";
        }
    }

    /**
     * Simple POJO used only for the custom‑object test case.
     */
//     static class CustomObj {

        private final String id;

        CustomObj(String id) {
            this.id = id;
        }

        public String getId() {
            return id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomObj))
                return false;
            CustomObj that = (CustomObj) o;
            return Objects.equals(id, that.id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public String toString() {
            return "CustomObj{id='" + id + "'}";
        }
    }

    /**
     * Simple POJO used only for the custom‑object test case.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Create a new appender before each test to avoid cross‑test contamination.
//         appender = new ListAppender<>();
        // direct access – the field is public.
        internalList = appender.list;
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the list is cleared so that a failing test does not affect the next one.
        internalList.clear();
    }

    private static Stream<Arguments> provideAppendAddsElement() {
        return Stream.of(Arguments.of("sampleString"));
    }

    @Test
    void shouldAddElementToListWhenAppendIsCalled() {
        // given
        String expected = "test-event";
        // when
        appender.append(expected);
        // then
        assertEquals(1, internalList.size(), "The internal list should contain exactly one element after append.");
        assertSame(expected, internalList.get(0), "The element stored in the list should be the same instance that was appended.");
    }

    @Test
    void shouldAllowAppendingMultipleElements() {
        // given
        String first = "first";
        String second = "second";
        // when
        appender.append(first);
        appender.append(second);
        // then
        assertEquals(2, internalList.size(), "The internal list should contain two elements after two appends.");
        assertEquals(first, internalList.get(0), "First element should be stored in order.");
        assertEquals(second, internalList.get(1), "Second element should be stored in order.");
    }

    @Test
    void shouldHandleNullElementGracefully() {
        // given
        String nullEvent = null;
        // when
        appender.append(nullEvent);
        // then
        assertEquals(1, internalList.size(), "Appending null should still add an entry to the list.");
        assertNull(internalList.get(0), "The stored element should be null.");
    }

    /**
     * Group: appendAddsElement
     * Verifies that a single non‑null element is stored and the size becomes 1.
     */
    @ParameterizedTest(name = "[{index}] appendAddsElement with value={0}")
    @MethodSource("provideAppendAddsElement")
    void appendAddsElement(String value) {
        // when
        appender.append(value);
        // then
        assertEquals(1, internalList.size(), "List size should be 1 after appending a single element.");
        assertEquals(value, internalList.get(0), "The stored element must equal the appended value.");
    }

    /**
     * Group: appendNullElement
     * Ensures that a {@code null} reference is accepted and stored.
     */
    @Test
    void appendNullElement() {
        // when
        appender.append(null);
        // then
        assertEquals(1, internalList.size(), "List size should be 1 after appending null.");
        assertNull(internalList.get(0), "The stored element must be null.");
    }

    /**
     * Group: appendMultipleCalls
     * Checks that two sequential calls increase the size to 2 and preserve order.
     */
    @Test
    void appendMultipleCalls() {
        // given
        String first = "first";
        String second = "second";
        // when
        appender.append(first);
        appender.append(second);
        // then
        assertEquals(2, internalList.size(), "List size should be 2 after two appends.");
        assertEquals(first, internalList.get(0), "First element should be at index 0.");
        assertEquals(second, internalList.get(1), "Second element should be at index 1.");
    }

    /**
     * Group: appendPreservesOrder
     * Appends three elements and verifies the exact order is kept.
     */
    @Test
    void appendPreservesOrder() {
        // given
        List<String> expected = List.of("alpha", "beta", "gamma");
        // when
        expected.forEach(appender::append);
        // then
        assertEquals(expected, internalList, "The internal list must preserve the insertion order.");
    }
}