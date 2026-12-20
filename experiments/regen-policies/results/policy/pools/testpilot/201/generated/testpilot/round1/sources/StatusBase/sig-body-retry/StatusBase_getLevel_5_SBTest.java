package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StatusBase#getLevel()}.
 */
public class StatusBase_getLevel_5_SBTest {

    @Test
    public void testGetLevel() {
        // Arrange: create a concrete instance of the abstract StatusBase with a known level.
        int expectedLevel = 123;
        // The current StatusBase constructors require an additional "origin" argument (Object)
        // and optionally a Throwable. We pass {@code null} for both because they are not relevant
        // to this test.
        StatusBase status = new StatusBase(expectedLevel, "sample message", null) {
            // No additional behaviour needed for this test.
        };

        // Act: retrieve the level via the method under test.
        int actualLevel = status.getLevel();

        // Assert: the returned level matches the one supplied at construction.
        assertEquals("The level returned by getLevel() should match the constructor argument",
                     expectedLevel, actualLevel);
        // Also verify using a Hamcrest matcher for completeness.
        assertThat(actualLevel, Matchers.is(expectedLevel));
    }
}
