package com.example.ninora.core.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes

val NinoraShapes = Shapes(
    extraSmall = RoundedCornerShape(NinoraRadii.small),
    small = RoundedCornerShape(NinoraRadii.medium),
    medium = RoundedCornerShape(NinoraRadii.large),
    large = RoundedCornerShape(NinoraRadii.xLarge),
    extraLarge = RoundedCornerShape(NinoraRadii.pill)
)
