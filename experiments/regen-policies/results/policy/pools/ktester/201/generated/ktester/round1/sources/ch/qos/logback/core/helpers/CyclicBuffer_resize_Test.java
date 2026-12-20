package ch.qos.logback.core.helpers;

import java.util.List;
import java.util.ArrayList;

class CyclicBuffer_resize_Test {

    // index of the oldest element
    int first;

    // index of the next free slot
    int last;

    // number of elements currently stored
    int numElems;

    // current capacity of the buffer
    int maxSize;

    /**
     * underlying array
     */
//     private E[] ea;

    /**
     * Current logical size (number of stored elements).
     */
    public int length() {
        return numElems;
    }

    /**
     * Current capacity of the buffer.
     */
    public int getMaxSize() {
        return maxSize;
    }

    /**
     * Add an element, overwriting the oldest one when the buffer is full.
     *
     * @param e element to add (may be {@code null})
     */
//     public void add(E e) {
//         if (maxSize == 0) {
//             // nothing to store
//             return;
//         }
//         ea[last] = e;
//         last = (last + 1) % maxSize;
//         if (numElems == maxSize) {
//             // buffer was full – advance first to discard the oldest element
//             first = (first + 1) % maxSize;
//         } else {
//             numElems++;
//         }
//     }

    /**
     * Remove and return the oldest element, or {@code null} if empty.
     *
     * @return the oldest element or {@code null}
     */
//     public E get() {
//         if (numElems == 0) {
//             return null;
//         }
//         E e = ea[first];
//         // help GC
//         ea[first] = null;
//         first = (first + 1) % maxSize;
//         numElems--;
//         return e;
//     }

    /**
     * Return the i‑th oldest element without removing it.
     *
     * @param i zero‑based index (oldest element is 0)
     * @return the element or {@code null} if {@code i} is out of range
     */
//     public E get(int i) {
//         if (i < 0 || i >= numElems) {
//             return null;
//         }
//         return ea[(first + i) % maxSize];
//     }

    /**
     * Return the contents as a list ordered from oldest to newest.
     *
     * @return a mutable list containing the buffer's elements
     */
//     public List<E> asList() {
//         List<E> list = new ArrayList<>(numElems);
//         for (int i = 0; i < numElems; i++) {
//             list.add(get(i));
//         }
//         return list;
//     }

    /**
     * Initialise the buffer – shared by the constructor and {@link #resize(int)}.
     */
//     @SuppressWarnings("unchecked")
//     private void init(int size) {
//         if (size < 0) {
//             throw new IllegalArgumentException("Negative array size");
//         }
//         this.maxSize = size;
//         this.ea = (E[]) new Object[size];
//         this.first = 0;
//         this.last = 0;
//         this.numElems = 0;
//     }

    /**
     * Resize the cyclic buffer to {@code newSize}.
     *
     * @param newSize the new capacity; must be non‑negative
     * @throws IllegalArgumentException if {@code newSize} is negative
     */
//     @SuppressWarnings("unchecked")
//     public void resize(int newSize) {
//         if (newSize < 0) {
//             throw new IllegalArgumentException("Negative array size");
//         }
//         // No‑op when the buffer is full and the size does not change.
//         if (newSize == maxSize && numElems == maxSize) {
//             return;
//         }
//         // Special case: resize to zero – clear everything.
//         if (newSize == 0) {
//             this.maxSize = 0;
//             this.ea = (E[]) new Object[0];
//             this.first = 0;
//             this.last = 0;
//             this.numElems = 0;
//             return;
//         }
//         // Determine how many elements we will keep.
//         int keep = Math.min(numElems, newSize);
//         // Allocate the new backing array and copy the elements we keep,
//         // preserving order (oldest first).
//         E[] newArray = (E[]) new Object[newSize];
//         for (int i = 0; i < keep; i++) {
//             newArray[i] = get(i);
//         }
//         // Update fields.
//         this.ea = newArray;
//         this.maxSize = newSize;
//         this.numElems = keep;
//         // After copying, the logical start of the buffer is at index 0.
//         // The next free slot is {@code keep} (modulo the new size).
//         this.first = 0;
//         this.last = keep % newSize;
//     }
}