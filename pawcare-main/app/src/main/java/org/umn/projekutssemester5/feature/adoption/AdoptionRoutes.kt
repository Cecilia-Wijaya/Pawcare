package org.umn.projekutssemester5.feature.adoption

object AdoptionRoutes {
    const val START = "adopt/form"
    const val BASIC_INFO = "adopt/form/basic"
    const val PHOTO = "adopt/form/photo"
    const val DETAILS = "adopt/form/details"
    const val REVIEW = "adopt/form/review"
    const val SUCCESS = "adopt/form/success"

    fun isAdoptionFlow(route: String?): Boolean =
        route?.startsWith("adopt/form") == true
}
