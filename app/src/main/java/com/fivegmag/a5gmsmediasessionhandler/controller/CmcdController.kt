package com.fivegmag.a5gmsmediasessionhandler.controller

import com.fivegmag.a5gmscommonlibrary.cmcd.CmcdConfiguration
import com.fivegmag.a5gmscommonlibrary.cmcd.CmcdRequest
import com.fivegmag.a5gmscommonlibrary.cmcd.CmcdType
import com.fivegmag.a5gmscommonlibrary.models.ClientMetricsReportingConfiguration
import com.fivegmag.a5gmscommonlibrary.models.ServiceAccessInformation

class CmcdController {

    companion object {
        const val TAG = "5GMS-CmcdController"

        private const val CMCD_SCHEME_PREFIX = "urn:3gpp:5gms:metrics:common-media-client-data:"
        private const val CMCD_SCHEME_REQUEST = "${CMCD_SCHEME_PREFIX}request"
        private const val CMCD_SCHEME_OBJECT = "${CMCD_SCHEME_PREFIX}object"
        private const val CMCD_SCHEME_STATUS = "${CMCD_SCHEME_PREFIX}status"
        private const val CMCD_SCHEME_SESSION = "${CMCD_SCHEME_PREFIX}session"

        private const val CMCD_METRICS_PREFIX = "urn:3gpp:5gms:event-exposure:common-media-client-data#"
    }

    fun getCmcdRequest(serviceAccessInformation: ServiceAccessInformation?): CmcdRequest? {
        if (serviceAccessInformation?.clientMetricsReportingConfigurations == null) {
            return null
        }

        val cmcdConfigurations = getCmcdConfigurationsFromClientMetricsReportingConfigurations(
            serviceAccessInformation.clientMetricsReportingConfigurations!!
        )

        if (cmcdConfigurations.isEmpty()) {
            return null
        }

        return CmcdRequest(cmcdConfigurations)
    }

    private fun getCmcdConfigurationsFromClientMetricsReportingConfigurations(
        clientMetricsReportingConfigurations: ArrayList<ClientMetricsReportingConfiguration>
    ): ArrayList<CmcdConfiguration> {
        val cmcdConfigurations = ArrayList<CmcdConfiguration>()

        for (config in clientMetricsReportingConfigurations) {
            val cmcdType = getCmcdTypeFromScheme(config.scheme) ?: continue

            val keys = extractCmcdKeys(config.metrics)

            cmcdConfigurations.add(
                CmcdConfiguration(
                    cmcdType = cmcdType,
                    keys = if (keys.isEmpty()) null else keys
                )
            )
        }

        return cmcdConfigurations
    }

    private fun getCmcdTypeFromScheme(scheme: String): CmcdType? {
        return when (scheme) {
            CMCD_SCHEME_REQUEST -> CmcdType.REQUEST
            CMCD_SCHEME_OBJECT -> CmcdType.OBJECT
            CMCD_SCHEME_STATUS -> CmcdType.STATUS
            CMCD_SCHEME_SESSION -> CmcdType.SESSION
            else -> null
        }
    }

    private fun extractCmcdKeys(metrics: ArrayList<String>?): ArrayList<String> {
        val keys = ArrayList<String>()

        if (metrics == null) {
            return keys
        }

        for (metric in metrics) {
            if (metric.startsWith(CMCD_METRICS_PREFIX)) {
                val keyPart = metric.removePrefix(CMCD_METRICS_PREFIX)
                val cmcdKey = keyPart.substringAfter("/", "")
                if (cmcdKey.isNotEmpty()) {
                    keys.add(cmcdKey)
                }
            }
        }

        return keys
    }
}
