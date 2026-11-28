package org.umn.projekutssemester5.feature.reports

import org.umn.projekutssemester5.navigation.AppDestination

object ReportFlow {
    const val TOTAL_STEPS = 6
    const val STEP_LABEL = "CONDITION"

    const val STEP_START = 1
    const val STEP_ANIMAL = 2
    const val STEP_CONDITION = 3
    const val STEP_PHOTO = 4
    const val STEP_NOTES = 5
    const val STEP_REVIEW = 6
}

object ReportRoutes {
    const val ARG_REPORT_ID = "reportId"

    val START: String = AppDestination.PLUS.route

    const val ANIMAL = "report/animal"
    const val CONDITION = "report/condition"
    const val PHOTO = "report/photo"
    const val NOTES = "report/notes"
    const val REVIEW = "report/review"
    const val SENT = "report/sent/{$ARG_REPORT_ID}"

    fun sent(reportId: String): String = "report/sent/$reportId"

    fun isReportFlow(route: String?): Boolean =
        route == START || route?.startsWith("report/") == true

    fun isSentScreen(route: String?): Boolean =
        route?.startsWith("report/sent") == true
}