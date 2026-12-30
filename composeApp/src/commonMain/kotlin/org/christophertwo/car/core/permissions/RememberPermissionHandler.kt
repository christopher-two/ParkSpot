@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package org.christophertwo.car.core.permissions

import androidx.compose.runtime.Composable

@Composable
expect fun rememberPermissionHandler(): PermissionHandler
