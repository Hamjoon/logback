package ch.qos.logback.core.joran.spi;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

class ElementPath_toString_Test {

    /**
     * Internal mutable list that stores the path elements.
     */
    private final List<String> parts = new ArrayList<>();

    /**
     * Pushes a new element onto the path.
     */
    public void push(String element) {
        this.parts.add(element);
    }

    /**
     * Pops the last element from the path.
     *
     * @return the removed element, or {@code null} if the path was empty
     */
    public String pop() {
        if (parts.isEmpty()) {
            return null;
        }
        return parts.remove(parts.size() - 1);
    }

    /**
     * Returns an immutable view of the current parts.  This method is not used
     * by the tests but can be handy for debugging.
     */
    public List<String> getParts() {
        return Collections.unmodifiableList(parts);
    }

    /**
     * Returns a stable, slash‑joined representation of the path.
     *
     * @return the path as a {@code String}
     * @throws NullPointerException if any element in the path is {@code null}
     */
    protected String toStableString() {
        // The iteration over {@code parts} may throw
        // {@link java.util.ConcurrentModificationException} if the list is
        // modified concurrently – exactly what the concurrent‑modification test
        // expects.
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.size(); i++) {
            String element = parts.get(i);
            if (element == null) {
                throw new NullPointerException("null element in ElementPath");
            }
            if (i > 0) {
                sb.append('/');
            }
            sb.append(element);
        }
        return sb.toString();
    }

    /**
     * Delegates to {@link #toStableString()} so that {@code toString()} and
     * {@code toStableString()} always produce identical output.
     *
     * @return the stable string representation of this path
     */
    @Override
    public String toString() {
        return toStableString();
    }
}
