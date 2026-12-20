package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.List;

/**
 * Tests for {@link ElementPath#getCopyOfPartList()}.
 * The test verifies that the returned list contains the expected elements
 * and that it is a defensive copy (modifying it does not affect the internal state).
 */
public class ElementPath_getCopyOfPartList_3_SBTest {

    @Test
    public void testGetCopyOfPartList() {
        // ------------------------------------------------------------
        // 1. Build an ElementPath with a known sequence of parts.
        // ------------------------------------------------------------
        ElementPath elementPath = new ElementPath();
        elementPath.addElement("root");
        elementPath.addElement("child");
        elementPath.addElement("grandchild");

        // ------------------------------------------------------------
        // 2. Retrieve a copy and verify its contents.
        // ------------------------------------------------------------
        List<String> copy1 = elementPath.getCopyOfPartList();
        assertThat("Copy should contain the three added parts in order",
                copy1, Matchers.contains("root", "child", "grandchild"));

        // ------------------------------------------------------------
        // 3. Verify that the returned list is a defensive copy.
        //    Mutating the copy must not affect the ElementPath's internal list.
        // ------------------------------------------------------------
        copy1.add("tampered");
        // Obtain a fresh copy from the ElementPath after the mutation.
        List<String> copy2 = elementPath.getCopyOfPartList();

        // The new element "tampered" must not be present in the fresh copy.
        assertThat("Modifying the returned list must not affect the ElementPath",
                copy2, Matchers.not(Matchers.hasItem("tampered")));

        // The fresh copy must still contain exactly the original three parts.
        assertThat("ElementPath must still hold the original parts",
                copy2, Matchers.contains("root", "child", "grandchild"));

        // ------------------------------------------------------------
        // 4. Verify behaviour on an empty ElementPath.
        // ------------------------------------------------------------
        ElementPath emptyPath = new ElementPath();
        List<String> emptyCopy = emptyPath.getCopyOfPartList();
        assertTrue("Copy of an empty ElementPath should be empty", emptyCopy.isEmpty());
    }
}
