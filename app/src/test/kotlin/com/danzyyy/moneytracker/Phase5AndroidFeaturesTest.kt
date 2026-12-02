package com.danzyyy.moneytracker

import com.danzyyy.moneytracker.data.BillReminderManager
import com.danzyyy.moneytracker.ui.theme.MoneyMotion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase5AndroidFeaturesTest {

    @Test
    fun billReminderMilestones_fireOnlyOnH7H3H1DayZeroAndOverdue() {
        assertTrue(BillReminderManager.shouldNotifyForMilestone(7))
        assertTrue(BillReminderManager.shouldNotifyForMilestone(3))
        assertTrue(BillReminderManager.shouldNotifyForMilestone(1))
        assertTrue(BillReminderManager.shouldNotifyForMilestone(0))
        assertTrue(BillReminderManager.shouldNotifyForMilestone(-1))
        assertTrue(BillReminderManager.shouldNotifyForMilestone(-5))

        assertFalse(BillReminderManager.shouldNotifyForMilestone(10))
        assertFalse(BillReminderManager.shouldNotifyForMilestone(6))
        assertFalse(BillReminderManager.shouldNotifyForMilestone(5))
        assertFalse(BillReminderManager.shouldNotifyForMilestone(4))
        assertFalse(BillReminderManager.shouldNotifyForMilestone(2))
    }

    @Test
    fun billReminderChannels_separateUpcomingAndUrgent() {
        assertNotEquals(BillReminderManager.CHANNEL_UPCOMING, BillReminderManager.CHANNEL_URGENT)
        assertEquals(BillReminderManager.CHANNEL_UPCOMING, BillReminderManager.channelForDaysRemaining(7))
        assertEquals(BillReminderManager.CHANNEL_UPCOMING, BillReminderManager.channelForDaysRemaining(3))
        assertEquals(BillReminderManager.CHANNEL_URGENT, BillReminderManager.channelForDaysRemaining(1))
        assertEquals(BillReminderManager.CHANNEL_URGENT, BillReminderManager.channelForDaysRemaining(0))
        assertEquals(BillReminderManager.CHANNEL_URGENT, BillReminderManager.channelForDaysRemaining(-2))
    }

    @Test
    fun motionTransitions_stayWithin200To350msAndHonorRemoveAnimations() {
        assertTrue(MoneyMotion.FAST_MS in 200..350)
        assertTrue(MoneyMotion.MEDIUM_MS in 200..350)
        assertTrue(MoneyMotion.CHART_MS in 200..350)

        assertEquals(MoneyMotion.MEDIUM_MS, MoneyMotion.mediumTween<Float>(enabled = true).durationMillis)
        assertEquals(0, MoneyMotion.mediumTween<Float>(enabled = false).durationMillis)
        assertEquals(0, MoneyMotion.fastTween<Float>(enabled = false).durationMillis)
        assertEquals(0, MoneyMotion.chartTween<Float>(enabled = false).durationMillis)
    }

    @Test
    fun appShortcuts_exposeDistinctActions() {
        val actions = setOf(
            MainActivity.ACTION_SHORTCUT_EXPENSE,
            MainActivity.ACTION_SHORTCUT_INCOME,
            MainActivity.ACTION_SHORTCUT_PAY_BILL
        )
        assertEquals(3, actions.size)
        assertTrue(actions.all { it.startsWith("com.danzyyy.moneytracker.") })
    }
}
