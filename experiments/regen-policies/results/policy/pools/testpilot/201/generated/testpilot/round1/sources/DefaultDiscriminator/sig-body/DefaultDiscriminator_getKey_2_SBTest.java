package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.DefaultDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class DefaultDiscriminator_getKey_2_SBTest {

    @Test
    public void testGetKey() {
        // Arrange: create a DefaultDiscriminator instance
        DefaultDiscriminator discriminator = new DefaultDiscriminator();

        // Act: retrieve the key
        String key = discriminator.getKey();

        // Assert: the key should be the constant "default"
        assertThat(key, Matchers.equalTo("default"));
        // Additional JUnit style assertion for clarity
        assertEquals("default", key);
    }
}
