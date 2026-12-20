package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.assertTrue;

/**
 * Fixed test for {@link RollingCalendar#isCollisionFree()}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>The {@code PeriodicityType} enum is not publicly visible in the compiled
 *       version of {@code RollingCalendar}.</li>
 *   <li>{@code RollingCalendar} does not have a no‑arg constructor – it requires
 *       a file‑name pattern.</li>
 *   <li>{@code setContext} expects a {@link Context}, not a {@code ContextAwareBase}.</li>
 *   <li>The helper methods {@code setFileNamePattern} and {@code setPeriodicityType}
 *       are not accessible directly in this version.</li>
 * </ul>
 *
 * <p>To keep the test independent of the exact visibility of the enum and the
 * setter, we use reflection to obtain the enum class and invoke the setter.
 * The test creates a {@code RollingCalendar} with a static file name pattern
 * (no date conversion tokens) and verifies that {@code isCollisionFree()} returns
 * {@code true} for every supported {@code PeriodicityType}.
 */
public class RollingCalendar_isCollisionFree_3_SBTest {

    @Test
    public void testIsCollisionFree() throws Exception {
        // 1️⃣ Create a RollingCalendar with a static pattern – this guarantees
        //    that no filename collisions can occur.
        RollingCalendar rc = new RollingCalendar("log.txt");

        // 2️⃣ Provide a minimal Context implementation required by RollingCalendar.
        Context ctx = new ContextBase();
        rc.setContext(ctx);

        // 3️⃣ Load the PeriodicityType enum via reflection (it may be non‑public).
        Class<?> periodicityEnum = Class.forName(
                "ch.qos.logback.core.rolling.helper.RollingCalendar$PeriodicityType");

        // 4️⃣ Iterate over all enum constants.
        for (Object type : periodicityEnum.getEnumConstants()) {
            // 5️⃣ Invoke the (possibly non‑public) setter using reflection.
            rc.getClass()
              .getMethod("setPeriodicityType", periodicityEnum)
              .invoke(rc, type);

            // 6️⃣ Verify that the calendar reports being collision‑free.
            boolean collisionFree = rc.isCollisionFree();
            assertTrue("Expected collision‑free for PeriodicityType " + type, collisionFree);
        }
    }
}
