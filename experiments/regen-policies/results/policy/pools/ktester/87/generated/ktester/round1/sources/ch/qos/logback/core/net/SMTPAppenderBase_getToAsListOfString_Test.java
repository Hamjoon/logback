import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.helpers.CyclicBuffer;
// import ch.qos.logback.core.layout.PatternLayoutBase;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getToAsListOfString_Test {

//     private TestSMTPAppender appender;

//     class LocalCmeList extends AbstractList<PatternLayoutBase<String>> {

//         private final List<PatternLayoutBase<String>> delegate = new ArrayList<>();

//         @Override
//         public PatternLayoutBase<String> get(int index) {
//             return delegate.get(index);
//         }

        @Override
        public int size() {
            return delegate.size();
        }

//         @Override
//         public PatternLayoutBase<String> set(int index, PatternLayoutBase<String> element) {
//             return delegate.set(index, element);
//         }

//         @Override
//         public void add(int index, PatternLayoutBase<String> element) {
//             delegate.add(index, element);
//         }

//         @Override
//         public PatternLayoutBase<String> remove(int index) {
//             return delegate.remove(index);
//         }

//         @Override
//         public Iterator<PatternLayoutBase<String>> iterator() {
//             return new Iterator<PatternLayoutBase<String>>() {
// 
//                 @Override
//                 public boolean hasNext() {
//                     throw new ConcurrentModificationException("simulated");
//                 }
// 
//                 @Override
//                 public PatternLayoutBase<String> next() {
//                     throw new ConcurrentModificationException("simulated");
//                 }
//             };
//         }
    }

    /**
     * Helper list that throws {@link ConcurrentModificationException}
     * when its iterator is used. Used in one of the tests.
     */
//     class LocalCmeList extends AbstractList<PatternLayoutBase<String>> {

        private final List<PatternLayoutBase<String>> delegate = new ArrayList<>();

        @Override
        public PatternLayoutBase<String> get(int index) {
            return delegate.get(index);
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public PatternLayoutBase<String> set(int index, PatternLayoutBase<String> element) {
            return delegate.set(index, element);
        }

        @Override
        public void add(int index, PatternLayoutBase<String> element) {
            delegate.add(index, element);
        }

        @Override
        public PatternLayoutBase<String> remove(int index) {
            return delegate.remove(index);
        }

        @Override
        public Iterator<PatternLayoutBase<String>> iterator() {
            return new Iterator<PatternLayoutBase<String>>() {

                @Override
                public boolean hasNext() {
                    throw new ConcurrentModificationException("simulated");
                }

                @Override
                public PatternLayoutBase<String> next() {
                    throw new ConcurrentModificationException("simulated");
                }
            };
        }
    }

    /**
     * Concrete implementation of the abstract {@link SMTPAppenderBase}
     * that provides minimal behaviour required for the tests.
     */
//     private static class TestSMTPAppender extends SMTPAppenderBase<String> {

//         @Override
//         protected boolean eventMarksEndOfLife(String eventObject) {
//             return false;
//         }

//         @Override
//         protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
//             // no‑op for this test
//         }

//         @Override
//         protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
//             // no‑op for this test
//         }

        /**
         * Creates a {@link PatternLayoutBase} mock that returns the supplied pattern.
         */
//         @Override
//         protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
//             @SuppressWarnings("unchecked")
//             PatternLayoutBase<String> mockLayout = mock(PatternLayoutBase.class);
//             when(mockLayout.getPattern()).thenReturn(toPattern);
//             return mockLayout;
//         }

//         @Override
//         protected Layout<String> makeSubjectLayout(String subjectStr) {
//             // Not needed for the current test suite
//             return null;
//         }
    }

    /**
     * Helper list that throws {@link ConcurrentModificationException}
     * when its iterator is used. Used in a separate test.
     */
//     class CmeList extends AbstractList<PatternLayoutBase<String>> {

//         private final List<PatternLayoutBase<String>> delegate = new ArrayList<>();

//         @Override
//         public PatternLayoutBase<String> get(int index) {
//             return delegate.get(index);
//         }

        @Override
        public int size() {
            return delegate.size();
        }

//         @Override
//         public PatternLayoutBase<String> set(int index, PatternLayoutBase<String> element) {
//             return delegate.set(index, element);
//         }

//         @Override
//         public void add(int index, PatternLayoutBase<String> element) {
//             delegate.add(index, element);
//         }

//         @Override
//         public PatternLayoutBase<String> remove(int index) {
//             return delegate.remove(index);
//         }

//         @Override
//         public Iterator<PatternLayoutBase<String>> iterator() {
//             // Return an iterator that immediately throws CME to simulate concurrent modification
//             return new Iterator<PatternLayoutBase<String>>() {
// 
//                 @Override
//                 public boolean hasNext() {
//                     throw new ConcurrentModificationException("simulated");
//                 }
// 
//                 @Override
//                 public PatternLayoutBase<String> next() {
//                     throw new ConcurrentModificationException("simulated");
//                 }
//             };
//         }
    }

//     class LocalCmeList extends AbstractList<PatternLayoutBase<String>> {

        private final List<PatternLayoutBase<String>> delegate = new ArrayList<>();

        @Override
        public PatternLayoutBase<String> get(int index) {
            return delegate.get(index);
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public PatternLayoutBase<String> set(int index, PatternLayoutBase<String> element) {
            return delegate.set(index, element);
        }

        @Override
        public void add(int index, PatternLayoutBase<String> element) {
            delegate.add(index, element);
        }

        @Override
        public PatternLayoutBase<String> remove(int index) {
            return delegate.remove(index);
        }

        @Override
        public Iterator<PatternLayoutBase<String>> iterator() {
            return new Iterator<PatternLayoutBase<String>>() {

                @Override
                public boolean hasNext() {
                    throw new ConcurrentModificationException("simulated");
                }

                @Override
                public PatternLayoutBase<String> next() {
                    throw new ConcurrentModificationException("simulated");
                }
            };
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped to avoid side‑effects in other tests
        appender.stop();
    }

    @Test
    void getToAsListOfString_returnsEmptyListWhenNoRecipientsAdded() {
        List<String> result = appender.getToAsListOfString();
        assertNotNull(result, "Result should never be null");
        assertTrue(result.isEmpty(), "Result should be empty when no 'to' addresses have been added");
    }

    @Test
    void getToAsListOfString_returnsPatternsInInsertionOrder() {
        // Add two recipients using the public API
        appender.addTo("first@example.com");
        appender.addTo("second@example.com");
        List<String> result = appender.getToAsListOfString();
        assertEquals(2, result.size(), "Exactly two entries should be present");
        assertEquals("first@example.com", result.get(0), "First entry should match the first added pattern");
        assertEquals("second@example.com", result.get(1), "Second entry should match the second added pattern");
    }

    @Test
    void getToAsListOfString_isIndependentFromExternalState() {
        // Add a recipient, retrieve the list, then add another recipient
        appender.addTo("only@example.com");
        List<String> firstSnapshot = appender.getToAsListOfString();
        // Verify snapshot is correct
        assertEquals(1, firstSnapshot.size());
        assertEquals("only@example.com", firstSnapshot.get(0));
        // Add another recipient
        appender.addTo("second@example.com");
        List<String> secondSnapshot = appender.getToAsListOfString();
        // Ensure the first snapshot has not changed and the second reflects both entries
        assertEquals(1, firstSnapshot.size(), "First snapshot should remain unchanged");
        assertEquals(2, secondSnapshot.size(), "Second snapshot should contain both entries");
        assertEquals("only@example.com", secondSnapshot.get(0));
        assertEquals("second@example.com", secondSnapshot.get(1));
    }

    @Test
    void testGetToAsListOfStringSingle() {
        // Add a single pattern using the public API
        appender.addTo("%logger");
        List<String> result = appender.getToAsListOfString();
        assertEquals(1, result.size(), "Exactly one pattern should be present");
        assertEquals("%logger", result.get(0), "The returned pattern must match the added one");
    }

    @Test
    void testGetToAsListOfStringMultiple() {
        // Add three distinct patterns
        appender.addTo("%msg");
        appender.addTo("%thread");
        appender.addTo("%level");
        List<String> result = appender.getToAsListOfString();
        assertEquals(3, result.size(), "Three patterns should be present");
        assertEquals("%msg", result.get(0));
        assertEquals("%thread", result.get(1));
        assertEquals("%level", result.get(2));
    }

//     @Test
//     void testGetToAsListOfStringPatternNull() {
//         // Create a PatternLayoutBase mock whose getPattern() returns null
//         @SuppressWarnings("unchecked")
//         PatternLayoutBase<String> nullPatternLayout = mock(PatternLayoutBase.class);
//         when(nullPatternLayout.getPattern()).thenReturn(null);
//         // Inject it directly into the internal list via the public getter
//         appender.getToList().add(nullPatternLayout);
//         List<String> result = appender.getToAsListOfString();
//         assertEquals(1, result.size(), "List should contain a single entry");
//         assertNull(result.get(0), "The entry must be null because the underlying pattern is null");
//     }

    @Test
    void testGetToAsListOfStringReturnedListIndependence() {
        // Add two patterns
        appender.addTo("%msg");
        appender.addTo("%thread");
        List<String> snapshot = appender.getToAsListOfString();
        // Modify the snapshot (client code should not affect internal state)
        snapshot.add("malicious");
        // Retrieve again and verify internal state is unchanged
        List<String> secondCall = appender.getToAsListOfString();
        assertEquals(2, secondCall.size(), "Internal list must stay unchanged after external modification");
        assertEquals("%msg", secondCall.get(0));
        assertEquals("%thread", secondCall.get(1));
    }

//     @Test
//     void testGetToAsListOfStringAfterClear() throws Exception {
//         // Populate the list
//         appender.addTo("a@example.com");
//         appender.addTo("b@example.com");
//         // Clear the internal list via reflection
//         Field field = SMTPAppenderBase.class.getDeclaredField("toPatternLayoutList");
//         field.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         List<PatternLayoutBase<String>> internalList = (List<PatternLayoutBase<String>>) field.get(appender);
//         internalList.clear();
//         // Verify that the method now returns an empty list
//         List<String> result = appender.getToAsListOfString();
//         assertTrue(result.isEmpty(), "After clearing, the returned list must be empty");
//     }

//     @Test
//     void testGetToAsListOfStringNullElement() throws Exception {
//         // Inject a null entry into the internal list
//         Field field = SMTPAppenderBase.class.getDeclaredField("toPatternLayoutList");
//         field.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         List<PatternLayoutBase<String>> internalList = (List<PatternLayoutBase<String>>) field.get(appender);
//         internalList.add(null);
//         // The iteration inside getToAsListOfString() should throw NPE
//         assertThrows(NullPointerException.class, () -> appender.getToAsListOfString(), "A null element should cause NullPointerException when getPattern() is invoked");
//     }

//     @Test
//     void testGetToAsListOfStringPatternThrowsException() {
//         // Create a mock that throws IllegalStateException when getPattern() is called
//         @SuppressWarnings("unchecked")
//         PatternLayoutBase<String> explodingLayout = mock(PatternLayoutBase.class);
//         when(explodingLayout.getPattern()).thenThrow(new IllegalStateException("boom"));
//         // Inject directly
//         appender.getToList().add(explodingLayout);
//         // Verify exception propagation
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> appender.getToAsListOfString(), "Exception from getPattern() must propagate");
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void testGetToAsListOfStringConcurrentModification() throws Exception {
//         // Replace the internal list with a custom list that throws CME on iterator()
//         class LocalCmeList extends AbstractList<PatternLayoutBase<String>> {
// 
//             private final List<PatternLayoutBase<String>> delegate = new ArrayList<>();
// 
//             @Override
//             public PatternLayoutBase<String> get(int index) {
//                 return delegate.get(index);
//             }
// 
//             @Override
//             public int size() {
//                 return delegate.size();
//             }
// 
//             @Override
//             public PatternLayoutBase<String> set(int index, PatternLayoutBase<String> element) {
//                 return delegate.set(index, element);
//             }
// 
//             @Override
//             public void add(int index, PatternLayoutBase<String> element) {
//                 delegate.add(index, element);
//             }
// 
//             @Override
//             public PatternLayoutBase<String> remove(int index) {
//                 return delegate.remove(index);
//             }
// 
//             @Override
//             public Iterator<PatternLayoutBase<String>> iterator() {
//                 return new Iterator<PatternLayoutBase<String>>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         throw new ConcurrentModificationException("simulated");
//                     }
// 
//                     @Override
//                     public PatternLayoutBase<String> next() {
//                         throw new ConcurrentModificationException("simulated");
//                     }
//                 };
//             }
//         }
//         Field field = SMTPAppenderBase.class.getDeclaredField("toPatternLayoutList");
//         field.setAccessible(true);
//         field.set(appender, new LocalCmeList());
//         // Add a normal pattern using the public API (it will be stored in the custom list)
//         appender.addTo("%msg");
//         // The call should now result in ConcurrentModificationException
//         assertThrows(ConcurrentModificationException.class, () -> appender.getToAsListOfString(), "Concurrent modification should be detected and propagated");
//     }
}