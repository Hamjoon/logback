package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import ch.qos.logback.core.FileAppender;
import org.mockito.Mock;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FixedWindowRollingPolicy_getMinIndex_Test {

    private FixedWindowRollingPolicy policy;

    @Mock
    private FileAppender<Object> // parent required by the policy
    mockAppender;

    /* -------------------------------------------------------------
     *  Helper class to hold parameterised test arguments
     * ------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final int minIndex;

        final String description;

        ArgumentsHolder(int minIndex, String description) {
            this.minIndex = minIndex;
            this.description = description;
        }

        @Override
        public String toString() {
            return description + " (" + minIndex + ")";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh instance for each test
        policy = new FixedWindowRollingPolicy();
        // attach the (mocked) parent appender – the policy expects a non‑null parent
        policy.setParent(mockAppender);
        // By default a FileAppender is not prudent; make the stub lenient because
        // some tests never start the policy and therefore never invoke isPrudent().
        lenient().when(mockAppender.isPrudent()).thenReturn(false);
    }

    @AfterEach
    void teardownAfterEach() {
        policy = null;
    }

    /* -------------------------------------------------------------
     *  After setting minIndex via setter
     * ------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> provideMinIndexValues() {
        return Stream.of(new ArgumentsHolder(3, "positive value"), new ArgumentsHolder(0, "zero value"), new ArgumentsHolder(-5, "negative value"));
    }

//     @Test
//     void getMinIndex_returnsDefaultValue() {
//         // The mandatory properties before start()
//         policy.setFileNamePattern("test-%i.log");
//         // satisfies the "File" option requirement
//         policy.setFile("dummy.log");
//         policy.start();
//         // When:
//         int min = policy.getMinIndex();
//         // Then:
//         assertEquals(1, min, "Default minIndex should be 1");
//     }

    @Test
    void getMinIndex_reflectsValueSetViaSetter() {
        // Given:
        int expected = 5;
        policy.setMinIndex(expected);
        // When:
        int actual = policy.getMinIndex();
        // Then:
        assertEquals(expected, actual, "getMinIndex should return the value set by setMinIndex");
    }

    /* -------------------------------------------------------------
     *  Default behavior
     * ------------------------------------------------------------- */
    @Test
    void getMinIndex_returnsDefaultValue_whenPolicyNotStarted() {
        // Given: a freshly constructed policy (start() not called)
        // When:
        int min = policy.getMinIndex();
        // Then: the class‑defined default (1) is returned
        assertEquals(1, min, "Default minIndex should be 1 before start() is invoked");
    }

    /* -------------------------------------------------------------
     *  Interaction with start()
     * ------------------------------------------------------------- */
//     @Test
//     void getMinIndex_notAlteredByStart_whenSetBeforeCallingStart() {
//         // Given: a specific minIndex set before start()
//         int expected = 7;
//         policy.setMinIndex(expected);
//         policy.setFileNamePattern("test-%i.log");
//         // required for start()
//         policy.setFile("dummy.log");
//         // When:
//         policy.start();
//         // Then: the value remains unchanged
//         int actual = policy.getMinIndex();
//         assertEquals(expected, actual, "start() must not modify minIndex that was set beforehand");
//     }
}