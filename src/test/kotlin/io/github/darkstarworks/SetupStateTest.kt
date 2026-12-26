package io.github.darkstarworks

import io.github.darkstarworks.setup.SetupState
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SetupStateTest {

    @TempDir
    lateinit var dir: File

    @Test
    fun `admins who join together use up one reminder`() {
        val state = SetupState(dir)
        val pool = Executors.newFixedThreadPool(8)
        val shown = try {
            pool.invokeAll(List(40) { Callable { state.takeReminder(now = 1_000_000, max = 3, intervalMs = 1000) } }).count { it.get() }
        } finally {
            pool.shutdown()
        }
        assertEquals(1, shown)
        assertEquals(1, SetupState(dir).reminderCount)
    }

    @Test
    fun `reminders stop after the last one and once the tour was opened`() {
        val state = SetupState(dir)
        assertTrue(state.takeReminder(now = 10_000, max = 2, intervalMs = 1000))
        assertFalse(state.takeReminder(now = 10_500, max = 2, intervalMs = 1000))
        assertTrue(state.takeReminder(now = 11_000, max = 2, intervalMs = 1000))
        assertFalse(state.takeReminder(now = 20_000, max = 2, intervalMs = 1000))

        state.touched = true
        assertFalse(state.takeReminder(now = 90_000, max = 9, intervalMs = 1000))
    }

    @Test
    fun `the follow-up shows once, when it is due, to whoever stopped the tour`() {
        val state = SetupState(dir)
        val stopper = UUID.randomUUID()
        assertFalse(state.takeFollowUp(stopper, now = 5000))
        state.scheduleFollowUp(stopper, at = 6000)
        assertFalse(state.takeFollowUp(stopper, now = 5000))
        assertFalse(state.takeFollowUp(UUID.randomUUID(), now = 6000))
        assertTrue(state.takeFollowUp(stopper, now = 6000))
        assertFalse(state.takeFollowUp(stopper, now = 7000))
    }
}
