package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link FileNamePattern#hashCode()}.
 */
public class FileNamePattern_hashCode_4_STest {

    @Test
    public void testHashCode() {
        // Arrange – create a simple Context required by FileNamePattern
        Context context = new ContextBase();

        // Two instances with the same pattern string
        FileNamePattern patternA1 = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.txt", context);
        FileNamePattern patternA2 = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.txt", context);

        // An instance with a different pattern string
        FileNamePattern patternB = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", context);

        // Act – obtain hash codes
        int hashA1 = patternA1.hashCode();
        int hashA2 = patternA2.hashCode();
        int hashB = patternB.hashCode();

        // Assert – equal objects must have equal hash codes
        assertThat(hashA1, Matchers.is(hashA2));

        // Assert – different pattern strings should (very likely) produce different hash codes
        // (hash collisions are theoretically possible, but extremely unlikely for these strings)
        assertThat(hashA1, Matchers.not(Matchers.is(hashB)));

        // Assert – hash code must be stable across multiple invocations
        assertThat(hashA1, Matchers.is(patternA1.hashCode()));
        assertThat(hashA2, Matchers.is(patternA2.hashCode()));
    }
}
