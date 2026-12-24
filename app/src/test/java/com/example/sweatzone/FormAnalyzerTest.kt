package com.example.sweatzone

import com.example.sweatzone.utils.FormAnalyzer
import org.junit.Assert.*
import org.junit.Test

class FormAnalyzerTest {

    @Test
    fun analyzeSquat_deepUprightSquat_returns100() {
        val result = FormAnalyzer.analyzeSquat(
            minKneeAngle = 82.0,
            maxKneeAngle = 168.0,
            minBackAngle = 115.0,
            validFrames = 25,
            verticalFrames = 24
        )
        assertTrue(result.isWorkoutDetected)
        assertTrue(result.isGood)
        assertEquals(100, result.score)
    }

    @Test
    fun analyzeSquat_shallowDepthAndForwardLean_penalizesScore() {
        val result = FormAnalyzer.analyzeSquat(
            minKneeAngle = 125.0,
            maxKneeAngle = 168.0,
            minBackAngle = 75.0,
            validFrames = 18,
            verticalFrames = 18
        )
        assertTrue(result.isWorkoutDetected)
        assertFalse(result.isGood)
        assertEquals(50, result.score)
    }

    @Test
    fun analyzeSquat_horizontalOrientation_notDetected() {
        val result = FormAnalyzer.analyzeSquat(
            minKneeAngle = 85.0,
            maxKneeAngle = 165.0,
            minBackAngle = 110.0,
            validFrames = 20,
            verticalFrames = 2
        )
        assertFalse(result.isWorkoutDetected)
        assertEquals(0, result.score)
    }

    @Test
    fun analyzePushUp_cleanHorizontalForm_returns100() {
        val result = FormAnalyzer.analyzePushUp(
            minElbowAngle = 80.0,
            maxElbowAngle = 165.0,
            minBodyAngle = 172.0,
            validFrames = 20,
            horizontalFrames = 18
        )
        assertTrue(result.isWorkoutDetected)
        assertTrue(result.isGood)
        assertEquals(100, result.score)
    }

    @Test
    fun analyzePlank_saggingHips_penalizesScore() {
        val result = FormAnalyzer.analyzePlank(
            minBodyAngle = 140.0,
            validFrames = 20,
            horizontalFrames = 18
        )
        assertTrue(result.isWorkoutDetected)
        assertFalse(result.isGood)
        assertEquals(60, result.score)
    }

    @Test
    fun analyzeSquat_insufficientFrames_notDetected() {
        val result = FormAnalyzer.analyzeSquat(
            minKneeAngle = 85.0,
            maxKneeAngle = 165.0,
            minBackAngle = 110.0,
            validFrames = 3,
            verticalFrames = 3
        )
        assertFalse(result.isWorkoutDetected)
        assertEquals(0, result.score)
    }
}
