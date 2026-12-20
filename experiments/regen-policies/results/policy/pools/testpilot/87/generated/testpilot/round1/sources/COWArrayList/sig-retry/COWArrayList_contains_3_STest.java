package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.ArrayList;

public class COWArrayList_contains_3_STest {

    @Test
    public void testContains() {
        // COWArrayList does not have a no‑arg constructor; provide a backing list.
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());

        // Populate the list with a mix of values, including null.
        list.add("alpha");
        list.add(null);
        list.add("beta");

        // Basic positive checks.
        assertTrue("List should contain \"alpha\"", list.contains("alpha"));
        assertTrue("List should contain null element", list.contains(null));
        assertTrue("List should contain \"beta\"", list.contains("beta"));

        // Negative checks.
        assertFalse("List should not contain \"gamma\" before it is added", list.contains("gamma"));
        assertFalse("List should not contain an object of a different type", list.contains(123));

        // Verify that after a mutation the contains result reflects the new state.
        list.add("gamma");
        assertTrue("List should contain \"gamma\" after it is added", list.contains("gamma"));

        // Use Hamcrest for an additional style of assertion.
        assertThat("Hamcrest matcher: should contain \"beta\"", list.contains("beta"), Matchers.is(true));
        assertThat("Hamcrest matcher: should not contain \"delta\"", list.contains("delta"), Matchers.is(false));
    }
}
