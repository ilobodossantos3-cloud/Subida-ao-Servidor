package rootaccess.view;

import org.junit.jupiter.api.Test;
import rootaccess.model.Avatar;
import rootaccess.model.Player;
import rootaccess.model.TurnEvent;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BoardPanelTest {

    @Test
    void movementPathReversesOnlyOnceAfterReachingRoot() {
        Player player = new Player("Ana", "verde", Avatar.GHOST);
        TurnEvent event = new TurnEvent(player, 5, 49, 54, 46, 46, "");

        assertEquals(List.of(50, 49, 48, 47, 46), BoardPanel.createMovementPath(event));
    }
}
