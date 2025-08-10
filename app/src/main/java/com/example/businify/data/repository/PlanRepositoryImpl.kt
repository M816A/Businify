package com.example.businify.data.repository

import com.example.businify.data.firebase.FirebaseAuthService
import com.example.businify.data.firebase.FirebaseAuthServiceImpl
import com.example.businify.data.firebase.FirebasePlanService
import com.example.businify.data.firebase.FirebasePlanServiceImpl
import com.example.businify.domain.model.BusinessPlan
import com.example.businify.domain.model.FeasibilityResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import java.util.UUID

class PlanRepositoryImpl(
    private val firebaseAuthService: FirebaseAuthService = FirebaseAuthServiceImpl(),
    private val firebasePlanService: FirebasePlanService = FirebasePlanServiceImpl()
) : PlanRepository {

    private val currentUserId: String?
        get() = firebaseAuthService.getCurrentUser()?.uid

    override suspend fun savePlan(plan: BusinessPlan): BusinessPlan {
        val uid = currentUserId ?: return plan // Or throw an exception

        val planToSave = plan.copy(
            userId = uid,
            // Ensure a unique ID for new plans
            planId = if (plan.planId.isBlank()) UUID.randomUUID().toString() else plan.planId
        )
        firebasePlanService.savePlan(uid, planToSave)
        return planToSave
    }

    override suspend fun getPlan(planId: String): BusinessPlan? {
        val uid = currentUserId ?: return null
        return firebasePlanService.getPlan(uid, planId).getOrNull()
    }

    override fun getAllPlans(): Flow<List<BusinessPlan>> {
        val uid = currentUserId
        return if (uid != null) {
            firebasePlanService.getAllPlans(uid).map { result ->
                result.getOrElse {
                    // Log the error in a real app
                    println("Error fetching plans: ${it.message}")
                    emptyList()
                }
            }
        } else {
            emptyFlow() // If no user, return an empty flow
        }
    }

    override suspend fun deletePlan(planId: String) {
        val uid = currentUserId ?: return
        firebasePlanService.deletePlan(uid, planId)
    }

    override suspend fun saveFeasibilityResult(result: FeasibilityResult) {
        val uid = currentUserId ?: return
        firebasePlanService.saveFeasibilityResult(uid, result)
    }

    override suspend fun getFeasibilityResult(planId: String): FeasibilityResult? {
        val uid = currentUserId ?: return null
        return firebasePlanService.getFeasibilityResult(uid, planId).getOrNull()
    }
}
