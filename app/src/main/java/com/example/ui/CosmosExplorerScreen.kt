package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.CosmicRegion
import com.example.ui.canvas.Cosmos3DViewport
import com.example.ui.components.CosmosBottomControls
import com.example.ui.components.CosmosTopHud
import com.example.ui.components.LiveSpaceFeedDialog
import com.example.ui.components.ObjectDetailDrawer
import com.example.ui.components.WarpJumpOverlay
import com.example.ui.theme.DeepSpaceVoid

@Composable
fun CosmosExplorerScreen(
    viewModel: CosmosViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepSpaceVoid)
    ) {
        // 1. Full-bleed Interactive 3D Space Viewport
        Cosmos3DViewport(
            region = uiState.currentRegion,
            isPlaying = uiState.isPlaying,
            simSpeed = uiState.simSpeed,
            showOrbits = uiState.showOrbits,
            showLabels = uiState.showLabels,
            selectedObject = uiState.selectedObject,
            cameraResetTrigger = uiState.cameraResetTrigger,
            onObjectSelected = viewModel::selectObject,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Top Brand Badge, Live Feed, Reset & Cosmic Region Switcher
        CosmosTopHud(
            currentRegion = uiState.currentRegion,
            onSelectRegion = viewModel::selectRegion,
            onOpenLiveFeed = viewModel::openLiveSpaceFeed,
            onResetCamera = viewModel::resetCamera,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // 3. Bottom Simulation Controls (hidden cleanly when drawer is open)
        if (uiState.selectedObject == null) {
            CosmosBottomControls(
                isPlaying = uiState.isPlaying,
                simSpeed = uiState.simSpeed,
                showOrbits = uiState.showOrbits,
                showLabels = uiState.showLabels,
                showOrbitsOption = uiState.currentRegion == CosmicRegion.SOLAR,
                onTogglePlayPause = viewModel::togglePlayPause,
                onSpeedChange = viewModel::updateSpeed,
                onToggleOrbits = viewModel::toggleOrbits,
                onToggleLabels = viewModel::toggleLabels,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        // 4. Celestial Object Inspector & AI Astrophysicist Drawer
        ObjectDetailDrawer(
            celestialObject = uiState.selectedObject,
            aiQuestion = uiState.aiQuestionInput,
            aiAnswerState = uiState.aiAnswerState,
            onQuestionChange = viewModel::updateAiQuestion,
            onAskAi = viewModel::askAiAstrophysicist,
            onWormholeJump = viewModel::triggerWormholeWarpJump,
            onDismiss = viewModel::closeObjectDrawer,
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        // 5. Fullscreen Einstein-Rosen Bridge Warp Jump Overlay
        WarpJumpOverlay(
            visible = uiState.isWarpJumping,
            modifier = Modifier.fillMaxSize()
        )

        // 6. Live Space & NASA Discoveries Modal
        if (uiState.isLiveFeedOpen) {
            LiveSpaceFeedDialog(
                feedState = uiState.liveFeedState,
                onRefresh = viewModel::refreshLiveSpaceFeed,
                onDismiss = viewModel::closeLiveSpaceFeed
            )
        }
    }
}
