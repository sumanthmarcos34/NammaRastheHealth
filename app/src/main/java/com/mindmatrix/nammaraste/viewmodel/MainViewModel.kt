package com.mindmatrix.nammaraste.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mindmatrix.nammaraste.data.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.*

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(private val appDao: AppDao) : ViewModel() {

    private val _currentUserRole = MutableStateFlow(UserRole.NONE)
    val currentUserRole: StateFlow<UserRole> = _currentUserRole.asStateFlow()

    private val _searchPincode = MutableStateFlow("")
    val searchPincode: StateFlow<String> = _searchPincode.asStateFlow()

    fun setUserRole(role: UserRole) {
        _currentUserRole.value = role
    }

    fun setPincodeFilter(pincode: String) {
        _searchPincode.value = pincode
    }

    fun getFilteredReports(): Flow<List<DamageReportEntity>> = combine(
        appDao.getAllDamageReports(),
        _searchPincode
    ) { reports, pincode ->
        if (pincode.isBlank()) reports
        else reports.filter { it.pincode.contains(pincode) }
    }

    fun getAllReports(): Flow<List<DamageReportEntity>> = appDao.getAllDamageReports()

    fun getDamageReportsForRoad(roadId: Int): Flow<List<DamageReportEntity>> = appDao.getDamageReportsForRoad(roadId)

    fun getMaintenanceLogsForRoad(roadId: Int): Flow<List<MaintenanceLogEntity>> = appDao.getMaintenanceLogsForRoad(roadId)

    fun getRoadById(roadId: Int): Flow<RoadEntity> = appDao.getRoadById(roadId)

    fun getContractorById(contractorId: Int): Flow<ContractorEntity> = appDao.getContractorById(contractorId)

    fun getAllRoads(): Flow<List<RoadEntity>> = appDao.getAllRoads()

    fun getTotalReportsCount(): Flow<Int> = appDao.getTotalReportsCount()
    fun getResolvedReportsCount(): Flow<Int> = appDao.getResolvedReportsCount()

    fun getNotifications(): Flow<List<NotificationEntity>> = _currentUserRole.flatMapLatest { role ->
        appDao.getNotificationsForRole(role)
    }

    fun getUnreadNotificationsCount(): Flow<Int> = _currentUserRole.flatMapLatest { role ->
        appDao.getUnreadNotificationsCount(role)
    }

    fun markNotificationAsRead(notificationId: Int) {
        viewModelScope.launch {
            appDao.markNotificationAsRead(notificationId)
        }
    }

    fun reportDamage(
        roadId: Int,
        roadName: String,
        address: String,
        pincode: String,
        contractorName: String,
        contractorPhone: String,
        description: String,
        latitude: Double,
        longitude: Double,
        imageUri: String
    ) {
        viewModelScope.launch {
            val report = DamageReportEntity(
                roadId = roadId,
                roadName = roadName,
                address = address,
                pincode = pincode,
                contractorName = contractorName,
                contractorPhone = contractorPhone,
                timestamp = System.currentTimeMillis(),
                latitude = latitude,
                longitude = longitude,
                imageUri = imageUri,
                description = description
            )
            val reportId = appDao.insertDamageReport(report).toInt()
            
            // Notify Government (Authority)
            appDao.insertNotification(
                NotificationEntity(
                    title = "New Issue Reported",
                    message = "A new road damage has been reported at $address.",
                    timestamp = System.currentTimeMillis(),
                    targetRole = UserRole.GOVERNMENT,
                    reportId = reportId
                )
            )
        }
    }

    fun markReportAsResolved(reportId: Int, isResolved: Boolean) {
        viewModelScope.launch {
            appDao.updateReportStatus(reportId, isResolved)
            if (isResolved) {
                val report = appDao.getDamageReportById(reportId)
                report?.let {
                    // Notify Public User
                    appDao.insertNotification(
                        NotificationEntity(
                            title = "Issue Resolved",
                            message = "The reported issue at ${it.roadName} has been marked as resolved.",
                            timestamp = System.currentTimeMillis(),
                            targetRole = UserRole.PUBLIC,
                            reportId = reportId
                        )
                    )
                }
            }
        }
    }

    suspend fun findNearestRoad(lat: Double, lng: Double): Pair<RoadEntity, Double>? {
        val roads = appDao.getAllRoads().first()
        if (roads.isEmpty()) return null

        var nearestRoad: RoadEntity? = null
        var minDistance = Double.MAX_VALUE

        for (road in roads) {
            val dist = pointToSegmentDistanceHaversine(lat, lng, road.startLat, road.startLng, road.endLat, road.endLng)
            if (dist < minDistance) {
                minDistance = dist
                nearestRoad = road
            }
        }

        return if (nearestRoad != null && minDistance < 2.0) Pair(nearestRoad, minDistance) else null
    }

    private fun pointToSegmentDistanceHaversine(pLat: Double, pLng: Double, aLat: Double, aLng: Double, bLat: Double, bLng: Double): Double {
        val dAB = calculateDistance(aLat, aLng, bLat, bLng)
        if (dAB == 0.0) return calculateDistance(pLat, pLng, aLat, aLng)

        val latFactor = cos(Math.toRadians(aLat))
        val dx = (bLng - aLng) * latFactor
        val dy = bLat - aLat
        val l2 = dx*dx + dy*dy

        val dpx = (pLng - aLng) * latFactor
        val dpy = pLat - aLat

        var t = (dpx * dx + dpy * dy) / l2
        t = max(0.0, min(1.0, t))

        val projLat = aLat + t * dy
        val projLng = aLng + t * (bLng - aLng)

        return calculateDistance(pLat, pLng, projLat, projLng)
    }

    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371 
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
    
    fun seedData() {
        viewModelScope.launch {
            val roads = appDao.getAllRoads().first()
            
            // RESOLVED: Only seed data if infrastructure is missing.
            // This stops issues from creating automatically on every app launch.
            if (roads.isEmpty()) {
                val contractorId = 1
                appDao.insertContractor(ContractorEntity(id = contractorId, name = "Sri Sai Constructions", companyName = "Sri Sai Constructions", contactPhone = "99000 12345", rating = 4.5f))

                appDao.insertRoad(RoadEntity(id = 1, name = "Main Taluka Road #12", contractorId = contractorId, warrantyPeriodMonths = 24, totalLengthKm = 5.0, startLat = 12.9716, startLng = 77.5946, endLat = 12.9750, endLng = 77.6000))
                appDao.insertRoad(RoadEntity(id = 2, name = "Village Road #7", contractorId = contractorId, warrantyPeriodMonths = 12, totalLengthKm = 2.0, startLat = 13.0489, startLng = 77.5923, endLat = 13.0600, endLng = 77.6000))
                appDao.insertRoad(RoadEntity(id = 3, name = "Taluka Road #3", contractorId = contractorId, warrantyPeriodMonths = 36, totalLengthKm = 3.5, startLat = 12.9680, startLng = 77.7500, endLat = 12.9800, endLng = 77.7600))

                appDao.insertMaintenanceLog(MaintenanceLogEntity(roadId = 1, repairDate = System.currentTimeMillis() - 86400000L * 30, repairDescription = "Pothole Filling", cost = 15000.0, contractorName = "Sri Sai Constructions"))
                appDao.insertMaintenanceLog(MaintenanceLogEntity(roadId = 1, repairDate = System.currentTimeMillis() - 86400000L * 60, repairDescription = "Drainage Cleaning", cost = 5000.0, contractorName = "Sri Sai Constructions"))
                
                // Sample reports are removed from seeding to ensure only real user reports exist.
            }
        }
    }
}

class MainViewModelFactory(private val appDao: AppDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(appDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
