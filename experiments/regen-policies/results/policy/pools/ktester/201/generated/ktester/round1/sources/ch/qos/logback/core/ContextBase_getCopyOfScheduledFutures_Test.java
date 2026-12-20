import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ScheduledFuture;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContextBase_getCopyOfScheduledFutures_Test {

//     private ContextBase context;

    class ConcurrentModifyingList extends ArrayList<ScheduledFuture<?>> {

        @Override
        public Iterator<ScheduledFuture<?>> iterator() {
            final Iterator<ScheduledFuture<?>> it = super.iterator();
            return new Iterator<ScheduledFuture<?>>() {

                private boolean first = true;

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public ScheduledFuture<?> next() {
                    if (first) {
                        // Trigger a structural modification on the first call to next()
                        ConcurrentModifyingList.this.add(mock(ScheduledFuture.class));
                        first = false;
                    }
                    return it.next();
                }

                @Override
                public void remove() {
                    it.remove();
                }
            };
        }
    }

    /**
     * A list that modifies itself during iteration to provoke a
     * {@link ConcurrentModificationException} when a copy is attempted.
     */
//     class ConcurrentModifyingList extends ArrayList<ScheduledFuture<?>> {

        @Override
        public Iterator<ScheduledFuture<?>> iterator() {
            final Iterator<ScheduledFuture<?>> it = super.iterator();
            return new Iterator<ScheduledFuture<?>>() {

                private boolean first = true;

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public ScheduledFuture<?> next() {
                    if (first) {
                        // Trigger a structural modification on the first call to next()
                        ConcurrentModifyingList.this.add(mock(ScheduledFuture.class));
                        first = false;
                    }
                    return it.next();
                }

                @Override
                public void remove() {
                    it.remove();
                }
            };
        }
    }

//     class ConcurrentModifyingList extends ArrayList<ScheduledFuture<?>> {

        @Override
        public Iterator<ScheduledFuture<?>> iterator() {
            final Iterator<ScheduledFuture<?>> it = super.iterator();
            return new Iterator<ScheduledFuture<?>>() {

                private boolean first = true;

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public ScheduledFuture<?> next() {
                    if (first) {
                        // Trigger a structural modification on the first call to next()
                        ConcurrentModifyingList.this.add(mock(ScheduledFuture.class));
                        first = false;
                    }
                    return it.next();
                }

                @Override
                public void remove() {
                    it.remove();
                }
            };
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a fresh ContextBase for each test ensures isolation
//         context = new ContextBase();
    }

    @Test
    void returnsEmptyListWhenNoScheduledFutures() {
        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        assertNotNull(copy, "The returned list should never be null");
        assertTrue(copy.isEmpty(), "Expected an empty list when no futures have been added");
    }

    @Test
    void returnsCopyContainingAddedFuture() {
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> mockFuture = mock(ScheduledFuture.class);
        context.addScheduledFuture(mockFuture);
        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        assertEquals(1, copy.size(), "The copy should contain exactly one future");
        assertSame(mockFuture, copy.get(0), "The future in the copy should be the one that was added");
    }

    @Test
    void returnedListIsASeparateCopyNotALiveView() {
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> mockFuture = mock(ScheduledFuture.class);
        context.addScheduledFuture(mockFuture);
        // Obtain a copy and modify it
        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        // mutating the copy should not affect the internal list
        copy.clear();
        // Fetch the list again from the context
        List<ScheduledFuture<?>> afterModification = context.getCopyOfScheduledFutures();
        assertEquals(1, afterModification.size(), "Modifying the returned list must not affect the internal scheduledFutures collection");
        assertSame(mockFuture, afterModification.get(0), "The original future should still be present inside the context");
    }

    @Test
    void returnsCopyContainingAllThreeFuturesInOrder() {
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> f1 = mock(ScheduledFuture.class);
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> f2 = mock(ScheduledFuture.class);
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> f3 = mock(ScheduledFuture.class);
        context.addScheduledFuture(f1);
        context.addScheduledFuture(f2);
        context.addScheduledFuture(f3);
        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        assertEquals(3, copy.size(), "Copy should contain three futures");
        assertEquals(Arrays.asList(f1, f2, f3), copy, "Futures must appear in the same insertion order");
    }

    @Test
    void copyContainsNullEntryWhenNullFutureAdded() {
        // Adding a null reference is allowed by the API contract
        context.addScheduledFuture(null);
        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        assertEquals(1, copy.size(), "Copy size should reflect the single add operation");
        assertNull(copy.get(0), "The element in the copy must be null");
    }

    @Test
    void copyIsIndependentFromLaterInternalModifications() {
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> f1 = mock(ScheduledFuture.class);
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> f2 = mock(ScheduledFuture.class);
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> f3 = mock(ScheduledFuture.class);
        context.addScheduledFuture(f1);
        context.addScheduledFuture(f2);
        List<ScheduledFuture<?>> firstCopy = context.getCopyOfScheduledFutures();
        // Add another future after the copy was taken
        context.addScheduledFuture(f3);
        assertEquals(2, firstCopy.size(), "The previously obtained copy must not reflect later additions");
        assertEquals(Arrays.asList(f1, f2), firstCopy, "Content of the first copy must stay unchanged");
    }

    @Test
    void duplicateReferencesArePreservedInCopy() {
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> shared = mock(ScheduledFuture.class);
        context.addScheduledFuture(shared);
        // add the same instance twice
        context.addScheduledFuture(shared);
        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        assertEquals(2, copy.size(), "Copy size should equal number of add operations");
        assertSame(shared, copy.get(0), "First element must be the shared future");
        assertSame(shared, copy.get(1), "Second element must also be the shared future");
    }

    @Test
    void eachCallReturnsDistinctListObjects() {
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> f1 = mock(ScheduledFuture.class);
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> f2 = mock(ScheduledFuture.class);
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> f3 = mock(ScheduledFuture.class);
        context.addScheduledFuture(f1);
        context.addScheduledFuture(f2);
        context.addScheduledFuture(f3);
        List<ScheduledFuture<?>> copyA = context.getCopyOfScheduledFutures();
        List<ScheduledFuture<?>> copyB = context.getCopyOfScheduledFutures();
        // Mutate copyA only
        copyA.remove(0);
        assertEquals(2, copyA.size(), "copyA should reflect the removal");
        assertEquals(3, copyB.size(), "copyB must remain untouched");
        assertEquals(3, context.getCopyOfScheduledFutures().size(), "Internal list must stay unchanged");
    }

    @Test
    void copyHandlesFiftyFuturesPreservingOrder() {
        List<ScheduledFuture<?>> added = new ArrayList<>(50);
        for (int i = 0; i < 50; i++) {
            @SuppressWarnings("unchecked")
            ScheduledFuture<Object> mockFuture = mock(ScheduledFuture.class);
            added.add(mockFuture);
            context.addScheduledFuture(mockFuture);
        }
        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        assertEquals(50, copy.size(), "Copy should contain all 50 futures");
        assertEquals(added, copy, "Insertion order must be preserved");
    }

    @Test
    void returnedListIsMutableAndDoesNotAffectInternalState() {
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> f1 = mock(ScheduledFuture.class);
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> f2 = mock(ScheduledFuture.class);
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> extra = mock(ScheduledFuture.class);
        context.addScheduledFuture(f1);
        context.addScheduledFuture(f2);
        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        // Mutate the copy
        copy.add(extra);
        copy.remove(0);
        // Verify copy reflects the changes
        assertEquals(2, copy.size(), "Copy should now contain two elements after mutation");
        assertTrue(copy.contains(f2) && copy.contains(extra), "Copy must contain the expected elements");
        // Verify internal list is untouched
        List<ScheduledFuture<?>> internalCopy = context.getCopyOfScheduledFutures();
        assertEquals(2, internalCopy.size(), "Internal list must still contain the original two futures");
        assertEquals(Arrays.asList(f1, f2), internalCopy, "Internal order must remain as originally added");
    }

//     @Test
//     void throwsConcurrentModificationExceptionWhenInternalListIsModifiedDuringCopy() throws Exception {
//         // Create a custom List that modifies itself while being iterated.
//         class ConcurrentModifyingList extends ArrayList<ScheduledFuture<?>> {
// 
//             @Override
//             public Iterator<ScheduledFuture<?>> iterator() {
//                 final Iterator<ScheduledFuture<?>> it = super.iterator();
//                 return new Iterator<ScheduledFuture<?>>() {
// 
//                     private boolean first = true;
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public ScheduledFuture<?> next() {
//                         if (first) {
//                             // Trigger a structural modification on the first call to next()
//                             ConcurrentModifyingList.this.add(mock(ScheduledFuture.class));
//                             first = false;
//                         }
//                         return it.next();
//                     }
// 
//                     @Override
//                     public void remove() {
//                         it.remove();
//                     }
//                 };
//             }
//         }
//         ConcurrentModifyingList badList = new ConcurrentModifyingList();
//         @SuppressWarnings("unchecked")
//         ScheduledFuture<Object> initial = mock(ScheduledFuture.class);
//         badList.add(initial);
//         // Inject the custom list via reflection
//         Field field = ContextBase.class.getDeclaredField("scheduledFutures");
//         field.setAccessible(true);
//         field.set(context, badList);
//         // The copy constructor of ArrayList iterates over the supplied collection.
//         // The concurrent modification should cause a CME.
//         assertThrows(ConcurrentModificationException.class, () -> context.getCopyOfScheduledFutures(), "Expected ConcurrentModificationException due to concurrent modification");
//     }

//     @Test
//     void throwsNullPointerExceptionWhenInternalListIsNull() throws Exception {
//         // Set the private field to null via reflection
//         Field field = ContextBase.class.getDeclaredField("scheduledFutures");
//         field.setAccessible(true);
//         field.set(context, null);
//         // The method directly accesses the field; a NPE is expected.
//         assertThrows(NullPointerException.class, () -> context.getCopyOfScheduledFutures(), "Expected NullPointerException when internal scheduledFutures is null");
//     }
}