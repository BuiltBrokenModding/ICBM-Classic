package icbm.classic.content.blocks.launcher.cruise;

import icbm.classic.api.actions.status.IActionStatus;
import icbm.classic.api.launcher.ILauncherSolution;
import icbm.classic.api.missiles.parts.IMissileTarget;
import icbm.classic.content.blocks.launcher.status.LauncherStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@Tag("unit")
@DisplayName("Cruise launcher capability")
class CLauncherCapabilityTest {

    @Test
    @DisplayName("blocks launch when pre-check returns a power error")
    void blocksLaunchWhenPreCheckReturnsPowerError() {
        final TileCruiseLauncher host = mock(TileCruiseLauncher.class);
        final CLauncherCapability capability = spy(new CLauncherCapability(host));
        final ILauncherSolution solution = mock(ILauncherSolution.class);
        final IMissileTarget target = mock(IMissileTarget.class);
        when(solution.getTarget(capability)).thenReturn(target);
        doReturn(LauncherStatus.ERROR_POWER).when(capability).preCheckLaunch(target, null);

        final IActionStatus result = capability.launch(solution, null, false);

        assertSame(LauncherStatus.ERROR_POWER, result);
        verifyNoInteractions(host);
    }
}