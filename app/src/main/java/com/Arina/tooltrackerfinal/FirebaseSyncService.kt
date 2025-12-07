package com.Arina.tooltrackerfinal

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object FirebaseSyncService {
    private const val COLLECTION_NAME = "tool_operations"
    private val db = FirebaseFirestore.getInstance()

    private fun generateUniqueId(operation: ToolOperation): String {
        return "${operation.toolNumber}_${operation.date.replace(" ", "_").replace(":", "_")}"
    }


    suspend fun syncOperationToCloud(operation: ToolOperation): Boolean {
        return try {
            val existingOps = getAllOperationsFromCloud()
            val alreadyExists = existingOps.any { cloudOp ->
                cloudOp.toolNumber == operation.toolNumber &&
                        cloudOp.date == operation.date &&
                        cloudOp.employeeName == operation.employeeName
            }

            if (alreadyExists) {
                return true
            }

            val operationMap = hashMapOf<String, Any>(
                "operationType" to operation.operationType,
                "employeeName" to operation.employeeName,
                "toolNumber" to operation.toolNumber,
                "toolType" to operation.toolType,
                "location" to operation.location,
                "locationType" to operation.locationType,
                "date" to operation.date,
                "timestamp" to System.currentTimeMillis()
            )

            val uniqueId = generateUniqueId(operation)
            db.collection(COLLECTION_NAME)
                .document(uniqueId)
                .set(operationMap)
                .await()

            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun getAllOperationsFromCloud(): List<ToolOperation> {
        return try {
            val result = db.collection(COLLECTION_NAME)
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .await()

            result.documents.mapNotNull { doc ->
                try {
                    ToolOperation(
                        id = 0,
                        operationType = doc.getString("operationType") ?: "",
                        employeeName = doc.getString("employeeName") ?: "",
                        toolNumber = doc.getString("toolNumber") ?: "",
                        toolType = doc.getString("toolType") ?: "",
                        location = doc.getString("location") ?: "",
                        locationType = doc.getString("locationType") ?: "объект",
                        date = doc.getString("date") ?: ""
                    )
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}