package ch.qos.logback.core.net;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.*;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.Converter;
// import java.util.concurrent.ConcurrentModificationException;
import java.util.function.Supplier;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getToAsListOfString_Test {

    /**
     * Simple concrete implementation of the abstract {@link SMTPAppenderBase}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for this test
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // We mock the PatternLayoutBase because its concrete implementation is not needed.
            @SuppressWarnings("unchecked")
            PatternLayoutBase<Object> mockLayout = mock(PatternLayoutBase.class);
            when(mockLayout.getPattern()).thenReturn(toPattern);
            return mockLayout;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // Subject layout is irrelevant for this test.
            @SuppressWarnings("unchecked")
            Layout<Object> mockLayout = mock(Layout.class);
            return mockLayout;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op for this test
        }
    }

    /**
     * Utility to replace the private {@code toPatternLayoutList} field via reflection.
     */
    private static void setInternalList(SMTPAppenderBase<Object> appender, List<PatternLayoutBase<Object>> newList) throws Exception {
        Field f = SMTPAppenderBase.class.getDeclaredField("toPatternLayoutList");
        f.setAccessible(true);
        f.set(appender, newList);
    }

    @Test
    void getToAsListOfString_returnsAddedPatternsInOrder() {
        // given: an appender and two "to" addresses added via the public API
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.addTo("first@example.com");
        appender.addTo("second@example.com");
        // when: we retrieve the list of "to" patterns as strings
        List<String> toList = appender.getToAsListOfString();
        // then: the list should contain exactly the patterns we added, preserving order
        assertEquals(2, toList.size(), "Expected exactly two entries in the list");
        assertEquals(Arrays.asList("first@example.com", "second@example.com"), toList, "The returned list does not match the expected order or values");
    }

    /**
     * Utility to obtain the private {@code toPatternLayoutList} field via reflection.
     */
    @SuppressWarnings("unchecked")
    private static List<PatternLayoutBase<Object>> getInternalList(SMTPAppenderBase<Object> appender) throws Exception {
        Field f = SMTPAppenderBase.class.getDeclaredField("toPatternLayoutList");
        f.setAccessible(true);
        return (List<PatternLayoutBase<Object>>) f.get(appender);
    }

    @Test
    @DisplayName("Empty internal list returns empty result")
    void getToAsListOfString_emptyList() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();
        // ensure internal list is empty
        List<String> result = appender.getToAsListOfString();
        assertTrue(result.isEmpty(), "Result should be empty when no 'to' entries were added");
    }

    @Test
    @DisplayName("Single pattern is returned")
    void getToAsListOfString_singlePattern() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.addTo("admin@example.com");
        List<String> result = appender.getToAsListOfString();
        assertEquals(Collections.singletonList("admin@example.com"), result);
    }

    @Test
    @DisplayName("Multiple distinct patterns preserve insertion order")
    void getToAsListOfString_multiplePatterns() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.addTo("dev@example.com");
        appender.addTo("ops@example.org");
        appender.addTo("support@example.net");
        List<String> expected = Arrays.asList("dev@example.com", "ops@example.org", "support@example.net");
        assertEquals(expected, appender.getToAsListOfString());
    }

    @Test
    @DisplayName("PatternLayoutBase returning null yields null entry in result")
    void getToAsListOfString_nullPattern() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();
        // addTo(null) will cause the mock to return null from getPattern()
        appender.addTo(null);
        List<String> result = appender.getToAsListOfString();
        assertEquals(1, result.size());
        assertNull(result.get(0), "Result list should contain a null element");
    }

    @Test
    @DisplayName("Empty string pattern is preserved")
    void getToAsListOfString_emptyStringPattern() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.addTo("");
        List<String> result = appender.getToAsListOfString();
        assertEquals(Collections.singletonList(""), result);
    }

    @Test
    @DisplayName("Defensive copy – modifying returned list does not affect internal state")
    void getToAsListOfString_defensiveCopyAfterReturn() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.addTo("first@example.com");
        List<String> snapshot = appender.getToAsListOfString();
        // modify snapshot
        snapshot.add("malicious@example.com");
        // internal list must still contain only the original entry
        List<String> after = appender.getToAsListOfString();
        assertEquals(Collections.singletonList("first@example.com"), after);
    }

    @Test
    @DisplayName("Duplicate patterns are not deduplicated")
    void getToAsListOfString_duplicatePatterns() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.addTo("duplicate@example.com");
        appender.addTo("duplicate@example.com");
        List<String> result = appender.getToAsListOfString();
        assertEquals(Arrays.asList("duplicate@example.com", "duplicate@example.com"), result);
    }

    @Test
    @DisplayName("Whitespace in pattern is preserved")
    void getToAsListOfString_whitespacePreserved() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.addTo("  space@example.com  ");
        List<String> result = appender.getToAsListOfString();
        assertEquals(Collections.singletonList("  space@example.com  "), result);
    }

    @Test
    @DisplayName("Special characters in pattern are returned unchanged")
    void getToAsListOfString_specialCharacters() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.addTo("user+tag@example.com");
        List<String> result = appender.getToAsListOfString();
        assertEquals(Collections.singletonList("user+tag@example.com"), result);
    }

    @Test
    @DisplayName("Large number of entries (1000) – order preserved")
    void getToAsListOfString_largeNumberOfEntries() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();
        for (int i = 0; i < 1000; i++) {
            appender.addTo("user" + i + "@example.com");
        }
        List<String> result = appender.getToAsListOfString();
        assertEquals(1000, result.size(), "Result size should be 1000");
        assertEquals("user0@example.com", result.get(0));
        assertEquals("user999@example.com", result.get(999));
    }

    @Test
    @DisplayName("Null element inside internal list causes NullPointerException")
    void getToAsListOfString_nullElementInInternalList() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();
        // Populate with a normal element first
        appender.addTo("valid@example.com");
        // Inject a null entry via reflection
        List<PatternLayoutBase<Object>> internal = getInternalList(appender);
        internal.add(null);
        assertThrows(NullPointerException.class, appender::getToAsListOfString);
    }

    @Test
    @DisplayName("Internal list set to null causes NullPointerException")
    void getToAsListOfString_internalListNull() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();
        // Ensure list is non‑null first
        appender.addTo("something@example.com");
        // Replace with null via reflection
        setInternalList(appender, null);
        assertThrows(NullPointerException.class, appender::getToAsListOfString);
    }

    @Test
    @DisplayName("Iterator throwing ConcurrentModificationException propagates")
    void getToAsListOfString_concurrentModification() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();
        // Custom list that throws CME on iterator.next()
        List<PatternLayoutBase<Object>> throwingList = new AbstractList<PatternLayoutBase<Object>>() {

            @Override
            public PatternLayoutBase<Object> get(int index) {
                throw new ConcurrentModificationException();
            }

            @Override
            public int size() {
                return 1;
            }
        };
        setInternalList(appender, throwingList);
        assertThrows(ConcurrentModificationException.class, appender::getToAsListOfString);
    }

//     @Test
//     @DisplayName("PatternLayoutBase#getPattern throws IllegalStateException – exception propagates")
//     void getToAsListOfString_patternThrowsException() throws Exception {
//         TestSMTPAppender appender = new TestSMTPAppender();
//         // Create a concrete PatternLayoutBase whose getPattern() throws
//         PatternLayoutBase<Object> badLayout = new PatternLayoutBase<Object>() {
// 
//             @Override
//             public Map<String, String> getDefaultConverterMap() {
//                 return Collections.emptyMap();
//             }
// 
//             @Override
//             public Map<String, Supplier<Converter<Object>>> getDefaultConverterSupplierMap() {
//                 return Collections.emptyMap();
//             }
// 
//             @Override
//             public String getPattern() {
//                 throw new IllegalStateException("boom");
//             }
//         };
//         // Directly inject it into the internal list
//         List<PatternLayoutBase<Object>> internal = getInternalList(appender);
//         internal.add(badLayout);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, appender::getToAsListOfString);
//         assertEquals("boom", ex.getMessage());
//     }

    @Test
    @DisplayName("Snapshot remains unchanged after internal addition")
    void getToAsListOfString_snapshotUnchangedAfterInternalAdd() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.addTo("original@example.com");
        List<String> snapshot = appender.getToAsListOfString();
        // Mutate internal list
        appender.addTo("new@example.com");
        // Snapshot must stay the same
        assertEquals(Collections.singletonList("original@example.com"), snapshot);
    }

    @Test
    @DisplayName("Snapshot remains unchanged after internal clear")
    void getToAsListOfString_snapshotUnchangedAfterInternalClear() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.addTo("keep@example.com");
        List<String> snapshot = appender.getToAsListOfString();
        // Clear internal list via reflection
        getInternalList(appender).clear();
        assertEquals(Collections.singletonList("keep@example.com"), snapshot);
    }

    @Test
    @DisplayName("Returned list is a different object than the internal list")
    void getToAsListOfString_returnedListIsDefensiveCopy() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.addTo("a@example.com");
        List<String> returned = appender.getToAsListOfString();
        // Obtain internal list reference (which holds PatternLayoutBase objects)
        List<PatternLayoutBase<Object>> internal = getInternalList(appender);
        // The returned list must not be the same instance as the internal list
        assertNotSame(internal, returned, "Returned list must be a defensive copy, not the internal list itself");
    }
}