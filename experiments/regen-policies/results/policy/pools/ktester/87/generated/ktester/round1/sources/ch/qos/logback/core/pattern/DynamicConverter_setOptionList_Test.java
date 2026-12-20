package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_setOptionList_Test {

    private TestDynamicConverter converter;

    /**
     * Simple concrete implementation of {@link DynamicConverter} for testing.
     */
    private static class TestDynamicConverter extends DynamicConverter<String> {

        @Override
        public String convert(String event) {
            // No conversion logic required for the tests of setOptionList.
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
        // Nothing to clean up for the current tests.
        converter = null;
    }

    @Test
    void setOptionList_assignsProvidedList() {
        // given
        List<String> options = Arrays.asList("first", "second", "third");
        // when
        converter.setOptionList(options);
        // then
        // The internal list reference should be the same as the one supplied.
        assertSame(options, converter.getOptionList(), "The option list should be stored unchanged.");
        // The first option helper should return the first element.
        assertEquals("first", converter.getFirstOption(), "getFirstOption should return the first element of the list.");
    }

    @Test
    void setOptionList_withNull_clearsOptionList() {
        // given
        // set a non‑null list first
        converter.setOptionList(Arrays.asList("temp"));
        // when
        converter.setOptionList(null);
        // then
        assertNull(converter.getOptionList(), "Option list should be null after setting null.");
        assertNull(converter.getFirstOption(), "First option should be null when the option list is null.");
    }

    @Test
    void setOptionList_withEmptyList_behavesCorrectly() {
        // given
        List<String> empty = new ArrayList<>();
        // when
        converter.setOptionList(empty);
        // then
        assertSame(empty, converter.getOptionList(), "The empty list should be stored as‑is.");
        assertTrue(converter.getOptionList().isEmpty(), "Stored list should be empty.");
        assertNull(converter.getFirstOption(), "First option should be null when the list is empty.");
    }

    @Test
    void setOptionList_firstElementIsNull() {
        // given
        List<String> list = Arrays.asList(null, "second");
        // when
        converter.setOptionList(list);
        // then
        assertSame(list, converter.getOptionList(), "The list reference must be stored unchanged.");
        assertNull(converter.getFirstOption(), "When the first element is null, getFirstOption should return null.");
    }

    @Test
    void setOptionList_singleElementList() {
        // given
        List<String> list = Arrays.asList("only");
        // when
        converter.setOptionList(list);
        // then
        assertSame(list, converter.getOptionList(), "Single‑element list should be stored as‑is.");
        assertEquals("only", converter.getFirstOption(), "The sole element must be returned by getFirstOption.");
    }

    @Test
    void setOptionList_firstElementEmptyString() {
        // given
        List<String> list = Arrays.asList("");
        // when
        converter.setOptionList(list);
        // then
        assertSame(list, converter.getOptionList(), "List containing an empty string should be stored unchanged.");
        assertEquals("", converter.getFirstOption(), "Empty string is a valid first element and must be returned.");
    }

    @Test
    void setOptionList_allElementsNull() {
        // given
        List<String> list = Arrays.asList(null, null);
        // when
        converter.setOptionList(list);
        // then
        assertSame(list, converter.getOptionList(), "List with all nulls must be stored unchanged.");
        assertNull(converter.getFirstOption(), "When every element is null, getFirstOption should return null.");
    }

    @Test
    void setOptionList_externalMutationIsReflected() {
        // given: a mutable list that will be altered after the call
        List<String> mutable = new ArrayList<>(Arrays.asList("first"));
        converter.setOptionList(mutable);
        // when: mutate the original list
        mutable.add("addedLater");
        // then: the converter should see the mutation because it kept the reference
        assertEquals(Arrays.asList("first", "addedLater"), converter.getOptionList(), "Modifications of the original list after setOptionList must be reflected.");
        assertEquals("first", converter.getFirstOption(), "First option must still be the original first element.");
    }

    @Test
    void setOptionList_calledTwiceOverwritesPreviousList() {
        // given: first call
        converter.setOptionList(Arrays.asList("a", "b"));
        // when: second call with a different list
        List<String> second = Arrays.asList("x");
        converter.setOptionList(second);
        // then: only the second list should be stored
        assertSame(second, converter.getOptionList(), "The second call must replace the previously stored list.");
        assertEquals("x", converter.getFirstOption(), "First option must correspond to the new list.");
    }

    @Test
    void setOptionList_duplicateValuesAllowed() {
        // given
        List<String> list = Arrays.asList("dup", "dup");
        // when
        converter.setOptionList(list);
        // then
        assertSame(list, converter.getOptionList(), "List with duplicate values should be stored unchanged.");
        assertEquals("dup", converter.getFirstOption(), "getFirstOption must return the first occurrence.");
    }

    @Test
    void setOptionList_handlesUnicodeCharacters() {
        // given
        List<String> list = Arrays.asList("☃", "emoji😀");
        // when
        converter.setOptionList(list);
        // then
        assertSame(list, converter.getOptionList(), "Unicode strings must be stored without alteration.");
        assertEquals("☃", converter.getFirstOption(), "The first Unicode element must be returned correctly.");
    }
}
