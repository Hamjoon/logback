package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CyclicBufferTracker_buildComponent_4_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code buildComponent} method
     * so that it can be invoked from the test.
     */
    private static class TestTracker extends CyclicBufferTracker<String> {
        TestTracker(int bufferSize) {
            this.bufferSize = bufferSize;
        }

        // expose the protected method
        CyclicBuffer<String> exposeBuildComponent(String key) {
            return super.buildComponent(key);
        }
    }

    @Test
    public void testBuildComponent() {
        // arrange: create a tracker with a known buffer size
        final int expectedSize = 13;
        TestTracker tracker = new TestTracker(expectedSize);

        // act: build a component (the key is irrelevant for the implementation)
        CyclicBuffer<String> buffer = tracker.exposeBuildComponent("anyKey");

        // assert: the buffer is not null and its configured max size matches the tracker setting
        assertNotNull("buildComponent should return a non‑null CyclicBuffer", buffer);
        // CyclicBuffer exposes its capacity via getMaxSize()
        assertThat("CyclicBuffer should be created with the tracker’s bufferSize",
                buffer.getMaxSize(), is(expectedSize));

        // additional sanity: a second call yields a distinct instance
        CyclicBuffer<String> secondBuffer = tracker.exposeBuildComponent("anotherKey");
        assertNotSame("Each call to buildComponent should return a new CyclicBuffer instance",
                buffer, secondBuffer);
        assertThat(secondBuffer.getMaxSize(), is(expectedSize));
    }
}
