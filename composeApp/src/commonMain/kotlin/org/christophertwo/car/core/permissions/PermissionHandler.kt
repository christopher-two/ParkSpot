package org.christophertwo.car.core.permissions

interface PermissionHandler {
    fun hasPostNotificationsPermission(): Boolean
    fun requestPostNotificationsPermission(onResult: (granted: Boolean) -> Unit)
}
