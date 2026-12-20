package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collection;
import java.util.Arrays;
import java.util.Collections;
import java.lang.reflect.Field;

/**
 * Tests for {@link COWArrayList#addAll(Collection)}.
 */
public class COWArrayList_addAll_12_SBTest {

    /**
     * A thin subclass that exposes the {@code stale} flag of {@link COWArrayList}
     * via reflection.  The original {@code markAsStale()} method is private,
     * therefore we cannot override it; instead we inspect the internal flag that
     * the method sets.
     */
    private static class TestCOWArrayList<E> extends COWArrayList<E> {

        /** Create an empty list – the superclass requires an array argument. */
        @SuppressWarnings("unchecked")
        public TestCOWArrayList() {
            super((E[]) new Object[0]);
        }

        /** Returns the value of the private {@code stale} field. */
        boolean isStale() {
            return (boolean) getField("stale");
        }

        /** Resets the private {@code stale} field to {@code false}. */
        void resetStaleFlag() {
            setField("stale", false);
        }

        /** Helper to read a private field via reflection. */
        private Object getField(String name) {
            try {
                Field f = COWArrayList.class.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /** Helper to write a private field via reflection. */
        private void setField(String name, Object value) {
            try {
                Field f = COWArrayList.class.getDeclaredField(name);
                f.setAccessible(true);
                f.set(this, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testAddAll() {
        // --------------------------------------------------------------------
        // 1. Adding a non‑empty collection should delegate to the underlying list,
        //    return true, store the elements and invoke markAsStale().
        // --------------------------------------------------------------------
        TestCOWArrayList<String> list = new TestCOWArrayList<>();
        Collection<String> toAdd = Arrays.asList("alpha", "beta");

        boolean result = list.addAll(toAdd);
        assertTrue("addAll should return true when elements are added", result);
        assertThat("list should contain the added elements in order",
                list, Matchers.contains("alpha", "beta"));
        assertTrue("markAsStale must have been called", list.isStale());

        // --------------------------------------------------------------------
        // 2. Adding an empty collection should still call markAsStale(),
        //    but the underlying list is unchanged and the method returns false.
        // --------------------------------------------------------------------
        list.resetStaleFlag();
        Collection<String> empty = Collections.emptyList();

        boolean emptyResult = list.addAll(empty);
        assertFalse("addAll should return false when the collection is empty", emptyResult);
        assertThat("list content must stay unchanged after adding an empty collection",
                list, Matchers.contains("alpha", "beta"));
        assertTrue("markAsStale must be called even for an empty collection", list.isStale());
    }
}
