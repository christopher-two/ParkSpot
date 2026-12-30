package org.christophertwo.car.core.common.image

fun toImageModel(path: String): String {
    if (path.startsWith("file://") || path.startsWith("content://") || path.startsWith("http")) {
        return path
    }
    return "file://$path"
}
