package com.example.businify.data.firebase

import com.example.businify.domain.model.BusinessPlan
import com.example.businify.domain.model.FeasibilityResult
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebasePlanServiceImpl : FirebasePlanService {

    // A top-level reference to the Firebase Realtime Database
    private val database = FirebaseDatabase.getInstance().reference

    override suspend fun savePlan(userId: String, plan: BusinessPlan): Result<Unit> {
        return try {
            database.child("plans").child(userId).child(plan.planId).setValue(plan).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getPlan(userId: String, planId: String): Result<BusinessPlan?> {
        return try {
            val snapshot = database.child("plans").child(userId).child(planId).get().await()
            val plan = snapshot.getValue(BusinessPlan::class.java)
            Result.success(plan)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getAllPlans(userId: String): Flow<Result<List<BusinessPlan>>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val plans = snapshot.children.mapNotNull { it.getValue(BusinessPlan::class.java) }
                // Sort by creation date, newest first
                trySend(Result.success(plans.sortedByDescending { it.createdAt }))
            }

            override fun onCancelled(error: DatabaseError) {
                trySend(Result.failure(error.toException()))
                close(error.toException())
            }
        }
        val ref = database.child("plans").child(userId)
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    override suspend fun deletePlan(userId: String, planId: String): Result<Unit> {
        return try {
            database.child("plans").child(userId).child(planId).removeValue().await()
            // Also delete the associated feasibility result
            database.child("feasibility").child(userId).child(planId).removeValue().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveFeasibilityResult(userId: String, result: FeasibilityResult): Result<Unit> {
        return try {
            // Save the result under the /feasibility node
            database.child("feasibility").child(userId).child(result.planId).setValue(result).await()
            // Also update the denormalized successScore on the plan object for easy access on list screens
            database.child("plans").child(userId).child(result.planId).child("successScore").setValue(result.successScore).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getFeasibilityResult(userId: String, planId: String): Result<FeasibilityResult?> {
        return try {
            val snapshot = database.child("feasibility").child(userId).child(planId).get().await()
            val result = snapshot.getValue(FeasibilityResult::class.java)
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
