package com.raye.servicedesk.domain.usecase

import com.raye.servicedesk.domain.model.AdditionalWorkStatus
import com.raye.servicedesk.domain.model.ServiceCar
import com.raye.servicedesk.domain.util.TimeFormatter

class FormatCustomerMessageUseCase {
    operator fun invoke(car: ServiceCar): String {
        val plate = WorkflowEngine.formatPlate(car.plate)
        val greeting = if (car.customerName.isNotBlank()) "Hello ${car.customerName}," else "Hello,"
        val modelPart = if (car.model.isNotBlank()) " (${car.model})" else ""
        val foundItem = car.additionalWork.firstOrNull {
            it.status == AdditionalWorkStatus.FOUND || it.status == AdditionalWorkStatus.ASKED
        }

        return when {
            foundItem != null -> {
                val costText = foundItem.estimatedCost?.let {
                    " Estimated cost: ${TimeFormatter.formatInr(it)}."
                } ?: ""
                "$greeting during service inspection of your car $plate$modelPart, our technician noticed: ${foundItem.what}.$costText Please confirm if we should go ahead."
            }
            car.steps.close != null && car.steps.hand == null -> {
                val billText = (car.finalAmount ?: car.estimatedAmount)?.let {
                    " Total bill: ${TimeFormatter.formatInr(it)}."
                } ?: ""
                val callToAction = if (WorkflowEngine.isCustomerWaitingActive(car)) {
                    "Please meet us at the service desk whenever ready."
                } else {
                    "Please visit the service desk whenever convenient."
                }
                "$greeting your car $plate$modelPart is ready for pickup!$billText $callToAction"
            }
            car.steps.fi != null -> {
                "$greeting service work on your car $plate$modelPart is complete and the invoice is being finalized. We will notify you once it is ready for delivery."
            }
            else -> {
                val promText = car.promisedAt?.let {
                    " Estimated ready time: ${TimeFormatter.dateTimeShort(it)}."
                } ?: ""
                val jcText = if (car.jobCardNo.isNotBlank()) " (JC #${car.jobCardNo})" else ""
                "$greeting update on your car $plate$modelPart$jcText: work is in progress at the workshop.$promText"
            }
        }
    }
}
